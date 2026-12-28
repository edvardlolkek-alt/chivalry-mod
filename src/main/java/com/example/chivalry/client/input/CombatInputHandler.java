package com.example.chivalry.client.input;

import com.example.chivalry.client.anim.Animations;
import com.example.chivalry.client.combat.ClientCombatState;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.config.ClientConfig;
import com.example.chivalry.network.ActionMessage;
import com.example.chivalry.network.CombatNetwork;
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
    private boolean helpShown = true;

    public boolean isHelpShown() {
        return helpShown;
    }

    public boolean isCombatMode() {
        return combatMode;
    }

    public AttackDirection getDirection() {
        return detector.getDirection();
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
        while (KeyBindings.HELP.consumeClick()) {
            helpShown = !helpShown;
        }
        while (KeyBindings.COMBAT_MODE.consumeClick()) {
            combatMode = !combatMode;
            hasLast = false;
            detector.clearSamples();
            minecraft.player.displayClientMessage(new TranslationTextComponent(
                    combatMode ? "chivalry.combat_mode.on" : "chivalry.combat_mode.off"), true);
        }
    }

    /** In combat mode the sword's clicks become attack and block requests. */
    @SubscribeEvent
    public void onClick(InputEvent.ClickInputEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(event.isAttack() || event.isUseItem()) || !combatMode || minecraft.player == null
                || !(minecraft.player.getMainHandItem().getItem() instanceof SwordItem)) {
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
                || !(minecraft.player.getMainHandItem().getItem() instanceof SwordItem)) {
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
