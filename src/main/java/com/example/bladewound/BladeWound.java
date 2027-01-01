package com.example.bladewound;

import com.example.bladewound.client.ClientSetup;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(BladeWound.MOD_ID)
public final class BladeWound {
    public static final String MOD_ID = "bladewound";

    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);
    public static final RegistryObject<SoundEvent> CLASH = sound("clash");

    public BladeWound() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Weapons.register(modBus);
        Wounds.register(modBus);
        Army.register(modBus);
        SOUNDS.register(modBus);
        Network.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, War.CONFIG);
        MinecraftForge.EVENT_BUS.register(new War());
        MinecraftForge.EVENT_BUS.register(new Combat());
        MinecraftForge.EVENT_BUS.register(new ClassMessage.Login());
        MinecraftForge.EVENT_BUS.register(new SparringEntity.Rounds());
        // A plain check: the server must never even look at the client classes.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init();
        }
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(MOD_ID, name)));
    }
}
