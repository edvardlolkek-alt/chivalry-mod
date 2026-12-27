package com.example.chivalry.client;

import com.example.chivalry.client.anim.FirstPersonAnimator;
import com.example.chivalry.client.anim.ModelInstaller;
import com.example.chivalry.client.hud.DirectionHud;
import com.example.chivalry.client.input.CombatInputHandler;
import com.example.chivalry.client.input.KeyBindings;
import com.example.chivalry.config.ClientConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Only loaded on the physical client. */
public final class ClientSetup {
    private ClientSetup() {
    }

    public static void init(IEventBus modBus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modBus.addListener(ClientSetup::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            KeyBindings.register();
            CombatInputHandler input = new CombatInputHandler();
            MinecraftForge.EVENT_BUS.register(input);
            MinecraftForge.EVENT_BUS.register(new DirectionHud(input));
            MinecraftForge.EVENT_BUS.register(new FirstPersonAnimator(input));
            ModelInstaller.install();
        });
    }
}
