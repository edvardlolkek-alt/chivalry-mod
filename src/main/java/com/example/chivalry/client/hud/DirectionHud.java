package com.example.chivalry.client.hud;

import com.example.chivalry.client.combat.ClientAttackState;
import com.example.chivalry.client.input.CombatInputHandler;
import com.example.chivalry.combat.AttackDirection;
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
        boolean attacking = ClientAttackState.isAttacking();
        AttackDirection direction = attacking ? ClientAttackState.getDirection() : input.getDirection();

        draw(minecraft, matrix, "^", x, y - RADIUS, direction == AttackDirection.OVERHEAD);
        draw(minecraft, matrix, "v", x, y + RADIUS, direction == AttackDirection.STAB);
        draw(minecraft, matrix, "<", x - RADIUS, y, direction == AttackDirection.SLASH_LEFT);
        draw(minecraft, matrix, ">", x + RADIUS, y, direction == AttackDirection.SLASH_RIGHT);

        String name = I18n.get(direction.translationKey());
        minecraft.font.drawShadow(matrix, name, x - minecraft.font.width(name) / 2.0F, y + RADIUS + 10, ACTIVE);

        if (attacking) {
            int top = y + RADIUS + 22;
            AbstractGui.fill(matrix, x - 30, top, x + 30, top + 3, 0x80000000);
            AbstractGui.fill(matrix, x - 30, top, x - 30 + Math.round(60 * ClientAttackState.getProgress()),
                    top + 3, ACTIVE);
            String phase = I18n.get(ClientAttackState.getPhase().translationKey());
            minecraft.font.drawShadow(matrix, phase, x - minecraft.font.width(phase) / 2.0F, top + 6, IDLE | 0xFF000000);
        }
    }

    private void draw(Minecraft minecraft, MatrixStack matrix, String symbol, int x, int y, boolean active) {
        minecraft.font.drawShadow(matrix, symbol, x - minecraft.font.width(symbol) / 2.0F, y - 4,
                active ? ACTIVE : IDLE);
    }
}
