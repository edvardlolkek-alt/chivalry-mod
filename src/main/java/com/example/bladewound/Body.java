package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;

/** Injuries of one creature, stored in its own data. They disappear with death. */
public final class Body {
    public static final int HEAD = 0, TORSO = 1, LEFT_ARM = 2, RIGHT_ARM = 3, LEFT_LEG = 4, RIGHT_LEG = 5;
    public static final int PARTS = 6;

    private final CompoundNBT tag;

    private final LivingEntity entity;

    private Body(LivingEntity entity, CompoundNBT tag) {
        this.entity = entity;
        this.tag = tag;
    }

    public static Body of(LivingEntity entity) {
        CompoundNBT data = entity.getPersistentData();
        if (!data.contains(BladeWound.MOD_ID)) {
            data.put(BladeWound.MOD_ID, new CompoundNBT());
        }
        return new Body(entity, data.getCompound(BladeWound.MOD_ID));
    }

    /** 0..100. Stored as damage, so a fresh tag means a healthy body. */
    public int health(int part) {
        return 100 - tag.getInt("hurt" + part);
    }

    public void damage(int part, int amount) {
        tag.putInt("hurt" + part, Math.max(0, Math.min(100, tag.getInt("hurt" + part) + amount)));
    }

    public java.util.UUID captor() {
        return tag.hasUUID("captor") ? tag.getUUID("captor") : null;
    }

    public void setCaptor(java.util.UUID id) {
        if (id == null) {
            tag.remove("captor");
        } else {
            tag.putUUID("captor", id);
        }
    }

    public int get(String key) {
        return tag.getInt(key);
    }

    public void set(String key, int value) {
        tag.putInt(key, value);
    }

    public void countDown(String key) {
        if (tag.getInt(key) > 0) {
            tag.putInt(key, tag.getInt(key) - 1);
        }
    }

    public boolean broken(int part) {
        return (get("bones") >> part & 1) != 0 && entity.hasEffect(Wounds.FRACTURE.get());
    }

    public boolean crippled(int part) {
        return broken(part) || health(part) < 30;
    }

    public int worstPart() {
        int worst = 0;
        for (int i = 1; i < PARTS; i++) {
            if (health(i) < health(worst)) {
                worst = i;
            }
        }
        return worst;
    }
}
