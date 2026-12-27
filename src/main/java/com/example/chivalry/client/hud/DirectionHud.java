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
    private static final int ACTIVE = 0xFFFFD040;
    private static final int IDLE = 0x80FFFFFF;
    private static final int RADIUS = 16;

    private final CombatInputHandler input;

    public DirectionHud(CombatInputHandler input) {
        this.input = input;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL
                || !input.isCombatMode() || minecraft.options.hideGui) {
            return;
        }
        MatrixStack matrix = event.getMatrixStack();
        int x = minecraft.getWindow().getGuiScaledWidth() / 2;
        int y = minecraft.getWindow().getGuiScaledHeight() / 2;
        CombatState state = ClientCombatState.getState();
        boolean attacking = state == CombatState.WINDUP || state == CombatState.RELEASE
                || state == CombatState.RECOVERY;
        AttackDirection direction = attacking ? ClientCombatState.getDirection() : input.getDirection();

        draw(minecraft, matrix, "^", x, y - RADIUS, direction == AttackDirection.OVERHEAD);
        draw(minecraft, matrix, "v", x, y + RADIUS, direction == AttackDirection.STAB);
        draw(minecraft, matrix, "<", x - RADIUS, y, direction == AttackDirection.SLASH_LEFT);
        draw(minecraft, matrix, ">", x + RADIUS, y, direction == AttackDirection.SLASH_RIGHT);

        String name = I18n.get(direction.translationKey());
        minecraft.font.drawShadow(matrix, name, x - minecraft.font.width(name) / 2.0F, y + RADIUS + 10, ACTIVE);

        int top = y + RADIUS + 22;
        if (state != CombatState.IDLE) {
            bar(matrix, x, top, 30, ClientCombatState.getProgress(), ACTIVE);
            String label = I18n.get(state.translationKey());
            minecraft.font.drawShadow(matrix, label, x - minecraft.font.width(label) / 2.0F, top + 6, 0xFFFFFFFF);
        } else if (ClientCombatState.hasRiposte()) {
            String label = I18n.get("chivalry.riposte_ready");
            minecraft.font.drawShadow(matrix, label, x - minecraft.font.width(label) / 2.0F, top, 0xFFFF6040);
        }

        float stamina = ClientCombatState.getStaminaRatio();
        bar(matrix, x, minecraft.getWindow().getGuiScaledHeight() - 58, 60, stamina,
                stamina < 0.25F ? 0xFFE04030 : 0xFF60D060);
    }

    private void bar(MatrixStack matrix, int centre, int top, int half, float ratio, int colour) {
        AbstractGui.fill(matrix, centre - half, top, centre + half, top + 3, 0x80000000);
        AbstractGui.fill(matrix, centre - half, top, centre - half + Math.round(2 * half * ratio), top + 3, colour);
    }

    private void draw(Minecraft minecraft, MatrixStack matrix, String symbol, int x, int y, boolean active) {
        minecraft.font.drawShadow(matrix, symbol, x - minecraft.font.width(symbol) / 2.0F, y - 4,
                active ? ACTIVE : IDLE);
    }
}
