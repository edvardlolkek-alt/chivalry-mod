package com.example.bladewound.client;

import com.example.bladewound.BladeWound;
import com.example.bladewound.Weapons;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientSetup::setup);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    private static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> Weapons.ALL.forEach(weapon -> ItemModelsProperties.register(weapon.get(),
                new ResourceLocation(BladeWound.MOD_ID, "blocking"),
                (stack, world, entity) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                        ? 1.0F : 0.0F)));
    }
}
