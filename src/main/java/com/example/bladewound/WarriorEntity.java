package com.example.bladewound;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * A soldier of one of the two armies. Fights the other army, anyone wearing its armour, monsters and
 * whoever strikes first. The army follows from the entity type.
 */
public final class WarriorEntity extends CreatureEntity {
    public WarriorEntity(EntityType<? extends WarriorEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap attributes() {
        return MobEntity.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D).build();
    }

    public boolean crusader() {
        return getType() == Army.CRUSADER.get();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SwimGoal(this));
        goalSelector.addGoal(2, new Fight(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7D));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.addGoal(7, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WarriorEntity.class, 10, true, false,
                other -> other.getType() != getType()));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false,
                player -> Army.wearsEnemyArmour((PlayerEntity) player, crusader())));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, MonsterEntity.class, true));
    }

    /** Strikes as often and as far as the weapon in hand allows. */
    private static final class Fight extends MeleeAttackGoal {
        private final WarriorEntity warrior;
        private int struck;

        private Fight(WarriorEntity warrior) {
            super(warrior, 1.0D, true);
            this.warrior = warrior;
        }

        @Override
        protected double getAttackReachSqr(LivingEntity target) {
            ItemStack weapon = warrior.getMainHandItem();
            double reach = weapon.getItem() instanceof WeaponItem ? Plans.reach(weapon) * 0.85D : 2.0D;
            double range = reach + target.getBbWidth() / 2;
            return range * range;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distance) {
            ItemStack weapon = warrior.getMainHandItem();
            double speed = weapon.getItem() instanceof WeaponItem ? Plans.speed(weapon) : 1.0D;
            // A little slower than a player, so that a fight can be followed.
            int wait = (int) Math.max(12, 26 / speed);
            if (distance <= getAttackReachSqr(target) && warrior.tickCount - struck >= wait) {
                struck = warrior.tickCount;
                warrior.swing(Hand.MAIN_HAND);
                target.invulnerableTime = 0;
                warrior.doHurtTarget(target);
            }
        }
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!level.isClientSide && tickCount % 80 == 0 && getTarget() == null) {
            heal(1.0F);
        }
    }

    /** No friendly fire, and some frontal blows are caught on the shield or blade. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof WarriorEntity && source.getEntity().getType() == getType()) {
            return false;
        }
        if (!level.isClientSide && source.getDirectEntity() instanceof LivingEntity) {
            Vector3d to = source.getDirectEntity().position().subtract(position()).normalize();
            Vector3d look = getViewVector(1.0F);
            float chance = getOffhandItem().getItem() instanceof BwShieldItem ? 0.35F : 0.18F;
            if (look.x * to.x + look.z * to.z > 0.4D && random.nextFloat() < chance) {
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, SoundCategory.NEUTRAL,
                        1.0F, 0.9F + random.nextFloat() * 0.3F);
                setLastHurtByMob((LivingEntity) source.getDirectEntity());
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    void arm(ItemStack weapon) {
        setItemSlot(EquipmentSlotType.MAINHAND, weapon);
        ItemStack shield = ItemStack.EMPTY;
        if (weapon.getItem() instanceof WeaponItem) {
            WeaponTable.Stats stats = ((WeaponItem) weapon.getItem()).stats;
            // Daggers go without.
            if (!stats.twoHanded && Blueprint.CLASS.getOrDefault(
                    weapon.getItem().getRegistryName().getPath(), 0) != Blueprint.DAGGER) {
                shield = Army.shield(crusader());
            }
        }
        setItemSlot(EquipmentSlotType.OFFHAND, shield);
    }

    /** A random weapon of one class, and the army's armour. */
    void equip(int weaponClass) {
        List<String> ids = new ArrayList<>();
        Blueprint.CLASS.forEach((id, bit) -> {
            if (bit == weaponClass && !Legends.is(id)) {
                ids.add(id);
            }
        });
        arm(new ItemStack(Army.item(ids.get(random.nextInt(ids.size())))));
        for (EquipmentSlotType slot : Army.ARMOR_SLOTS) {
            setItemSlot(slot, new ItemStack(Army.armour(crusader(), slot)));
        }
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            setDropChance(slot, 0.0F);
        }
        setPersistenceRequired();
    }

    /** Hand a warrior any weapon of the mod; the old one comes back to you. */
    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != Hand.MAIN_HAND || !(held.getItem() instanceof WeaponItem)) {
            return super.mobInteract(player, hand);
        }
        if (!level.isClientSide) {
            ItemStack old = getMainHandItem().copy();
            arm(held.copy());
            if (!player.isCreative()) {
                player.setItemInHand(hand, old);
            }
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }
}
