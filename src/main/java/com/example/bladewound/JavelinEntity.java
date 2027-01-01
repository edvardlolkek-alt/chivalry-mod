package com.example.bladewound;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** A thrown javelin: it sticks where it lands and is picked up like an arrow. */
public final class JavelinEntity extends AbstractArrowEntity {
    /** Damage of this throw, set by how long it was wound up. */
    private float damage = 9.0F;

    public JavelinEntity(EntityType<? extends JavelinEntity> type, World world) {
        super(type, world);
    }

    JavelinEntity(LivingEntity thrower, World world, float damage) {
        super(Weapons.JAVELIN_FLYING.get(), thrower, world);
        this.damage = damage;
    }

    /** The item it came from. */
    public ItemStack item() {
        return new ItemStack(Weapons.JAVELIN.get());
    }

    @Override
    protected ItemStack getPickupItem() {
        return item();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult result) {
        if (level.isClientSide) {
            return;
        }
        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (target.hurt(DamageSource.thrown(this, owner == null ? this : owner), damage)) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.TRIDENT_HIT, SoundCategory.PLAYERS, 1.0F, 1.2F);
            // It falls out of the body, so a thrower with five of them does not lose them for good.
            if (pickup == PickupStatus.ALLOWED) {
                spawnAtLocation(item(), 0.1F);
            }
            remove();
        } else {
            // Stopped by a shield or a parry: it bounces off and drops.
            setDeltaMovement(getDeltaMovement().scale(-0.1D));
            yRot += 180.0F;
            yRotO += 180.0F;
            if (getDeltaMovement().lengthSqr() < 1.0E-7D) {
                if (pickup == PickupStatus.ALLOWED) {
                    spawnAtLocation(item(), 0.1F);
                }
                remove();
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("javelin", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("javelin");
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
