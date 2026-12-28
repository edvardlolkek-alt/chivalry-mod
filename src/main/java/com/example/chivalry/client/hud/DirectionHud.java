package com.example.chivalry.client.hud;

import com.example.chivalry.client.combat.ClientCombatState;
import com.example.chivalry.client.input.CombatInputHandler;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatState;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class DirectionHud {
    private static final int GOLD = 0xFFFFD040;
    private static final int DIM = 0x60FFFFFF;
    private static final int RED = 0xFFFF5040;
    private static final int BLUE = 0xFF60B0FF;
    private static final int GREEN = 0xFF60D060;
    private static final int GREY = 0xFFB0B0B0;
    private static final int PANEL = 0x90000000;
    private static final int RADIUS = 22;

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
        }

        drawStamina(minecraft, matrix, x, height - 60);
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

    private void drawStamina(Minecraft minecraft, MatrixStack matrix, int x, int y) {
        float ratio = ClientCombatState.getStaminaRatio();
        int colour = ratio < 0.25F ? RED : GREEN;
        AbstractGui.fill(matrix, x - 92, y - 2, x + 92, y + 6, PANEL);
        AbstractGui.fill(matrix, x - 90, y, x - 90 + Math.round(180 * ratio), y + 4, colour);
        label(minecraft, matrix, I18n.get("chivalry.stamina", Math.round(ratio * 100)), x, y - 12, colour);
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
