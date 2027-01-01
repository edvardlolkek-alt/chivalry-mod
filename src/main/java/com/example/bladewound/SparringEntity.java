package com.example.bladewound;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * A partner for practising duels. It guards, feints, ripostes, circles and steps back like a player,
 * and nobody dies: a lethal blow ends the round and both are healed.
 */
public final class SparringEntity extends CreatureEntity {
    public static final int READY = 0, GUARD = 1, WINDUP = 2;
    private static final DataParameter<Integer> STANCE =
            EntityDataManager.defineId(SparringEntity.class, DataSerializers.INT);

    // Per level: ticks between decisions, chance to guard, wind-up ticks, feint, dodge, pause after a blow.
    private static final int[] REACT = {14, 10, 6, 3};
    private static final float[] GUARDS = {0.2F, 0.4F, 0.6F, 0.8F};
    private static final int[] WIND = {18, 14, 11, 8};
    private static final float[] FEINT = {0.0F, 0.08F, 0.18F, 0.28F};
    private static final float[] DODGE = {0.0F, 0.1F, 0.2F, 0.3F};
    private static final int[] PAUSE = {22, 14, 8, 3};

    private UUID partner;
    private int level_ = 1;
    private int timer;
    private int cooldown = 30;
    private float stamina = 100;
    private float side = 1;
    /** The body part the next blow goes for. */
    int aim = Body.TORSO;
    private int landed, taken, blocked, wins, losses;

    public SparringEntity(EntityType<? extends SparringEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap attributes() {
        return MobEntity.createMobAttributes().add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D).build();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STANCE, READY);
    }

    public int stance() {
        return entityData.get(STANCE);
    }

    private void stance(int value, int ticks) {
        entityData.set(STANCE, value);
        timer = ticks;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SwimGoal(this));
    }

    void train(PlayerEntity player, ItemStack weapon) {
        partner = player.getUUID();
        arm(weapon);
        for (int i = 0; i < Army.ARMOR_SLOTS.length; i++) {
            String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
            setItemSlot(Army.ARMOR_SLOTS[i], new ItemStack(Army.item("brigandine_" + pieces[i])));
        }
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            setDropChance(slot, 0.0F);
        }
        setPersistenceRequired();
        name();
    }

    private void arm(ItemStack weapon) {
        setItemSlot(EquipmentSlotType.MAINHAND, weapon);
        boolean shield = weapon.getItem() instanceof WeaponItem && !((WeaponItem) weapon.getItem()).stats.twoHanded;
        setItemSlot(EquipmentSlotType.OFFHAND, shield ? Army.shield(true) : ItemStack.EMPTY);
    }

    private void name() {
        setCustomName(new TranslationTextComponent("bladewound.spar.name",
                new TranslationTextComponent("bladewound.spar.level." + level_)));
        setCustomNameVisible(true);
    }

    private double reach(ItemStack weapon) {
        return weapon.getItem() instanceof WeaponItem ? Plans.reach(weapon) : 3.0D;
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (level.isClientSide || !isAlive()) {
            return;
        }
        PlayerEntity enemy = partner == null ? null : level.getPlayerByUUID(partner);
        if (enemy == null || !enemy.isAlive() || enemy.isSpectator() || distanceTo(enemy) > 24) {
            stance(READY, 0);
            return;
        }
        if (stance() != GUARD) {
            stamina = Math.min(100, stamina + 0.6F);
        }
        cooldown = Math.max(0, cooldown - 1);
        timer = Math.max(0, timer - 1);
        getLookControl().setLookAt(enemy, 40.0F, 40.0F);
        yRot = yHeadRot;
        yBodyRot = yHeadRot;
        ItemStack weapon = getMainHandItem();
        double range = reach(weapon) * 0.9D;
        double distance = distanceTo(enemy);

        if (stance() == WINDUP) {
            move(enemy, distance, range - 0.4D);
            if (timer == 0) {
                strike(enemy, distance);
            }
            return;
        }
        if (stance() == GUARD) {
            getMoveControl().strafe(distance < range - 0.8D ? -0.3F : 0.0F, side * 0.2F);
            if (timer == 0) {
                stance(READY, 0);
            }
            return;
        }
        // While recovering it keeps a step out of range.
        move(enemy, distance, cooldown > 8 ? range + 0.6D : range - 0.4D);
        if (tickCount % REACT[level_] != 0) {
            return;
        }
        if (random.nextInt(6) == 0) {
            side = -side;
        }
        boolean threatened = enemy.getAttackStrengthScale(0.0F) >= 0.9F
                && distance <= reach(enemy.getMainHandItem()) + 0.8D && !enemy.isUsingItem();
        if (threatened && stamina > 15 && random.nextFloat() < GUARDS[level_]) {
            stance(GUARD, 14 + random.nextInt(16));
        } else if (cooldown == 0 && distance <= range + 0.3D && stamina >= 12) {
            float roll = random.nextFloat();
            // Better fighters go for the head and legs more often.
            aim = roll < 0.08F + 0.07F * level_ ? Body.HEAD : roll < 0.3F + 0.08F * level_
                    ? random.nextBoolean() ? Body.LEFT_LEG : Body.RIGHT_LEG
                    : roll < 0.75F ? Body.TORSO : random.nextBoolean() ? Body.LEFT_ARM : Body.RIGHT_ARM;
            stance(WINDUP, WIND[level_]);
        }
    }

    private void move(PlayerEntity enemy, double distance, double wanted) {
        if (distance > wanted + 1.5D) {
            getNavigation().moveTo(enemy, 1.1D);
        } else {
            getNavigation().stop();
            float forward = distance > wanted + 0.2D ? 0.7F : distance < wanted - 0.5D ? -0.6F : 0.0F;
            getMoveControl().strafe(forward, side * (level_ > 0 ? 0.4F : 0.0F));
        }
    }

    private void strike(PlayerEntity enemy, double distance) {
        stance(READY, 0);
        double speed = getMainHandItem().getItem() instanceof WeaponItem ? Plans.speed(getMainHandItem()) : 1.0D;
        if (random.nextFloat() < FEINT[level_]) {
            // Drops the blow to draw out a block, then comes again at once.
            cooldown = 6;
            return;
        }
        stamina -= 12;
        cooldown = (int) Math.max(8, 20 / speed) + PAUSE[level_];
        swing(Hand.MAIN_HAND);
        if (distance > reach(getMainHandItem()) + 0.4D || !canSee(enemy)) {
            return;
        }
        enemy.invulnerableTime = 0;
        Body.of(enemy).set("spar", 300);
        if (doHurtTarget(enemy)) {
            landed++;
        } else {
            // Parried or dodged: open for a moment.
            cooldown += 16;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level.isClientSide || source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
        }
        if (!(source.getEntity() instanceof PlayerEntity)) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) source.getEntity();
        partner = player.getUUID();
        boolean bash = player.isUsingItem() && player.getUseItem().getItem() instanceof BwShieldItem;
        boolean missile = source.getDirectEntity() != player;
        Vector3d to = player.position().subtract(position()).normalize();
        Vector3d look = getViewVector(1.0F);
        if (stance() == GUARD && !bash && (!missile || !getOffhandItem().isEmpty())
                && look.x * to.x + look.z * to.z > 0.3D) {
            stamina -= amount * 2.5F;
            blocked++;
            level.playSound(null, getX(), getY(), getZ(), BladeWound.CLASH.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (stamina <= 0) {
                stamina = 0;
                stance(READY, 0);
                cooldown = 40;
                player.displayClientMessage(new TranslationTextComponent("bladewound.spar.broken"), true);
            } else {
                // Riposte.
                cooldown = level_ > 0 ? 0 : cooldown;
                stance(READY, 0);
            }
            return false;
        }
        if (bash) {
            stance(READY, 0);
            cooldown = 25;
        }
        invulnerableTime = 0;
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            taken++;
            if (!missile && random.nextFloat() < DODGE[level_]) {
                setDeltaMovement(-to.x * 0.6D, 0.2D, -to.z * 0.6D);
            }
        }
        return hurt;
    }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != Hand.MAIN_HAND || !(held.isEmpty() || held.getItem() instanceof WeaponItem)) {
            return super.mobInteract(player, hand);
        }
        if (!level.isClientSide) {
            partner = player.getUUID();
            if (!held.isEmpty()) {
                // A copy: the bot is a practice tool, not a chest.
                arm(held.copy());
            } else if (player.isShiftKeyDown()) {
                spawnAtLocation(Army.item("sparring_bot"));
                remove();
            } else {
                level_ = (level_ + 1) % REACT.length;
                name();
                player.displayClientMessage(getCustomName(), true);
            }
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    private void endRound(ServerPlayerEntity player, boolean won) {
        if (won) {
            wins++;
        } else {
            losses++;
        }
        player.sendMessage(new TranslationTextComponent(won ? "bladewound.spar.won" : "bladewound.spar.lost",
                wins, losses), Util.NIL_UUID);
        player.sendMessage(new TranslationTextComponent("bladewound.spar.stats", taken, landed, blocked),
                Util.NIL_UUID);
        restore(this);
        restore(player);
        landed = taken = blocked = 0;
        stamina = 100;
        stance(READY, 0);
        cooldown = 60;
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static void restore(LivingEntity entity) {
        entity.setHealth(entity.getMaxHealth());
        entity.removeEffect(Wounds.BLEEDING.get());
        entity.removeEffect(Wounds.FRACTURE.get());
        entity.removeEffect(Effects.MOVEMENT_SLOWDOWN);
        entity.removeEffect(Effects.CONFUSION);
        Body body = Body.of(entity);
        for (int i = 0; i < Body.PARTS; i++) {
            body.damage(i, -100);
        }
        body.set("spent", 0);
        body.set("crack", 0);
        body.set("spar", 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("level", level_);
        if (partner != null) {
            tag.putUUID("partner", partner);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        level_ = Math.max(0, Math.min(REACT.length - 1, tag.getInt("level")));
        partner = tag.hasUUID("partner") ? tag.getUUID("partner") : null;
    }

    /** Before anything else reacts to a death: a practice round is over instead. */
    public static final class Rounds {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onDeath(LivingDeathEvent event) {
            LivingEntity entity = event.getEntityLiving();
            if (entity.level.isClientSide || event.getSource() == DamageSource.OUT_OF_WORLD) {
                return;
            }
            if (entity instanceof SparringEntity) {
                SparringEntity bot = (SparringEntity) entity;
                PlayerEntity enemy = bot.partner == null ? null : entity.level.getPlayerByUUID(bot.partner);
                if (enemy instanceof ServerPlayerEntity) {
                    event.setCanceled(true);
                    bot.endRound((ServerPlayerEntity) enemy, true);
                }
            } else if (entity instanceof ServerPlayerEntity && Body.of(entity).get("spar") > 0) {
                for (SparringEntity bot : entity.level.getEntitiesOfClass(SparringEntity.class,
                        entity.getBoundingBox().inflate(32.0D))) {
                    if (entity.getUUID().equals(bot.partner)) {
                        event.setCanceled(true);
                        bot.endRound((ServerPlayerEntity) entity, false);
                        return;
                    }
                }
            }
        }
    }
}
