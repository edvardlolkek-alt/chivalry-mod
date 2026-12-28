package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

/** Everything that happens when somebody is hit. The server decides. */
public final class Combat {
    private static final float BLOCKED = 0.3F;
    private static final float COUNTER_CHANCE = 0.3F;
    private static final int COUNTER_TICKS = 60;
    private static final float COUNTER_DAMAGE = 2.0F;
    private static final float BLEED_CHANCE = 0.2F;
    private static final float FRACTURE_CHANCE = 0.15F;
    private static final float CRACK_CHANCE = 0.15F;

    private static final UUID ARM_ID = UUID.fromString("0f2b2f6e-1c6d-4a57-9c0e-6d7f0c2b1a01");
    private static final UUID ARMOR_ID = UUID.fromString("0f2b2f6e-1c6d-4a57-9c0e-6d7f0c2b1a02");

    private static final class Bleed extends DamageSource {
        private Bleed() {
            super("bladewound.bleed");
            bypassArmor();
        }
    }

    private static final DamageSource BLEED = new Bleed();
    private final Map<ServerPlayerEntity, Long> sent = new WeakHashMap<>();

    /** A weapon that has not recovered yet does nothing: clicking faster gives no advantage. */
    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        PlayerEntity player = event.getPlayer();
        if (!player.level.isClientSide && player.getMainHandItem().getItem() instanceof WeaponItem
                && player.getAttackStrengthScale(0.5F) < 0.9F) {
            event.setCanceled(true);
        }
    }

    /** Sword block, before armour. */
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        LivingEntity attacker = meleeAttacker(event.getSource());
        ItemStack using = player.getUseItem();
        if (player.level.isClientSide || attacker == null || !player.isUsingItem()
                || !(using.getItem() instanceof WeaponItem) || !((WeaponItem) using.getItem()).stats.blocks) {
            return;
        }
        Vector3d toAttacker = attacker.position().subtract(player.position());
        Vector3d look = player.getViewVector(1.0F);
        if (look.x * toAttacker.x + look.z * toAttacker.z <= 0) {
            return;
        }
        event.setAmount(event.getAmount() * BLOCKED);
        Body body = Body.of(player);
        body.set("blockedAt", (int) player.level.getGameTime());
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), BladeWound.CLASH.get(),
                SoundCategory.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        if (player.getRandom().nextFloat() < COUNTER_CHANCE) {
            body.set("counter", COUNTER_TICKS);
        }
    }

    /** After armour: counter damage, weapon effects and the injured body part. */
    @SubscribeEvent
    public void onDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntityLiving();
        DamageSource source = event.getSource();
        if (target.level.isClientSide || source.getDirectEntity() == null) {
            return;
        }
        Body body = Body.of(target);
        boolean blocked = body.get("blockedAt") == (int) target.level.getGameTime() && body.get("blockedAt") != 0;
        LivingEntity attacker = meleeAttacker(source);
        int part = hitPart(source, target);

        if (attacker instanceof PlayerEntity) {
            Body own = Body.of(attacker);
            if (own.get("counter") > 0) {
                own.set("counter", 0);
                // Added after armour, so it is pure damage.
                event.setAmount(event.getAmount() + COUNTER_DAMAGE);
            }
        }
        if (!blocked && attacker != null && attacker.getMainHandItem().getItem() instanceof WeaponItem) {
            proc(((WeaponItem) attacker.getMainHandItem().getItem()).stats.kind, target, body, part);
        }
        if (!blocked) {
            body.damage(part, Math.round(event.getAmount() * 500.0F / Math.max(20.0F, target.getMaxHealth())));
            body.set("calm", 200);
        }
    }

    private static void proc(Kind kind, LivingEntity target, Body body, int part) {
        float roll = target.getRandom().nextFloat();
        if (kind == Kind.CUT && roll < BLEED_CHANCE) {
            body.set("bleed", 160);
        } else if (kind == Kind.BLUNT && roll < FRACTURE_CHANCE) {
            body.set("fracture" + part, 300);
            if (part == Body.HEAD) {
                target.addEffect(new EffectInstance(Effects.CONFUSION, 120));
            }
        } else if (kind == Kind.CHOP && roll < CRACK_CHANCE) {
            body.set("crack", 160);
        }
    }

    private static LivingEntity meleeAttacker(DamageSource source) {
        return source.getDirectEntity() == source.getEntity() && source.getEntity() instanceof LivingEntity
                ? (LivingEntity) source.getEntity() : null;
    }

    /** Where the attacker was aiming; arrows use where they are. Otherwise a random part. */
    private static int hitPart(DamageSource source, LivingEntity target) {
        Vector3d point = null;
        LivingEntity attacker = meleeAttacker(source);
        if (attacker instanceof PlayerEntity) {
            Vector3d eye = attacker.getEyePosition(1.0F);
            Optional<Vector3d> hit = target.getBoundingBox().inflate(0.1D)
                    .clip(eye, eye.add(attacker.getViewVector(1.0F).scale(6.0D)));
            point = hit.orElse(null);
        } else if (attacker == null && source.getDirectEntity() != null) {
            point = source.getDirectEntity().position();
        }
        if (point == null) {
            int[] parts = {Body.HEAD, Body.TORSO, Body.TORSO, Body.TORSO, Body.LEFT_ARM, Body.RIGHT_ARM,
                    Body.LEFT_LEG, Body.RIGHT_LEG};
            return parts[target.getRandom().nextInt(parts.length)];
        }
        double height = (point.y - target.getY()) / Math.max(0.1D, target.getBbHeight());
        double yaw = Math.toRadians(target.yBodyRot);
        // Positive towards the target's right hand.
        double side = -(point.x - target.getX()) * Math.cos(yaw) - (point.z - target.getZ()) * Math.sin(yaw);
        if (height > 0.75D) {
            return Body.HEAD;
        }
        if (height < 0.4D) {
            return side > 0 ? Body.RIGHT_LEG : Body.LEFT_LEG;
        }
        if (Math.abs(side) > target.getBbWidth() * 0.25D) {
            return side > 0 ? Body.RIGHT_ARM : Body.LEFT_ARM;
        }
        return Body.TORSO;
    }

    @SubscribeEvent
    public void onHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!entity.level.isClientSide && entity.getPersistentData().contains(BladeWound.MOD_ID)) {
            Body body = Body.of(entity);
            body.damage(body.worstPart(), -Math.round(event.getAmount() * 10.0F));
        }
    }

    @SubscribeEvent
    public void onTick(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || !entity.isAlive()
                || !(entity instanceof PlayerEntity || entity.getPersistentData().contains(BladeWound.MOD_ID))) {
            return;
        }
        Body body = Body.of(entity);
        body.countDown("counter");
        body.countDown("crack");
        body.countDown("calm");
        for (int i = 0; i < Body.PARTS; i++) {
            body.countDown("fracture" + i);
        }
        if (body.get("bleed") > 0) {
            body.countDown("bleed");
            if (body.get("bleed") % 40 == 0) {
                entity.hurt(BLEED, 1.0F);
            }
        }
        if (entity.tickCount % 20 == 0) {
            // Rest heals the body: slowly, and faster at full health.
            int heal = entity.getHealth() >= entity.getMaxHealth() ? 5 : body.get("calm") == 0 ? 1 : 0;
            for (int i = 0; i < Body.PARTS; i++) {
                body.damage(i, -heal);
            }
        }
        if (entity.tickCount % 10 == 0) {
            if (body.crippled(Body.LEFT_LEG) || body.crippled(Body.RIGHT_LEG)) {
                entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 15, 1, false, false));
            }
        }
        // Broken arms swing slower; cracked armour protects less.
        modifier(entity, Attributes.ATTACK_SPEED, ARM_ID, -0.3D,
                body.crippled(Body.LEFT_ARM) || body.crippled(Body.RIGHT_ARM));
        modifier(entity, Attributes.ARMOR, ARMOR_ID, -0.3D, body.get("crack") > 0);
        if (entity instanceof ServerPlayerEntity && entity.tickCount % 5 == 0) {
            sync((ServerPlayerEntity) entity, body);
        }
    }

    private static void modifier(LivingEntity entity, Attribute attribute, UUID id, double amount, boolean on) {
        ModifiableAttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (on && current == null) {
            instance.addTransientModifier(new AttributeModifier(id, "bladewound injury", amount,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!on && current != null) {
            instance.removeModifier(current);
        }
    }

    private void sync(ServerPlayerEntity player, Body body) {
        byte[] health = new byte[Body.PARTS];
        int flags = 0;
        for (int i = 0; i < Body.PARTS; i++) {
            health[i] = (byte) body.health(i);
            if (body.broken(i)) {
                flags |= 1 << i;
            }
        }
        flags |= body.get("bleed") > 0 ? DollMessage.BLEEDING : 0;
        flags |= body.get("crack") > 0 ? DollMessage.CRACKED : 0;
        flags |= body.get("counter") > 0 ? DollMessage.COUNTER : 0;
        long signature = flags;
        for (byte value : health) {
            signature = signature * 128 + value;
        }
        Long last = sent.put(player, signature);
        if (last == null || last != signature) {
            Network.sendTo(player, new DollMessage(health, flags));
        }
    }
}
