package com.example.bladewound;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** A knife, axe or spear in flight. It lands as an item that can be picked up again. */
public final class ThrownWeaponEntity extends ProjectileItemEntity {
    public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> type, World world) {
        super(type, world);
    }

    ThrownWeaponEntity(LivingEntity thrower, World world) {
        super(Weapons.THROWN.get(), thrower, world);
    }

    @Override
    protected Item getDefaultItem() {
        return Weapons.ALL.get(0).get();
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        ItemStack stack = getItem();
        if (!level.isClientSide && stack.getItem() instanceof WeaponItem) {
            float damage = Plans.damage(stack) * 1.1F;
            if (target.hurt(DamageSource.thrown(this, getOwner()), damage) && target instanceof LivingEntity) {
                Combat.proc(stack, (LivingEntity) target, Body.TORSO);
            }
            land();
        }
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult result) {
        super.onHitBlock(result);
        if (!level.isClientSide) {
            land();
        }
    }

    private void land() {
        ItemStack stack = getItem().copy();
        stack.setDamageValue(stack.getDamageValue() + 2);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_HIT_GROUND, SoundCategory.PLAYERS, 0.8F, 1.2F);
        if (stack.getDamageValue() < stack.getMaxDamage()) {
            ItemEntity item = new ItemEntity(level, getX(), getY(), getZ(), stack);
            item.setDeltaMovement(0, 0.05D, 0);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        remove();
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
