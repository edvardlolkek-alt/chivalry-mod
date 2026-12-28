package com.example.chivalry.client.hud;

import com.example.chivalry.client.anim.Animations;
import com.example.chivalry.client.combat.ClientCombatState;
import com.example.chivalry.client.input.CombatInputHandler;
import com.example.chivalry.client.input.KeyBindings;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatState;
import com.example.chivalry.config.ClientConfig;
import net.minecraft.util.math.MathHelper;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class DirectionHud {
    private static final int GOLD = 0xFFFFD040;
    private static final int DIM = 0x60FFFFFF;
    private static final int RED = 0xFFFF5040;
    private static final int BLUE = 0xFF60B0FF;
    private static final int GREEN = 0xFF60D060;
    private static final int GREY = 0xFFB0B0B0;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int PANEL = 0x90000000;
    private static final int RADIUS = 22;
    private static final String[] HELP = {"attack", "wheel", "block", "feint", "morph", "combo", "mode"};

    private final CombatInputHandler input;

    public DirectionHud(CombatInputHandler input) {
        this.input = input;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || minecraft.player == null
                || !input.isCombatMode() || minecraft.options.hideGui) {
            return;
        }
        MatrixStack matrix = event.getMatrixStack();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int x = width / 2;
        int y = height / 2;

        CombatState state = ClientCombatState.getState();
        boolean attacking = state == CombatState.WINDUP || state == CombatState.RELEASE
                || state == CombatState.RECOVERY;
        AttackDirection direction = attacking ? ClientCombatState.getDirection() : input.getDirection();
        int colour = colourOf(state);

        arrow(matrix, x, y - RADIUS, 0, -1, direction == AttackDirection.OVERHEAD ? colour : DIM);
        arrow(matrix, x, y + RADIUS, 0, 1, direction == AttackDirection.STAB ? colour : DIM);
        arrow(matrix, x - RADIUS, y, -1, 0, direction == AttackDirection.SLASH_LEFT ? colour : DIM);
        arrow(matrix, x + RADIUS, y, 1, 0, direction == AttackDirection.SLASH_RIGHT ? colour : DIM);

        int top = y + RADIUS + 10;
        label(minecraft, matrix, I18n.get(direction.translationKey()), x, top, colour);
        if (state != CombatState.IDLE) {
            bar(matrix, x, top + 12, 34, ClientCombatState.getProgress(), colour);
            label(minecraft, matrix, I18n.get(state.translationKey()), x, top + 18, colour);
        } else if (ClientCombatState.hasRiposte()) {
            label(minecraft, matrix, I18n.get("chivalry.riposte_ready"), x, top + 12, RED);
        }

        drawThreat(minecraft, matrix, x, y, y - RADIUS - 24);
        drawStamina(minecraft, matrix, x, height - 60);
        drawHelp(minecraft, matrix);
    }

    private static int colourOf(CombatState state) {
        switch (state) {
            case RELEASE:
                return RED;
            case BLOCK:
                return BLUE;
            case RECOVERY:
            case STAGGER:
                return GREY;
            default:
                return GOLD;
        }
    }

    /**
     * A red mark on a ring around the crosshair for every enemy swinging nearby (top = in front),
     * the name of the closest swing, and one hint about what to do now.
     */
    private void drawThreat(Minecraft minecraft, MatrixStack matrix, int x, int y, int labelY) {
        PlayerEntity me = minecraft.player;
        PlayerEntity closest = null;
        double best = Double.MAX_VALUE;
        double closestAngle = 0;
        for (PlayerEntity other : minecraft.level.players()) {
            double distance = other.distanceToSqr(me);
            if (other == me || distance > 49 || me.isAlliedTo(other) || other.isSpectator()) {
                continue;
            }
            CombatState state = Animations.get(other.getId()).getState();
            if (state != CombatState.WINDUP && state != CombatState.RELEASE) {
                continue;
            }
            double yaw = Math.toDegrees(Math.atan2(-(other.getX() - me.getX()), other.getZ() - me.getZ()));
            double angle = MathHelper.wrapDegrees(yaw - me.yRot);
            double radians = Math.toRadians(angle);
            int markX = x + (int) Math.round(Math.sin(radians) * 58);
            int markY = y - (int) Math.round(Math.cos(radians) * 58);
            AbstractGui.fill(matrix, markX - 4, markY - 4, markX + 4, markY + 4, PANEL);
            AbstractGui.fill(matrix, markX - 3, markY - 3, markX + 3, markY + 3, RED);
            if (distance < best) {
                best = distance;
                closest = other;
                closestAngle = angle;
            }
        }
        if (closest != null) {
            AttackDirection incoming = Animations.get(closest.getId()).getDirection();
            label(minecraft, matrix, I18n.get("chivalry.threat", I18n.get(incoming.translationKey())),
                    x, labelY, RED);
        }
        if (!ClientConfig.HINTS.get()) {
            return;
        }
        String hint = null;
        if (ClientCombatState.hasRiposte()) {
            hint = "riposte";
        } else if (closest != null && Math.abs(closestAngle) > 70) {
            hint = "turn";
        } else if (closest != null) {
            hint = "block";
        } else if (ClientCombatState.getStaminaRatio() < 0.25F) {
            hint = "tired";
        }
        if (hint != null) {
            label(minecraft, matrix, I18n.get("chivalry.hint." + hint), x, y + 74, WHITE);
        }
    }

    private void drawStamina(Minecraft minecraft, MatrixStack matrix, int x, int y) {
        float ratio = ClientCombatState.getStaminaRatio();
        int colour = ratio < 0.25F ? RED : GREEN;
        AbstractGui.fill(matrix, x - 92, y - 2, x + 92, y + 6, PANEL);
        AbstractGui.fill(matrix, x - 90, y, x - 90 + Math.round(180 * ratio), y + 4, colour);
        label(minecraft, matrix, I18n.get("chivalry.stamina", Math.round(ratio * 100)), x, y - 12, colour);
    }

    private void drawHelp(Minecraft minecraft, MatrixStack matrix) {
        String key = KeyBindings.HELP.getTranslatedKeyMessage().getString();
        if (!input.isHelpShown()) {
            minecraft.font.drawShadow(matrix, I18n.get("chivalry.help.show", key), 6, 6, GREY);
            return;
        }
        int width = 0;
        for (String line : HELP) {
            width = Math.max(width, minecraft.font.width(I18n.get("chivalry.help." + line)));
        }
        String hide = I18n.get("chivalry.help.hide", key);
        width = Math.max(width, minecraft.font.width(hide));
        AbstractGui.fill(matrix, 4, 4, 12 + width, 12 + (HELP.length + 1) * 11, PANEL);
        int y = 8;
        for (String line : HELP) {
            minecraft.font.drawShadow(matrix, I18n.get("chivalry.help." + line), 8, y, WHITE);
            y += 11;
        }
        minecraft.font.drawShadow(matrix, hide, 8, y, GREY);
    }

    private void label(Minecraft minecraft, MatrixStack matrix, String text, int x, int y, int colour) {
        minecraft.font.drawShadow(matrix, text, x - minecraft.font.width(text) / 2.0F, y, colour);
    }

    /** A filled triangle pointing to (dx, dy). */
    private void arrow(MatrixStack matrix, int x, int y, int dx, int dy, int colour) {
        for (int i = 0; i < 6; i++) {
            int along = 3 - i;
            if (dx == 0) {
                AbstractGui.fill(matrix, x - i, y + dy * along, x + i + 1, y + dy * along + 1, colour);
            } else {
                AbstractGui.fill(matrix, x + dx * along, y - i, x + dx * along + 1, y + i + 1, colour);
            }
        }
    }

    private void bar(MatrixStack matrix, int centre, int top, int half, float ratio, int colour) {
        AbstractGui.fill(matrix, centre - half, top, centre + half, top + 3, PANEL);
        AbstractGui.fill(matrix, centre - half, top, centre - half + Math.round(2 * half * ratio), top + 3, colour);
    }
}
