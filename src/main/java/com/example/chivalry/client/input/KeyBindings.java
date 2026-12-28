package com.example.chivalry.client.input;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {
    private static final String CATEGORY = "key.categories.chivalry";

    public static final KeyBinding COMBAT_MODE =
            new KeyBinding("key.chivalry.combat_mode", GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyBinding HELP =
            new KeyBinding("key.chivalry.help", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyBinding GUIDE =
            new KeyBinding("key.chivalry.guide", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyBinding OVERHEAD = unbound("key.chivalry.overhead");
    public static final KeyBinding SLASH_LEFT = unbound("key.chivalry.slash_left");
    public static final KeyBinding SLASH_RIGHT = unbound("key.chivalry.slash_right");
    public static final KeyBinding STAB = unbound("key.chivalry.stab");

    private KeyBindings() {
    }

    private static KeyBinding unbound(String name) {
        return new KeyBinding(name, GLFW.GLFW_KEY_UNKNOWN, CATEGORY);
    }

    public static void register() {
        ClientRegistry.registerKeyBinding(COMBAT_MODE);
        ClientRegistry.registerKeyBinding(HELP);
        ClientRegistry.registerKeyBinding(GUIDE);
        ClientRegistry.registerKeyBinding(OVERHEAD);
        ClientRegistry.registerKeyBinding(SLASH_LEFT);
        ClientRegistry.registerKeyBinding(SLASH_RIGHT);
        ClientRegistry.registerKeyBinding(STAB);
    }
}
