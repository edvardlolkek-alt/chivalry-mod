package com.example.bladewound;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** Our arrow or bolt in flight: picked up as what it was. */
public final class BwArrowEntity extends AbstractArrowEntity {
    private boolean bolt;

    public BwArrowEntity(EntityType<? extends BwArrowEntity> type, World world) {
        super(type, world);
    }

    BwArrowEntity(LivingEntity shooter, World world, boolean bolt) {
        super(Weapons.ARROW.get(), shooter, world);
        this.bolt = bolt;
    }

    /** No random extra damage: the same shot always hurts the same. */
    @Override
    public void setCritArrow(boolean critical) {
        super.setCritArrow(false);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(bolt ? Weapons.BOLT.get() : Weapons.WAR_ARROW.get());
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("bolt", bolt);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        bolt = tag.getBoolean("bolt");
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
