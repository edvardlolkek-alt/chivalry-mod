package com.example.chivalry.client.anim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.util.Map;

/** Swaps the player model in both skin renderers. */
public final class ModelInstaller {
    private ModelInstaller() {
    }

    public static void install() {
        Map<String, PlayerRenderer> renderers = Minecraft.getInstance().getEntityRenderDispatcher().getSkinMap();
        try {
            for (Field field : LivingRenderer.class.getDeclaredFields()) {
                // Found by type, so it works with both development and obfuscated names.
                if (EntityModel.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    for (Map.Entry<String, PlayerRenderer> entry : renderers.entrySet()) {
                        field.set(entry.getValue(), new CombatPlayerModel<>("slim".equals(entry.getKey())));
                    }
                    return;
                }
            }
            LogManager.getLogger().error("Player model field not found, third person animations are off");
        } catch (IllegalAccessException e) {
            LogManager.getLogger().error("Could not replace the player model", e);
        }
    }
}
