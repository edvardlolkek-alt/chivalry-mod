package com.example.chivalry;

import com.example.chivalry.client.ClientSetup;
import com.example.chivalry.combat.ServerCombat;
import com.example.chivalry.command.ChivalryCommands;
import com.example.chivalry.config.CommonConfig;
import com.example.chivalry.network.CombatNetwork;
import com.example.chivalry.weapon.Weapons;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(ChivalryMod.MOD_ID)
public class ChivalryMod {
    public static final String MOD_ID = "chivalry";
    private static final Logger LOGGER = LogManager.getLogger();

    public ChivalryMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onCommonSetup);
        Weapons.register(modBus);
        MinecraftForge.EVENT_BUS.register(new ServerCombat());
        MinecraftForge.EVENT_BUS.register(new ChivalryCommands());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.init(modBus));
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(CombatNetwork::register);
        LOGGER.info("Chivalry Combat Overhaul loaded");
    }
}
