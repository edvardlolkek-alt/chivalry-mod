package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Bleeding and broken bones as real status effects. Milk does not help: each has its own cure. */
public final class Wounds {
    private static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, BladeWound.MOD_ID);

    public static final RegistryObject<Effect> BLEEDING = EFFECTS.register("bleeding", Bleeding::new);
    public static final RegistryObject<Effect> FRACTURE = EFFECTS.register("fracture", Wound::new);

    public static final RegistryObject<Effect> INSPIRED = EFFECTS.register("inspired", Inspired::new);

    private static final class Inspired extends Effect {
        private Inspired() {
            super(EffectType.BENEFICIAL, 0xF0C040);
        }
    }

    private static final class Bleed extends DamageSource {
        private Bleed() {
            super("bladewound.bleed");
            bypassArmor();
        }
    }

    private static final DamageSource BLEED = new Bleed();

    private static class Wound extends Effect {
        private Wound() {
            super(EffectType.HARMFUL, 0xC8BFA8);
        }

        private Wound(int colour) {
            super(EffectType.HARMFUL, colour);
        }

        public List<ItemStack> getCurativeItems() {
            return new ArrayList<>();
        }
    }

    private static final class Bleeding extends Wound {
        private Bleeding() {
            super(0xB01818);
        }

        @Override
        public boolean isDurationEffectTick(int duration, int amplifier) {
            return duration % (amplifier > 0 ? 30 : 50) == 0;
        }

        @Override
        public void applyEffectTick(LivingEntity entity, int amplifier) {
            entity.hurt(BLEED, 1.0F);
        }
    }

    private Wounds() {
    }

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    /** A second cut while bleeding makes it run faster. */
    static void bleed(LivingEntity target, int part, int ticks) {
        Body body = Body.of(target);
        body.set("cuts", (target.hasEffect(BLEEDING.get()) ? body.get("cuts") : 0) | 1 << part);
        int amplifier = target.hasEffect(BLEEDING.get()) ? 1 : 0;
        target.addEffect(new EffectInstance(BLEEDING.get(), ticks, amplifier, false, true, true));
    }

    static void fracture(LivingEntity target, int part, int ticks) {
        Body body = Body.of(target);
        int bones = target.hasEffect(FRACTURE.get()) ? body.get("bones") : 0;
        body.set("bones", bones | 1 << part);
        target.addEffect(new EffectInstance(FRACTURE.get(), ticks, 0, false, false, true));
        // The shock of a breaking bone: Slowness III for four seconds.
        target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 2));
    }
}
