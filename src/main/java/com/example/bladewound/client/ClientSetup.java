package com.example.bladewound.client;

import com.example.bladewound.BladeWound;
import com.example.bladewound.Weapons;
import com.example.bladewound.WeaponItem;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class ClientSetup {
    static final KeyBinding DODGE = new KeyBinding("key.bladewound.dodge", GLFW.GLFW_KEY_V,
            "itemGroup.bladewound");

    private ClientSetup() {
    }

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientSetup::setup);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    private static void setup(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(DODGE);
        event.enqueueWork(() -> Weapons.ALL.forEach(weapon -> ItemModelsProperties.register(weapon.get(),
                new ResourceLocation(BladeWound.MOD_ID, "blocking"),
                (stack, world, entity) -> entity != null && entity.isUsingItem() && (entity.getUseItem() == stack
                        // the second weapon of a pair guards too
                        || entity.getOffhandItem() == stack && entity.getUseItem().getItem() instanceof WeaponItem
                        && WeaponItem.paired(entity)) ? 1.0F : 0.0F)));
    }
}
