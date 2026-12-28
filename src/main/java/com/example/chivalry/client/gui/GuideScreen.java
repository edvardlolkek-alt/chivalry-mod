package com.example.chivalry.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

/** A one-page lesson for new players. */
public final class GuideScreen extends Screen {
    private static final int LINES = 17;

    public GuideScreen() {
        super(new TranslationTextComponent("chivalry.guide.title"));
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix);
        int left = Math.max(8, width / 2 - 160);
        int y = Math.max(8, height / 2 - (LINES * 11) / 2 - 14);
        drawCenteredString(matrix, font, title, width / 2, y, 0xFFD040);
        y += 18;
        for (int i = 1; i <= LINES; i++) {
            String line = I18n.get("chivalry.guide." + i);
            font.drawShadow(matrix, line, left, y, line.startsWith("*") ? 0xFFD040 : 0xFFFFFF);
            y += 11;
        }
        super.render(matrix, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
