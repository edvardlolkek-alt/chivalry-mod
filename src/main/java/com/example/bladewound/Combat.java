package com.example.bladewound;

import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.inventory.EquipmentSlotType;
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
    /** Two weapons: faster, but each hit is weaker and a little cheaper. */
    private static final float PAIR_SPEED = -0.15F;
    /** Share of the second weapon's damage and stamina added to a double strike. */
    private static final float PAIR_DAMAGE = 0.35F;
    private static final float PAIR_STAMINA = 0.8F;
    private static final float PAIR_BLOCK = 0.15F;
    private static final float HEAD_BONUS = 1.25F;
    private static final float COMBO_BONUS = 1.25F;
    /** Share of damage a wide two-handed swing does to those beside the target. */
    private static final float CLEAVE = 0.4F;
    /** Stamina to stop one point of damage with a weapon. */
    private static final float BLOCK_ONE_HANDED = 2.8F, BLOCK_TWO_HANDED = 2.3F;
    /** A guard raised again this soon after lowering it cannot parry. */
    private static final int PARRY_RECOVERY = 12;
    private static final UUID CALIPHATE_ID = UUID.fromString("5b0a1f4e-7a2d-4e4b-9d55-1c8e2f6a9b10");
    private static final UUID PLATE_ID = UUID.fromString("6c2b7a10-9d0e-4f57-a4c1-52b1f0e9a771");
    private static final UUID CRUSADER_ID = UUID.fromString("9c3e7d21-44b0-4f0a-8f9e-2a6d5b1c7e42");
    private static final UUID PAIR_ID = UUID.fromString("0f2b2f6e-1c6d-4a57-9c0e-6d7f0c2b1a03");

    private static final UUID ARM_ID = UUID.fromString("0f2b2f6e-1c6d-4a57-9c0e-6d7f0c2b1a01");
    private static final UUID ARMOR_ID = UUID.fromString("0f2b2f6e-1c6d-4a57-9c0e-6d7f0c2b1a02");

    private final Map<ServerPlayerEntity, Long> sent = new WeakHashMap<>();

    private static final float MAX_STAMINA = 100.0F;
    /** Stamina is stored in tenths spent, so a fresh body is full. */
    private static final float REGEN = 1.2F;
    public static final float DODGE_COST = 25.0F;
    public static final float THROW_COST = 20.0F;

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
                && player.getAttackStrengthScale(0.5F) < EARLY) {
            event.setCanceled(true);
        }
    }

    /** No vanilla jumping criticals: hopping must not be the best way to fight. */
    @SubscribeEvent
    public void onCritical(CriticalHitEvent event) {
        Item held = event.getPlayer().getMainHandItem().getItem();
        if (held instanceof WeaponItem || held instanceof ThrowingItem) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** One swing: pays stamina, then hits if the target is within this weapon's reach. */
    /** How recovered the server wants a weapon to be. Lower than the client, so lag costs no hits. */
    private static final float EARLY = 0.7F;

    /** Which part of the target the view ray points at: the same maths for the hit and for the hint on screen. */
    public static int partAt(LivingEntity target, Vector3d eye, Vector3d look) {
        double height = Math.max(0.1D, target.getBbHeight());
        double top = target.getY() + height;
        AxisAlignedBB box = target.getBoundingBox().inflate(0.2D, 0.05D, 0.2D);
        Optional<Vector3d> entry = box.clip(eye, eye.add(look.scale(8.0D)));
        if (entry.isPresent() && entry.get().y >= box.maxY - 0.01D) {
            return Body.HEAD;
        }
        double flat = look.x * look.x + look.z * look.z;
        // The point of the ray nearest to the middle of the body: that is what the crosshair covers.
        double t = flat < 1.0E-4D ? 0
                : ((target.getX() - eye.x) * look.x + (target.getZ() - eye.z) * look.z) / flat;
        double share = flat < 1.0E-4D ? (look.y < 0 ? 1 : 0) : (Math.min(top, eye.y + look.y * t) - target.getY()) / height;
        double yaw = Math.toRadians(target.yBodyRot);
        // Towards the target's right hand.
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double side = (eye.x + look.x * t - target.getX()) * rightX + (eye.z + look.z * t - target.getZ()) * rightZ;
        double across = flat < 1.0E-4D ? 0 : (look.x * rightX + look.z * rightZ) / Math.sqrt(flat);
        if (share > 0.74D) {
            return Body.HEAD;
        }
        // Seen from the side, the near arm and leg are in front.
        boolean sideways = Math.abs(across) > 0.75D;
        boolean right = sideways ? across < 0 : side > 0;
        if (share < 0.38D) {
            return right ? Body.RIGHT_LEG : Body.LEFT_LEG;
        }
        if (sideways ? share > 0.5D : Math.abs(side) > target.getBbWidth() * 0.36D) {
            return right ? Body.RIGHT_ARM : Body.LEFT_ARM;
        }
        return Body.TORSO;
    }

    private static final float SHOT_HEAD_BONUS = 1.6F;

    static void swing(ServerPlayerEntity player, int targetId, int aim) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof WeaponItem) || player.getAttackStrengthScale(0.5F) < EARLY
                || player.isUsingItem() || War.helpless(player)) {
            return;
        }
        Body body = Body.of(player);
        float cost = swingCost(player);
        if (stamina(body) < cost) {
            return;
        }
        spend(body, cost);
        if (WeaponItem.paired(player)) {
            player.getOffhandItem().hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(Hand.OFF_HAND));
        }
        Fx.trail(player, SwingStyle.of((WeaponItem) stack.getItem()), Plans.reach(stack));
        Entity target = targetId < 0 ? null : player.level.getEntity(targetId);
        if (target instanceof LivingEntity && target != player && target.isAlive() && target.isAttackable()
                && visible(player, target) && distance(player, target) <= Plans.reach(stack) + 1.25D) {
            body.set("aimAt", target.getId());
            body.set("aim", Math.max(0, Math.min(Body.PARTS - 1, aim)) + 1);
            body.set("charge", Math.round(player.getAttackStrengthScale(0.5F) * 100));
            // Our own cooldown already stops spam, so quick weapons must not lose hits to the hurt pause.
            target.invulnerableTime = 0;
            player.attack(target);
            body.set("aim", 0);
        } else {
            player.resetAttackStrengthTicker();
        }
    }

    public static float swingCost(PlayerEntity player) {
        float cost = Plans.stamina(player.getMainHandItem());
        return WeaponItem.paired(player) ? cost + Plans.stamina(player.getOffhandItem()) * PAIR_STAMINA : cost;
    }

    /** A short dash: costs stamina, and for a few ticks nothing can touch you. */
    static void dodge(ServerPlayerEntity player) {
        Body body = Body.of(player);
        if (body.get("dodge") > 0 || stamina(body) < DODGE_COST || player.isUsingItem() || War.helpless(player)
                || body.broken(Body.LEFT_LEG) || body.broken(Body.RIGHT_LEG)) {
            return;
        }
        spend(body, DODGE_COST);
        body.set("dodge", 30);
        body.set("iframes", 6);
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.6F, 1.5F);
    }

    @SubscribeEvent
    public void onDodged(LivingAttackEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!entity.level.isClientSide && entity instanceof PlayerEntity && event.getSource().getDirectEntity() != null
                && Body.of(entity).get("iframes") > 0) {
            event.setCanceled(true);
        }
    }

    private static final java.util.Set<String> THROWABLE = new java.util.HashSet<>(java.util.Arrays.asList(
            "knife", "dagger", "hatchet", "hand_axe", "short_spear", "spear"));

    public static boolean throwable(ItemStack stack) {
        return stack.getItem() instanceof WeaponItem
                && THROWABLE.contains(stack.getItem().getRegistryName().getPath());
    }

    /** power 0..1: how far the arm was drawn back. */
    static void hurl(ServerPlayerEntity player, ItemStack stack, float power) {
        ThrowingItem item = (ThrowingItem) stack.getItem();
        if (!item.usableBy(player)) {
            ClassMessage.refuse(player);
            return;
        }
        Body body = Body.of(player);
        if (player.getCooldowns().isOnCooldown(item) || stamina(body) < item.stamina || War.helpless(player)) {
            return;
        }
        spend(body, item.stamina);
        player.getCooldowns().addCooldown(item, item.pause);
        launch(player, stack, item.velocity * (0.5F + 0.5F * power), item.spread * (2.0F - power),
                0.55F + 0.45F * power);
    }

    /** Attack button with a ranged weapon: lower a drawn bow or arm, or loose a loaded crossbow. */
    static void ranged(ServerPlayerEntity player) {
        ItemStack stack = player.getMainHandItem();
        if (War.helpless(player)) {
            return;
        }
        if (stack.getItem() instanceof BwCrossbowItem && CrossbowItem.isCharged(stack)) {
            // Steady when aimed, wild from the hip.
            float spread = player.isUsingItem() ? 0.25F : 4.0F;
            player.stopUsingItem();
            CrossbowItem.performShooting(player.level, player, Hand.MAIN_HAND, stack, 3.15F, spread);
            stack.getOrCreateTag().putBoolean("Charged", false);
            player.getCooldowns().addCooldown(stack.getItem(), 8);
        } else if (player.isUsingItem() && drawn(player.getUseItem())) {
            player.getCooldowns().addCooldown(player.getUseItem().getItem(), 10);
            player.stopUsingItem();
        }
    }

    /** Held drawn, this tires the arm. */
    public static boolean drawn(ItemStack stack) {
        return stack.getItem() instanceof BwBowItem || stack.getItem() instanceof ThrowingItem;
    }

    static void toss(ServerPlayerEntity player) {
        for (Hand hand : new Hand[]{Hand.OFF_HAND, Hand.MAIN_HAND}) {
            if (player.getItemInHand(hand).getItem() instanceof ThrowingItem) {
                hurl(player, player.getItemInHand(hand), 0.7F);
                return;
            }
        }
        ItemStack stack = player.getMainHandItem();
        Body body = Body.of(player);
        if (!throwable(stack) || body.get("toss") > 0 || stamina(body) < THROW_COST || player.isUsingItem()
                || War.helpless(player)) {
            return;
        }
        spend(body, THROW_COST);
        body.set("toss", 15);
        launch(player, stack, 1.7F, 0.8F, 1.0F);
    }

    private static void launch(ServerPlayerEntity player, ItemStack stack, float velocity, float spread,
                               float strength) {
        ProjectileEntity flying;
        if (stack.getItem() == Weapons.JAVELIN.get()) {
            flying = new JavelinEntity(player, player.level, ((ThrowingItem) stack.getItem()).thrown * strength);
        } else {
            ThrownWeaponEntity weapon = new ThrownWeaponEntity(player, player.level);
            ItemStack one = stack.copy();
            one.setCount(1);
            weapon.setItem(one);
            weapon.strength = strength;
            flying = weapon;
        }
        flying.shootFromRotation(player, player.xRot, player.yRot, 0.0F, velocity, spread);
        player.level.addFreshEntity(flying);
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                SoundCategory.PLAYERS, 1.0F, 1.1F);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
    }

    /** Eyes or the middle of the body: a target half behind a wall can still be hit. */
    private static boolean visible(PlayerEntity player, Entity target) {
        return player.canSee(target) || player.level.clip(new RayTraceContext(player.getEyePosition(1.0F),
                target.getBoundingBox().getCenter(), RayTraceContext.BlockMode.COLLIDER,
                RayTraceContext.FluidMode.NONE, player)).getType() == RayTraceResult.Type.MISS;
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
        if (body.get("bash") > 0 || stamina(body) < 25 || War.helpless(player)) {
            return;
        }
        body.set("bash", kind == ShieldKind.BUCKLER ? 40 : 60);
        spend(body, 25);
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
            target.hurt(DamageSource.playerAttack(player),
                    kind.bashDamage + Plans.sum(player.getUseItem(), Plans.BASH));
            target.knockback(0.8F, -look.x, -look.z);
            target.hurtMarked = true;
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2));
            interrupt(target, 20);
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
            if (beside(attacker, target)) {
                if (!cleaves(attacker.getMainHandItem())) {
                    event.setCanceled(true);
                    return;
                }
                event.setAmount(Plans.damage(attacker.getMainHandItem()) * CLEAVE);
            } else {
                Body own = Body.of(attacker);
                if (own.get("aim") > 0 && own.get("charge") < 100) {
                    // A swing accepted early because of lag is not weakened for it.
                    float charge = own.get("charge") / 100.0F;
                    event.setAmount(event.getAmount() / (0.2F + charge * charge * 0.8F));
                }
            }
            event.setAmount(attackBonus((PlayerEntity) attacker, target, event.getAmount()));
            Body.of(attacker).set("raw", Math.round(event.getAmount() * 100));
        }
        if (target instanceof PlayerEntity) {
            block((PlayerEntity) target, source, attacker, event);
        }
    }

    /** Caught by the sweep of a swing aimed at somebody else. */
    private static boolean beside(LivingEntity attacker, LivingEntity target) {
        if (!(attacker instanceof PlayerEntity)) {
            return false;
        }
        Body own = Body.of(attacker);
        return own.get("aim") > 0 && own.get("aimAt") != target.getId();
    }

    /** Two-handed edges carry through a crowd; points, hammers and small blades do not. */
    private static boolean cleaves(ItemStack stack) {
        WeaponTable.Stats stats = ((WeaponItem) stack.getItem()).stats;
        return stats.twoHanded && stats.kind != Kind.BLUNT
                && !"spear".equals(stack.getItem().getRegistryName().getPath());
    }

    private static float attackBonus(PlayerEntity attacker, LivingEntity target, float amount) {
        ItemStack stack = attacker.getMainHandItem();
        if (WeaponItem.paired(attacker)) {
            // Both blades land at once.
            amount += Plans.damage(attacker.getOffhandItem()) * PAIR_DAMAGE;
        }
        float duel = Plans.sum(stack, Plans.DUEL);
        float crowd = Plans.sum(stack, Plans.CROWD);
        if (duel > 0 || crowd > 0) {
            int enemies = attacker.level.getEntitiesOfClass(LivingEntity.class,
                    attacker.getBoundingBox().inflate(5.0D), other -> other != attacker && other.isAlive()
                            && (other instanceof IMob || other instanceof PlayerEntity && !other.isAlliedTo(attacker))).size();
            if (enemies <= 1) {
                amount += ((WeaponItem) stack.getItem()).stats.damage * duel;
            }
            if (enemies >= 3) {
                amount += ((WeaponItem) stack.getItem()).stats.damage * crowd;
            }
        }
        if (target.getHealth() < target.getMaxHealth() * 0.3F) {
            amount *= 1 + Plans.sum(stack, Plans.EXECUTE);
        }
        Vector3d look = target.getViewVector(1.0F);
        Vector3d to = attacker.position().subtract(target.position()).normalize();
        if (look.x * to.x + look.z * to.z < -0.5D) {
            amount *= 1 + Plans.sum(stack, Plans.BACK);
        }
        return amount;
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
        int window = shield == null ? 5 : shield.parryTicks + Math.round(Plans.sum(using, Plans.PARRY));
        clash(player);
        Fx.sparks(player, attacker != null && held <= window && body.get("weakGuard") == 0);
        Fx.impact(player, ImpactMessage.TAKEN, 0.5F);
        if (attacker != null) {
            Fx.impact(attacker, ImpactMessage.STOPPED, 0.7F);
        }
        if (attacker != null && held <= window && body.get("weakGuard") == 0) {
            // Parry: no damage, the attacker is thrown off and you get your counter.
            event.setAmount(0);
            event.setCanceled(true);
            attacker.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2));
            interrupt(attacker, 20);
            body.set("counter", COUNTER_TICKS);
            player.displayClientMessage(new TranslationTextComponent("bladewound.parry"), true);
            return;
        }
        boolean pair = shield == null && WeaponItem.paired(player);
        float share = Math.min(1.0F, Plans.block(using) + (pair ? PAIR_BLOCK : 0));
        float perDamage = shield != null ? shield.cost : weapon.twoHanded ? BLOCK_TWO_HANDED : BLOCK_ONE_HANDED;
        // Heavy heads jar the arm: axes and hammers wear a guard down faster.
        Kind blow = attacker == null ? null : kindOf(attacker.getMainHandItem());
        perDamage *= blow == Kind.BLUNT ? 1.3F : blow == Kind.CHOP ? 1.15F : 1.0F;
        float cost = event.getAmount() * perDamage * (1 + Plans.sum(using, Plans.COST));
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
        float chance = COUNTER_CHANCE + Plans.sum(using, Plans.COUNTER);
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
            spend(body, event.getAmount() * 2.0F);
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
        // A hit interrupts bandaging.
        if (target instanceof PlayerEntity && target.isUsingItem()
                && target.getUseItem().getItem() instanceof MedicineItem) {
            ((PlayerEntity) target).getCooldowns().addCooldown(target.getUseItem().getItem(), 20);
            target.stopUsingItem();
        }
        Body body = Body.of(target);
        boolean blocked = body.get("blockedAt") == (int) target.level.getGameTime() && body.get("blockedAt") != 0;
        LivingEntity attacker = meleeAttacker(source);
        int part = hitPart(source, target);

        if (attacker instanceof PlayerEntity) {
            Body own = Body.of(attacker);
            if (own.get("counter") > 0 && !beside(attacker, target)) {
                own.set("counter", 0);
                // Added after armour, so it is pure damage.
                event.setAmount(event.getAmount() + COUNTER_DAMAGE);
            }
            ItemStack stack = attacker.getMainHandItem();
            if (stack.getItem() instanceof WeaponItem) {
                improve((PlayerEntity) attacker, target, stack, own, blocked, event);
                if (!blocked && !beside(attacker, target)) {
                    reward((PlayerEntity) attacker, target, own, part, event);
                }
            }
        }
        if (!blocked && attacker != null && attacker.getMainHandItem().getItem() instanceof ThrowingItem) {
            proc(attacker.getMainHandItem(), target, part);
        }
        if (!blocked && attacker != null && attacker.getMainHandItem().getItem() instanceof WeaponItem
                && !beside(attacker, target)) {
            proc(attacker.getMainHandItem(), target, part);
        }
        if (!blocked) {
            if (attacker != null && attacker.getMainHandItem().getItem() instanceof WeaponItem) {
                Fx.hit(target, ((WeaponItem) attacker.getMainHandItem().getItem()).stats.kind, part);
                // Heavier blows shake harder.
                Fx.impact(attacker, ImpactMessage.LANDED, event.getAmount() / 14.0F);
            }
            Fx.impact(target, ImpactMessage.TAKEN, event.getAmount() / 10.0F);
        }
        Entity direct = source.getDirectEntity();
        Kind kind = attacker != null ? kindOf(attacker.getMainHandItem())
                : direct instanceof BwArrowEntity ? Kind.CUT
                : thrownItem(direct) != null ? kindOf(thrownItem(direct)) : null;
        if (attacker == null && kind != null && !blocked) {
            if (part == Body.HEAD) {
                event.setAmount(event.getAmount() * SHOT_HEAD_BONUS);
                if (source.getEntity() instanceof ServerPlayerEntity) {
                    ServerPlayerEntity shooter = (ServerPlayerEntity) source.getEntity();
                    shooter.playNotifySound(SoundEvents.ARROW_HIT_PLAYER, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    shooter.displayClientMessage(new TranslationTextComponent("bladewound.headshot"), true);
                }
            }
            ItemStack thrown = thrownItem(direct);
            proc(kind, thrown != null ? thrown : ItemStack.EMPTY, target, part);
        }
        WarArmor armour = WarArmor.over(target, part);
        if (armour != null && kind != null) {
            event.setAmount(event.getAmount() * armour.damage(kind));
        }
        boolean covered = (part == Body.LEFT_LEG || part == Body.RIGHT_LEG) && holdsKite(target);
        if (!blocked && !covered) {
            body.damage(part, Math.round(event.getAmount() * 500.0F / Math.max(20.0F, target.getMaxHealth())));
            body.set("calm", 200);
        }
    }

    /** Blueprint effects that act once the hit has landed. */
    private static void improve(PlayerEntity attacker, LivingEntity target, ItemStack stack, Body own,
                                boolean blocked, LivingDamageEvent event) {
        float pierce = Plans.sum(stack, Plans.PIERCE);
        float stopped = own.get("raw") / 100.0F - event.getAmount();
        if (pierce > 0 && stopped > 0 && !blocked) {
            // Give back part of what armour took.
            event.setAmount(event.getAmount() + stopped * pierce);
        }
        float heal = Plans.sum(stack, Plans.HEAL);
        if (heal > 0 && own.get("drink") == 0) {
            own.set("drink", 40);
            attacker.heal(Math.min(2.0F, event.getAmount() * heal));
        }
        float knock = Plans.sum(stack, Plans.KNOCK);
        if (knock > 0 && !blocked) {
            target.knockback(knock, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            target.hurtMarked = true;
        }
        if (attacker.getRandom().nextFloat() < Plans.sum(stack, Plans.HOOK)) {
            interrupt(target, 20);
        }
    }

    /** Aiming for the head and three hits in a row on one enemy both pay off. */
    private static void reward(PlayerEntity attacker, LivingEntity target, Body own, int part,
                               LivingDamageEvent event) {
        if (part == Body.HEAD) {
            event.setAmount(event.getAmount() * HEAD_BONUS);
            attacker.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        int count = own.get("comboTime") > 0 && own.get("comboTarget") == target.getId() ? own.get("combo") + 1 : 1;
        if (count >= 3) {
            event.setAmount(event.getAmount() * COMBO_BONUS);
            attacker.displayClientMessage(new TranslationTextComponent("bladewound.combo"), true);
            attacker.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 1.0F, 0.7F);
            count = 0;
        }
        own.set("combo", count);
        own.set("comboTarget", target.getId());
        own.set("comboTime", 50);
    }

    private static boolean holdsKite(LivingEntity entity) {
        return entity.getOffhandItem().getItem() instanceof BwShieldItem
                && ((BwShieldItem) entity.getOffhandItem().getItem()).kind == ShieldKind.KITE;
    }

    /** What a thrown weapon in flight is made of, or null for anything else. */
    private static ItemStack thrownItem(Entity direct) {
        return direct instanceof ThrownWeaponEntity ? ((ThrownWeaponEntity) direct).getItem()
                : direct instanceof JavelinEntity ? ((JavelinEntity) direct).item() : null;
    }

    static Kind kindOf(ItemStack stack) {
        return stack.getItem() instanceof WeaponItem ? ((WeaponItem) stack.getItem()).stats.kind
                : stack.getItem() instanceof ThrowingItem ? ((ThrowingItem) stack.getItem()).kind : null;
    }

    static void proc(ItemStack stack, LivingEntity target, int part) {
        proc(kindOf(stack), stack, target, part);
    }

    private static void proc(Kind kind, ItemStack stack, LivingEntity target, int part) {
        boolean player = target instanceof PlayerEntity;
        WarArmor armour = WarArmor.over(target, part);
        float cutLeft = armour == null ? 1 : armour.effect(Kind.CUT);
        float bluntLeft = armour == null ? 1 : armour.effect(Kind.BLUNT);
        float chopLeft = armour == null ? 1 : armour.effect(Kind.CHOP);
        // Slow weapons get fewer tries, so each try counts for more.
        float weight = stack.getItem() instanceof WeaponItem
                ? Math.max(0.6F, Math.min(1.7F, 1.3F / Plans.speed(stack))) : 1.0F;
        cutLeft *= weight;
        bluntLeft *= weight;
        chopLeft *= weight;
        // Each effect rolls on its own: a blueprint can add a second one.
        if (target.getRandom().nextFloat() < ((kind == Kind.CUT ? BLEED_CHANCE : 0) + Plans.sum(stack, Plans.BLEED)) * cutLeft) {
            Wounds.bleed(target, part, player ? 300 : 160);
            tell(target, "bladewound.bleed_at", part);
        }
        if (target.getRandom().nextFloat() < ((kind == Kind.BLUNT ? FRACTURE_CHANCE : 0) + Plans.sum(stack, Plans.FRACT)) * bluntLeft) {
            Wounds.fracture(target, part, player ? 1200 : 300);
            tell(target, "bladewound.broke_at", part);
            if (part == Body.HEAD) {
                target.addEffect(new EffectInstance(Effects.CONFUSION, 120));
            }
        }
        if (target.getRandom().nextFloat() < ((kind == Kind.CHOP ? CRACK_CHANCE : 0) + Plans.sum(stack, Plans.CRACK)) * chopLeft) {
            Body.of(target).set("crack", 160);
        }
    }

    private static void tell(LivingEntity target, String key, int part) {
        if (target instanceof PlayerEntity) {
            ((PlayerEntity) target).displayClientMessage(
                    new TranslationTextComponent(key, new TranslationTextComponent("bladewound.part." + part)), true);
        }
    }

    private static LivingEntity meleeAttacker(DamageSource source) {
        // Spikes of a shield are not a swing.
        return !"thorns".equals(source.getMsgId())
                && source.getDirectEntity() == source.getEntity() && source.getEntity() instanceof LivingEntity
                ? (LivingEntity) source.getEntity() : null;
    }

    /** Where the attacker was aiming; arrows use where they are. Mobs hit a random part. */
    private static int hitPart(DamageSource source, LivingEntity target) {
        LivingEntity attacker = meleeAttacker(source);
        if (attacker instanceof SparringEntity) {
            return ((SparringEntity) attacker).aim;
        }
        if (attacker instanceof PlayerEntity) {
            Body own = Body.of(attacker);
            if (own.get("aim") > 0 && own.get("aimAt") == target.getId()) {
                return own.get("aim") - 1;
            }
        }
        Entity direct = source.getDirectEntity();
        if (attacker instanceof PlayerEntity) {
            return partAt(target, attacker.getEyePosition(1.0F), attacker.getViewVector(1.0F));
        }
        if (attacker == null && direct != null && direct.getDeltaMovement().lengthSqr() > 1.0E-4D) {
            // Where the line of flight goes through the body.
            return partAt(target, direct.position(), direct.getDeltaMovement().normalize());
        }
        int[] parts = {Body.HEAD, Body.TORSO, Body.TORSO, Body.TORSO, Body.LEFT_ARM, Body.RIGHT_ARM,
                Body.LEFT_LEG, Body.RIGHT_LEG};
        return parts[target.getRandom().nextInt(parts.length)];
    }

    @SubscribeEvent
    public void onGrass(BlockEvent.BreakEvent event) {
        Block block = event.getState().getBlock();
        if (event.getWorld() instanceof World && !event.getPlayer().isCreative()
                && (block == Blocks.GRASS || block == Blocks.TALL_GRASS || block == Blocks.FERN)
                && event.getPlayer().getRandom().nextFloat() < 0.12F) {
            Block.popResource((World) event.getWorld(), event.getPos(),
                    new ItemStack(ForgeRegistries.ITEMS.getValue(
                            new ResourceLocation(BladeWound.MOD_ID, "plantain"))));
        }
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
        if (entity instanceof PlayerEntity) {
            freeShieldHand((PlayerEntity) entity);
            PlayerEntity wearer = (PlayerEntity) entity;
            modifier(entity, Attributes.MOVEMENT_SPEED, CALIPHATE_ID, 0.1D, Army.fullSet(wearer, WarArmor.CALIPHATE));
            modifier(entity, Attributes.MOVEMENT_SPEED, PLATE_ID, -0.08D, Army.fullSet(wearer, WarArmor.PLATE));
            modifier(entity, Attributes.KNOCKBACK_RESISTANCE, CRUSADER_ID, 0.3D,
                    Army.fullSet(wearer, WarArmor.CRUSADER));
            modifier(entity, Attributes.ATTACK_SPEED, PAIR_ID, PAIR_SPEED, WeaponItem.paired(entity));
        }
        Body body = Body.of(entity);
        body.countDown("counter");
        body.countDown("noParry");
        if (entity instanceof PlayerEntity) {
            // Tapping the guard up and down must not give an endless string of parry windows.
            boolean guarding = entity.isUsingItem() && (entity.getUseItem().getItem() instanceof WeaponItem
                    || entity.getUseItem().getItem() instanceof BwShieldItem);
            if (guarding && body.get("guard") == 0) {
                body.set("guard", 1);
                body.set("weakGuard", body.get("noParry") > 0 ? 1 : 0);
            } else if (!guarding && body.get("guard") == 1) {
                body.set("guard", 0);
                body.set("weakGuard", 0);
                body.set("noParry", PARRY_RECOVERY);
            }
        }
        body.countDown("spar");
        if (entity instanceof PlayerEntity && entity.isUsingItem() && drawn(entity.getUseItem())
                && entity.getTicksUsingItem() > 20) {
            spend(body, 0.5F);
            if (stamina(body) < 1) {
                ((PlayerEntity) entity).getCooldowns().addCooldown(entity.getUseItem().getItem(), 20);
                entity.stopUsingItem();
            }
        }
        body.countDown("bash");
        body.countDown("drink");
        body.countDown("dodge");
        body.countDown("iframes");
        body.countDown("toss");
        body.countDown("comboTime");
        if (body.get("rest") > 0) {
            body.countDown("rest");
        } else if (body.get("spent") > 0) {
            // Slow while the guard is up.
            float regen = entity.isUsingItem() ? REGEN * 0.3F : REGEN;
            if (entity instanceof PlayerEntity && Army.fullSet((PlayerEntity) entity, WarArmor.CALIPHATE)) {
                regen *= 1.25F;
            }
            if (body.broken(Body.TORSO)) {
                regen *= 0.5F;
            }
            if (entity instanceof PlayerEntity && Army.fullSet((PlayerEntity) entity, WarArmor.GAMBESON)) {
                regen *= 1.25F;
            }
            if (entity.hasEffect(Wounds.INSPIRED.get())) {
                regen *= 1.8F;
            }
            body.set("spent", Math.max(0, body.get("spent") - Math.round(regen * 10)));
        }
        body.countDown("crack");
        body.countDown("calm");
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

    /** A two-handed weapon leaves no hand for a shield: it goes back to the inventory. */
    private static void freeShieldHand(PlayerEntity player) {
        ItemStack off = player.getOffhandItem();
        if (!WeaponItem.holdsTwoHanded(player)
                || !(off.getItem() instanceof BwShieldItem || off.getItem() == Items.SHIELD)) {
            return;
        }
        ItemStack shield = off.copy();
        player.setItemSlot(EquipmentSlotType.OFFHAND, ItemStack.EMPTY);
        if (!player.inventory.add(shield)) {
            player.drop(shield, false);
        }
        player.displayClientMessage(new TranslationTextComponent("bladewound.no_shield"), true);
    }

    private static void modifier(LivingEntity entity, Attribute attribute, UUID id, double amount, boolean on) {
        ModifiableAttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (on && current == null) {
            instance.addTransientModifier(new AttributeModifier(id, "bladewound", amount,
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
        flags |= player.hasEffect(Wounds.BLEEDING.get()) ? DollMessage.BLEEDING : 0;
        if (player.hasEffect(Wounds.BLEEDING.get())) {
            flags |= body.get("cuts") << DollMessage.CUT_SHIFT;
        }
        flags |= body.get("crack") > 0 ? DollMessage.CRACKED : 0;
        flags |= body.get("counter") > 0 ? DollMessage.COUNTER : 0;
        long signature = flags;
        for (byte value : health) {
            signature = signature * 131 + value;
        }
        int stamina = Math.round(stamina(body));
        signature = signature * 131 + stamina;
        int down = (body.get("down") + 19) / 20;
        int revive = body.get("revive") * 100 / 80;
        int captive = (body.get("captive") + 19) / 20;
        signature = ((signature * 1031 + down) * 131 + revive) * 16411 + captive;
        Long last = sent.put(player, signature);
        if (last == null || last != signature) {
            Network.sendTo(player, new DollMessage(health, flags, stamina, down, revive, captive));
        }
    }
}
