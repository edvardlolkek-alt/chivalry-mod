package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.Entity;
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

    private static final float MAX_STAMINA = 100.0F;
    /** Stamina is stored in tenths spent, so a fresh body is full. */
    private static final float REGEN = 1.2F;

    public static float stamina(Body body) {
        return MAX_STAMINA - body.get("spent") / 10.0F;
    }

    private static void spend(Body body, float amount) {
        body.set("spent", Math.min(1000, body.get("spent") + Math.round(amount * 10)));
        body.set("rest", 20);
    }

    /** A weapon that has not recovered yet does nothing: clicking faster gives no advantage. */
    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        PlayerEntity player = event.getPlayer();
        if (!player.level.isClientSide && player.getMainHandItem().getItem() instanceof WeaponItem
                && player.getAttackStrengthScale(0.5F) < 0.9F) {
            event.setCanceled(true);
        }
    }

    /** One swing: pays stamina, then hits if the target is within this weapon's reach. */
    static void swing(ServerPlayerEntity player, int targetId) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof WeaponItem) || player.getAttackStrengthScale(0.5F) < 0.9F) {
            return;
        }
        WeaponTable.Stats stats = ((WeaponItem) stack.getItem()).stats;
        Body body = Body.of(player);
        int endurance = Enchants.level(Enchants.ENDURANCE, stack);
        float cost = stats.stamina * (1 - new float[]{0, 0.10F, 0.18F, 0.25F}[endurance]);
        // Out of breath you can still swing, but weakly.
        body.set("weak", stamina(body) < cost ? 1 : 0);
        spend(body, cost);
        Entity target = targetId < 0 ? null : player.level.getEntity(targetId);
        if (target instanceof LivingEntity && target != player && target.isAlive() && target.isAttackable()
                && player.canSee(target) && distance(player, target) <= stats.reach + 0.75D) {
            player.attack(target);
        } else {
            player.resetAttackStrengthTicker();
        }
    }

    private static double distance(PlayerEntity player, Entity target) {
        Vector3d eye = player.getEyePosition(1.0F);
        AxisAlignedBB box = target.getBoundingBox();
        double x = Math.max(box.minX, Math.min(eye.x, box.maxX)) - eye.x;
        double y = Math.max(box.minY, Math.min(eye.y, box.maxY)) - eye.y;
        double z = Math.max(box.minZ, Math.min(eye.z, box.maxZ)) - eye.z;
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** Shield bash: pushes, slows and breaks a raised guard. */
    static void bash(ServerPlayerEntity player) {
        if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof BwShieldItem)) {
            return;
        }
        ShieldKind kind = ((BwShieldItem) player.getUseItem().getItem()).kind;
        Body body = Body.of(player);
        if (body.get("bash") > 0 || stamina(body) < 20) {
            return;
        }
        body.set("bash", kind == ShieldKind.BUCKLER ? 20 : 35);
        spend(body, 20);
        Vector3d look = player.getViewVector(1.0F);
        for (LivingEntity target : player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(2.5D), other -> other != player && other.isAlive())) {
            Vector3d to = target.position().subtract(player.position()).normalize();
            if (distance(player, target) > 2.5D || look.x * to.x + look.z * to.z < 0.5D || !player.canSee(target)) {
                continue;
            }
            if (target instanceof PlayerEntity && !player.canHarmPlayer((PlayerEntity) target)) {
                continue;
            }
            target.hurt(DamageSource.playerAttack(player), kind.bashDamage);
            target.knockback(0.8F, -look.x, -look.z);
            target.hurtMarked = true;
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2));
            interrupt(target, 30);
            break;
        }
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK,
                SoundCategory.PLAYERS, 1.0F, 0.8F);
        player.swing(Hand.OFF_HAND, true);
    }

    /** Lowers the target's guard and makes its weapon start recovering again. */
    private static void interrupt(LivingEntity target, int ticks) {
        if (target instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) target;
            if (player.isUsingItem()) {
                player.getCooldowns().addCooldown(player.getUseItem().getItem(), ticks);
                player.stopUsingItem();
            }
            player.resetAttackStrengthTicker();
        }
    }

    /** Attack bonuses, then the block of the defender. Both before armour. */
    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntityLiving();
        if (target.level.isClientSide) {
            return;
        }
        DamageSource source = event.getSource();
        LivingEntity attacker = meleeAttacker(source);
        if (attacker instanceof PlayerEntity && attacker.getMainHandItem().getItem() instanceof WeaponItem) {
            event.setAmount(attackBonus((PlayerEntity) attacker, target, event.getAmount()));
        }
        if (target instanceof PlayerEntity) {
            block((PlayerEntity) target, source, attacker, event);
        }
    }

    private static float attackBonus(PlayerEntity attacker, LivingEntity target, float amount) {
        ItemStack stack = attacker.getMainHandItem();
        int duelist = Enchants.level(Enchants.DUELIST, stack);
        int reaper = Enchants.level(Enchants.REAPER, stack);
        if (duelist > 0 || reaper > 0) {
            int enemies = attacker.level.getEntitiesOfClass(LivingEntity.class,
                    attacker.getBoundingBox().inflate(5.0D), other -> other != attacker && other.isAlive()
                            && (other instanceof IMob || other instanceof PlayerEntity)).size();
            if (duelist > 0 && enemies <= 1) {
                amount += 0.5F + duelist * 0.5F;
            }
            if (reaper > 0 && enemies >= 3) {
                amount += 0.5F + reaper * 0.5F;
            }
        }
        int executioner = Enchants.level(Enchants.EXECUTIONER, stack);
        if (executioner > 0 && target.getHealth() < target.getMaxHealth() * 0.3F) {
            amount *= 1.05F + executioner * 0.1F;
        }
        return Body.of(attacker).get("weak") > 0 ? amount * 0.4F : amount;
    }

    private static void block(PlayerEntity player, DamageSource source, LivingEntity attacker,
                              LivingHurtEvent event) {
        if (!player.isUsingItem() || source.isBypassArmor() || source.getDirectEntity() == null) {
            return;
        }
        ItemStack using = player.getUseItem();
        ShieldKind shield = using.getItem() instanceof BwShieldItem ? ((BwShieldItem) using.getItem()).kind : null;
        WeaponTable.Stats weapon = using.getItem() instanceof WeaponItem ? ((WeaponItem) using.getItem()).stats : null;
        // Weapons cannot stop arrows.
        if (shield == null && (weapon == null || attacker == null)) {
            return;
        }
        Vector3d to = source.getDirectEntity().position().subtract(player.position()).normalize();
        Vector3d look = player.getViewVector(1.0F);
        double facing = look.x * to.x + look.z * to.z;
        if (facing <= (shield == ShieldKind.TOWER ? -0.3D : 0.0D)) {
            return;
        }
        Body body = Body.of(player);
        int held = using.getUseDuration() - player.getUseItemRemainingTicks();
        int window = shield == null ? 4 : shield.parryTicks;
        clash(player);
        if (attacker != null && held <= window) {
            // Parry: no damage, the attacker is thrown off and you get your counter.
            event.setAmount(0);
            event.setCanceled(true);
            attacker.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2));
            interrupt(attacker, 20);
            body.set("counter", COUNTER_TICKS);
            player.displayClientMessage(new TranslationTextComponent("bladewound.parry"), true);
            return;
        }
        float share = shield != null ? shield.block : weapon.block;
        float perDamage = shield != null ? shield.cost : weapon.twoHanded ? 4.0F : 5.0F;
        int guard = Enchants.level(Enchants.GUARD, using);
        float cost = event.getAmount() * perDamage * (1 - new float[]{0, 0.15F, 0.25F, 0.35F}[guard]);
        if (cost > stamina(body)) {
            spend(body, cost);
            player.getCooldowns().addCooldown(using.getItem(), 40);
            player.stopUsingItem();
            player.displayClientMessage(new TranslationTextComponent("bladewound.guard_break"), true);
            return;
        }
        spend(body, cost);
        event.setAmount(event.getAmount() * (1 - share));
        body.set("blockedAt", (int) player.level.getGameTime());
        if (shield != null) {
            Hand hand = player.getUsedItemHand();
            using.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
            if (shield == ShieldKind.SPIKED && attacker != null) {
                attacker.hurt(DamageSource.thorns(player), 2.0F);
            }
        }
        int riposte = attacker == null ? 0 : Enchants.level(Enchants.RIPOSTE, player.getMainHandItem());
        float chance = COUNTER_CHANCE + new float[]{0, 0.10F, 0.15F, 0.20F}[riposte];
        if (attacker != null && player.getRandom().nextFloat() < chance) {
            body.set("counter", COUNTER_TICKS);
        }
        if (share >= 1) {
            event.setCanceled(true);
        }
    }

    private static void clash(PlayerEntity player) {
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), BladeWound.CLASH.get(),
                SoundCategory.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.2F);
    }

    /** The vanilla shield keeps its own rules, but costs stamina too and needs a free hand. */
    @SubscribeEvent
    public void onVanillaBlock(LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity) || event.getEntityLiving().level.isClientSide) {
            return;
        }
        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        if (player.isBlocking() && player.getUseItem().getItem() == Items.SHIELD
                && event.getSource().getDirectEntity() != null && player.invulnerableTime <= 10) {
            Body body = Body.of(player);
            spend(body, event.getAmount() * 3.5F);
            if (stamina(body) <= 0) {
                player.getCooldowns().addCooldown(Items.SHIELD, 60);
                player.stopUsingItem();
            }
        }
    }

    @SubscribeEvent
    public void onRaise(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() == Items.SHIELD && WeaponItem.holdsTwoHanded(event.getPlayer())) {
            event.setCanceled(true);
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
                boolean riposte = Enchants.level(Enchants.RIPOSTE, attacker.getMainHandItem()) > 0;
                event.setAmount(event.getAmount() + COUNTER_DAMAGE + (riposte ? 1 : 0));
            }
            ItemStack stack = attacker.getMainHandItem();
            int bloodlust = Enchants.level(Enchants.BLOODLUST, stack);
            if (bloodlust > 0 && own.get("drink") == 0) {
                own.set("drink", 40);
                attacker.heal(Math.min(2.0F, event.getAmount() * (0.04F + bloodlust * 0.04F)));
            }
        }
        boolean weak = attacker instanceof PlayerEntity && Body.of(attacker).get("weak") > 0;
        if (!blocked && !weak && attacker != null && attacker.getMainHandItem().getItem() instanceof WeaponItem) {
            proc(attacker.getMainHandItem(), target, body, part);
        }
        boolean covered = (part == Body.LEFT_LEG || part == Body.RIGHT_LEG) && holdsKite(target);
        if (!blocked && !covered) {
            body.damage(part, Math.round(event.getAmount() * 500.0F / Math.max(20.0F, target.getMaxHealth())));
            body.set("calm", 200);
        }
    }

    private static boolean holdsKite(LivingEntity entity) {
        return entity.getOffhandItem().getItem() instanceof BwShieldItem
                && ((BwShieldItem) entity.getOffhandItem().getItem()).kind == ShieldKind.KITE;
    }

    private static void proc(ItemStack stack, LivingEntity target, Body body, int part) {
        Kind kind = ((WeaponItem) stack.getItem()).stats.kind;
        float roll = target.getRandom().nextFloat();
        if (kind == Kind.CUT && roll < BLEED_CHANCE + 0.10F * Enchants.level(Enchants.DEEP_WOUNDS, stack)) {
            body.set("bleed", 160);
        } else if (kind == Kind.BLUNT && roll < FRACTURE_CHANCE + 0.08F * Enchants.level(Enchants.BONEBREAKER, stack)) {
            body.set("fracture" + part, 300);
            if (part == Body.HEAD) {
                target.addEffect(new EffectInstance(Effects.CONFUSION, 120));
            }
        } else if (kind == Kind.CHOP && roll < CRACK_CHANCE + 0.08F * Enchants.level(Enchants.SUNDER, stack)) {
            body.set("crack", 160);
        }
    }

    private static LivingEntity meleeAttacker(DamageSource source) {
        // Spikes of a shield are not a swing.
        return !"thorns".equals(source.getMsgId())
                && source.getDirectEntity() == source.getEntity() && source.getEntity() instanceof LivingEntity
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
        body.countDown("bash");
        body.countDown("drink");
        if (body.get("rest") > 0) {
            body.countDown("rest");
        } else if (body.get("spent") > 0) {
            // Slow while the guard is up.
            float regen = entity.isUsingItem() ? REGEN * 0.3F : REGEN;
            body.set("spent", Math.max(0, body.get("spent") - Math.round(regen * 10)));
        }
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
            boolean tower = entity.getOffhandItem().getItem() instanceof BwShieldItem
                    && ((BwShieldItem) entity.getOffhandItem().getItem()).kind == ShieldKind.TOWER;
            if (tower && entity.isUsingItem()) {
                entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 15, 2, false, false));
            }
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
        int stamina = Math.round(stamina(body));
        signature = signature * 128 + stamina;
        Long last = sent.put(player, signature);
        if (last == null || last != signature) {
            Network.sendTo(player, new DollMessage(health, flags, stamina));
        }
    }
}
