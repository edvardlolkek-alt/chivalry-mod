package com.example.chivalry.client.input;

import com.example.chivalry.client.anim.Animations;
import com.example.chivalry.client.combat.ClientCombatState;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.config.ClientConfig;
import com.example.chivalry.network.ActionMessage;
import com.example.chivalry.network.CombatNetwork;
import com.example.chivalry.weapon.Weapons;
import com.example.chivalry.weapon.WeaponItem;
import com.example.chivalry.combat.Trait;
import com.example.chivalry.combat.WeaponProfile;
import com.example.chivalry.client.gui.GuideScreen;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraftforge.client.event.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Reads the GLFW cursor position each frame. While the mouse is grabbed the position is unbounded,
 * so the difference is real mouse movement even when the camera cannot pitch further.
 * The camera itself is never touched.
 */
public final class CombatInputHandler {
    private final DirectionDetector detector = new DirectionDetector();
    private final double[] cursorX = new double[1];
    private final double[] cursorY = new double[1];
    private double lastX;
    private double lastY;
    private boolean hasLast;
    private boolean combatMode;
    private boolean blockHeld;
    private boolean helpShown;
    private boolean greeted;
    private Item lastHeld;

    public boolean isHelpShown() {
        return helpShown;
    }

    public boolean isCombatMode() {
        return combatMode;
    }

    public AttackDirection getDirection() {
        return detector.getDirection();
    }

    private void setCombatMode(boolean on) {
        combatMode = on;
        hasLast = false;
        detector.clearSamples();
    }

    private static boolean isDedicatedWeapon(Item item) {
        if (item instanceof WeaponItem) {
            WeaponProfile profile = ((WeaponItem) item).getProfile();
            return !profile.has(Trait.MINES) && !profile.has(Trait.DIGS) && !profile.has(Trait.BREAKS_BLOCKS);
        }
        return item instanceof SwordItem;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            combatMode = false;
            ClientCombatState.reset();
            blockHeld = false;
            Animations.clear();
            greeted = false;
            lastHeld = null;
            return;
        }
        if (!minecraft.player.isAlive()) {
            ClientCombatState.reset();
        }
        if (!minecraft.isPaused()) {
            ClientCombatState.tick();
            Animations.tick();
        }
        if (blockHeld && (!minecraft.options.keyUse.isDown() || minecraft.screen != null || !combatMode)) {
            blockHeld = false;
            send(ActionMessage.Type.BLOCK_RELEASE);
        }
        if (!greeted) {
            greeted = true;
            minecraft.player.displayClientMessage(new TranslationTextComponent("chivalry.welcome",
                    KeyBindings.GUIDE.getTranslatedKeyMessage()), false);
        }
        Item held = minecraft.player.getMainHandItem().getItem();
        if (held != lastHeld) {
            lastHeld = held;
            // Only real weapons switch the mode by themselves, so axes and tools keep working.
            if (ClientConfig.AUTO_COMBAT.get()) {
                setCombatMode(isDedicatedWeapon(held));
            }
        }
        while (KeyBindings.GUIDE.consumeClick()) {
            minecraft.setScreen(new GuideScreen());
        }
        while (KeyBindings.HELP.consumeClick()) {
            helpShown = !helpShown;
        }
        while (KeyBindings.COMBAT_MODE.consumeClick()) {
            setCombatMode(!combatMode);
            minecraft.player.displayClientMessage(new TranslationTextComponent(
                    combatMode ? "chivalry.combat_mode.on" : "chivalry.combat_mode.off"), true);
        }
    }

    /** In combat mode the sword's clicks become attack and block requests. */
    @SubscribeEvent
    public void onClick(InputEvent.ClickInputEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(event.isAttack() || event.isUseItem()) || !combatMode || minecraft.player == null
                || !Weapons.isWeapon(minecraft.player.getMainHandItem().getItem())) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (event.isAttack()) {
            send(ActionMessage.Type.ATTACK);
        } else if (!blockHeld) {
            blockHeld = true;
            send(ActionMessage.Type.BLOCK_PRESS);
        }
    }

    /** Wheel up: stab. Wheel down: overhead. The hotbar does not scroll meanwhile. */
    @SubscribeEvent
    public void onScroll(InputEvent.MouseScrollEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!combatMode || !ClientConfig.WHEEL_ATTACKS.get() || minecraft.player == null
                || event.getScrollDelta() == 0
                || !Weapons.isWeapon(minecraft.player.getMainHandItem().getItem())) {
            return;
        }
        event.setCanceled(true);
        detector.force(event.getScrollDelta() > 0 ? AttackDirection.STAB : AttackDirection.OVERHEAD);
        send(ActionMessage.Type.ATTACK);
    }

    private void send(ActionMessage.Type type) {
        CombatNetwork.sendToServer(new ActionMessage(type, detector.getDirection()));
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!combatMode || minecraft.player == null || minecraft.screen != null
                || !minecraft.mouseHandler.isMouseGrabbed()) {
            // Skip the jump the cursor makes when a screen opens or closes.
            hasLast = false;
            detector.clearSamples();
            return;
        }

        GLFW.glfwGetCursorPos(minecraft.getWindow().getWindow(), cursorX, cursorY);
        double moveX = hasLast ? cursorX[0] - lastX : 0;
        double moveY = hasLast ? cursorY[0] - lastY : 0;
        lastX = cursorX[0];
        lastY = cursorY[0];
        hasLast = true;

        if (KeyBindings.OVERHEAD.isDown()) {
            detector.force(AttackDirection.OVERHEAD);
        } else if (KeyBindings.SLASH_LEFT.isDown()) {
            detector.force(AttackDirection.SLASH_LEFT);
        } else if (KeyBindings.SLASH_RIGHT.isDown()) {
            detector.force(AttackDirection.SLASH_RIGHT);
        } else if (KeyBindings.STAB.isDown()) {
            detector.force(AttackDirection.STAB);
        } else {
            double sensitivity = ClientConfig.SENSITIVITY.get();
            detector.update(Util.getMillis(), moveX * sensitivity, moveY * sensitivity,
                    ClientConfig.WINDOW_MS.get(), ClientConfig.THRESHOLD.get(), ClientConfig.DOMINANCE.get(),
                    ClientConfig.VERTICAL_BIAS.get());
        }
    }
}
