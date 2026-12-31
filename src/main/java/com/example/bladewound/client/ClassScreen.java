package com.example.bladewound.client;

import com.example.bladewound.BladeWound;
import com.example.bladewound.ClassMessage;
import com.example.bladewound.Network;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;

/** Four cards side by side; a click chooses the class. */
public final class ClassScreen extends Screen {
    private static final int CARD = 70, HEIGHT = 124, GAP = 4;

    ClassScreen() {
        super(new TranslationTextComponent("bladewound.classes"));
    }

    private int left(int index) {
        int total = ClassMessage.CLASSES.length * (CARD + GAP) - GAP;
        return (width - total) / 2 + index * (CARD + GAP);
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private int cardAt(double x, double y) {
        for (int i = 0; i < ClassMessage.CLASSES.length; i++) {
            if (x >= left(i) && x < left(i) + CARD && y >= top() && y < top() + HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partial) {
        renderBackground(matrix);
        drawCenteredString(matrix, font, title, width / 2, top() - 18, 0xFFE0A0);
        int hovered = cardAt(mouseX, mouseY);
        for (int i = 0; i < ClassMessage.CLASSES.length; i++) {
            String id = ClassMessage.CLASSES[i];
            int x = left(i);
            int y = top();
            boolean chosen = ClientState.playerClass == i;
            int frame = chosen ? 0xFFFFC830 : hovered == i ? 0xFFFFFFFF : 0xFF5A5058;
            fill(matrix, x, y, x + CARD, y + HEIGHT, frame);
            fill(matrix, x + 1, y + 1, x + CARD - 1, y + HEIGHT - 1, 0xF0181418);
            minecraft.getTextureManager().bind(new ResourceLocation(BladeWound.MOD_ID,
                    "textures/gui/class_" + id + ".png"));
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            blit(matrix, x + 3, y + 3, 0, 0, 64, 96, 64, 96);
            drawCenteredString(matrix, font, new TranslationTextComponent("bladewound.class." + id),
                    x + CARD / 2, y + 102, chosen ? 0xFFC830 : 0xFFFFFF);
            if (chosen) {
                drawCenteredString(matrix, font, new TranslationTextComponent("bladewound.class.chosen"),
                        x + CARD / 2, y + 113, 0x7CE87C);
            }
        }
        super.render(matrix, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int card = cardAt(x, y);
        if (button == 0 && card >= 0) {
            Network.sendToServer(new ClassMessage(card));
            minecraft.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        // The same key closes the menu.
        if (ClientSetup.CLASSES.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
