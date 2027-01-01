package com.example.bladewound.client;

import com.example.bladewound.MedicineItem;
import com.example.bladewound.BladeWound;
import com.example.bladewound.DollMessage;
import com.example.bladewound.WeaponItem;
import com.example.bladewound.BwBowItem;
import com.example.bladewound.ThrowingItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Stamina and cooldown bars bottom right, the health doll on the left. Sprites: tools/gen_hud.py. */
final class Hud {
    private static final ResourceLocation SHEET = new ResourceLocation(BladeWound.MOD_ID, "textures/gui/hud.png");
    /** u, width, height, x and y inside the doll: head, torso, arms, legs. */
    private static final int[][] PARTS = {{0, 12, 12, 10, 0}, {14, 16, 22, 8, 13}, {32, 7, 22, 0, 13},
            {41, 7, 22, 25, 13}, {50, 7, 24, 8, 36}, {59, 7, 24, 17, 36}};
    /** Lags behind the real stamina, so a spent chunk stays visible for a moment. */
    private static float trail = 100;
    private static long last;

    private Hud() {
    }

    private static void sprite(Minecraft minecraft, MatrixStack matrix, int x, int y, int u, int v, int w, int h,
                               int colour) {
        minecraft.getTextureManager().bind(SHEET);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f((colour >> 16 & 255) / 255.0F, (colour >> 8 & 255) / 255.0F, (colour & 255) / 255.0F,
                (colour >>> 24) / 255.0F);
        AbstractGui.blit(matrix, x, y, u, v, w, h, 128, 128);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void bar(Minecraft minecraft, MatrixStack matrix, int x, int y, float share, int colour) {
        sprite(minecraft, matrix, x, y, 0, 32, 112, 13, 0xFFFFFFFF);
        int filled = Math.round(100 * Math.max(0, Math.min(1, share)));
        if (filled > 0) {
            sprite(minecraft, matrix, x + 6, y + 3, 0, 48, filled, 7, colour);
        }
    }

    private static void centered(Minecraft minecraft, MatrixStack matrix, String text, int x, int y, int colour) {
        minecraft.font.drawShadow(matrix, text, x - minecraft.font.width(text) / 2.0F, y, colour);
    }

    static void bars(Minecraft minecraft, MatrixStack matrix, int width, int height) {
        ClientPlayerEntity player = minecraft.player;
        int x = width - 118;
        int y = height - 20;
        long now = System.currentTimeMillis();
        float passed = Math.min(200, now - last);
        last = now;
        int stamina = ClientState.stamina;
        trail = trail < stamina ? stamina : Math.max(stamina, trail - passed * 0.04F);

        boolean low = stamina < 25;
        int colour = low ? (now / 250 % 2 == 0 ? 0xFFFF5446 : 0xFFC83228) : 0xFF46BEF5;
        int top = y - 16;
        bar(minecraft, matrix, x, top, trail / 100.0F, 0xFFE8E8E8);
        int filled = Math.round(100 * stamina / 100.0F);
        if (filled > 0) {
            sprite(minecraft, matrix, x + 6, top + 3, 0, 48, filled, 7, colour);
        }
        sprite(minecraft, matrix, x - 13, top + 1, 0, 64, 11, 11, 0xFFFFFFFF);
        centered(minecraft, matrix, String.valueOf(stamina), x + 56, top + 3, 0xFFFFFF);

        if (player.getMainHandItem().getItem() instanceof WeaponItem) {
            float charge = player.getAttackStrengthScale(0.0F);
            boolean counter = (ClientState.flags & DollMessage.COUNTER) != 0;
            boolean ready = charge >= 0.95F;
            int shade = counter ? 0xFFFFC830 : ready ? 0xFF5AD65A : 0xFFB4A078;
            bar(minecraft, matrix, x, y, charge, shade);
            sprite(minecraft, matrix, x - 13, y + 1, 12, 64, 11, 11, 0xFFFFFFFF);
            String text = counter ? I18n.get("bladewound.counter")
                    : ready ? I18n.get("bladewound.ready") : Math.round(charge * 100) + "%";
            centered(minecraft, matrix, text, x + 56, y + 3, 0xFFFFFF);
        }
    }

    /** What happened to you in battle, in the middle of the screen. */
    static void war(Minecraft minecraft, MatrixStack matrix, int width, int height) {
        int x = width / 2;
        int y = height / 2;
        if (ClientState.down > 0) {
            AbstractGui.fill(matrix, 0, 0, width, height, 0x38800000);
            centered(minecraft, matrix, I18n.get("bladewound.war.down", ClientState.down), x, y - 36, 0xFF7060);
            centered(minecraft, matrix, I18n.get("bladewound.war.wait"), x, y - 24, 0xD0D0D0);
            centered(minecraft, matrix, I18n.get("bladewound.war.surrender"), x, y - 12, 0x909090);
            if (ClientState.revive > 0) {
                bar(minecraft, matrix, x - 56, y + 14, ClientState.revive / 100.0F, 0xFF5AD65A);
            }
        } else if (ClientState.captive > 0) {
            String time = String.format("%d:%02d", ClientState.captive / 60, ClientState.captive % 60);
            centered(minecraft, matrix, I18n.get("bladewound.war.prisoner", time), x, 24, 0xFFC850);
        }
    }

    /** Under the crosshair: the part you would hit, or that the enemy is still too far. */
    static void aim(Minecraft minecraft, MatrixStack matrix, int width, int height, int part, double distance,
                    boolean near) {
        String metres = String.format("%.1f", distance);
        String text = near ? I18n.get("bladewound.part." + part) + "  " + metres : I18n.get("bladewound.far", metres);
        centered(minecraft, matrix, text, width / 2, height / 2 + 10,
                !near ? 0x9A9A9A : part == 0 ? 0xFFC830 : 0x7CE87C);
    }

    /** Strength of the draw or throw under the crosshair; red once the arm is tiring. */
    static void draw(Minecraft minecraft, MatrixStack matrix, int width, int height) {
        ClientPlayerEntity player = minecraft.player;
        if (!player.isUsingItem()) {
            return;
        }
        ItemStack using = player.getUseItem();
        int full;
        if (using.getItem() instanceof BwBowItem) {
            full = Math.round(20 * ((BwBowItem) using.getItem()).draw);
        } else if (using.getItem() instanceof ThrowingItem) {
            full = ((ThrowingItem) using.getItem()).windup();
        } else {
            return;
        }
        int held = player.getTicksUsingItem();
        int x = width / 2 - 25;
        int y = height / 2 + 22;
        AbstractGui.fill(matrix, x - 1, y - 1, x + 51, y + 4, 0x90000000);
        AbstractGui.fill(matrix, x, y, x + 50 * Math.min(held, full) / full, y + 3,
                held > 50 ? 0xFFE0503C : held >= full ? 0xFF7CE87C : 0xFFE8E8E8);
    }

    /** How many bandages or tinctures you carry. */
    private static void supply(Minecraft minecraft, MatrixStack matrix, int x, int y, boolean tincture,
                               boolean needed) {
        ClientPlayerEntity player = minecraft.player;
        int count = 0;
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            ItemStack stack = player.inventory.getItem(i);
            if (stack.getItem() instanceof MedicineItem && ((MedicineItem) stack.getItem()).isTincture() == tincture) {
                count += stack.getCount();
            }
        }
        sprite(minecraft, matrix, x, y, tincture ? 72 : 60, 64, 11, 11, 0xFFFFFFFF);
        minecraft.font.drawShadow(matrix, "x" + count, x + 14, y + 2,
                count > 0 ? 0xFFFFFF : needed ? 0xFF7060 : 0xA0A0A0);
    }

    /** The doll faces away, like the player: its left is on the left. */
    static void doll(Minecraft minecraft, MatrixStack matrix, int height) {
        ClientPlayerEntity player = minecraft.player;
        int x = 8;
        int y = height / 2 - 40;
        AbstractGui.fill(matrix, x - 4, y - 4, x + 36, y + 64, 0x70000000);
        AbstractGui.fill(matrix, x - 4, y - 5, x + 36, y - 4, 0xFFC49C4A);
        AbstractGui.fill(matrix, x - 4, y + 64, x + 36, y + 65, 0xFFC49C4A);
        long now = System.currentTimeMillis();
        boolean bleeding = (ClientState.flags & DollMessage.BLEEDING) != 0;
        boolean cracked = (ClientState.flags & DollMessage.CRACKED) != 0;
        boolean broken = false;
        for (int i = 0; i < PARTS.length; i++) {
            int[] p = PARTS[i];
            float health = ClientState.HEALTH[i] / 100.0F;
            int red = health > 0.5F ? 60 + Math.round((1 - health) * 2 * 180) : 240;
            int green = health > 0.5F ? 215 : 30 + Math.round(health * 2 * 185);
            sprite(minecraft, matrix, x + p[3], y + p[4], p[0], 0, p[1], p[2], 0xFF000000 | red << 16 | green << 8 | 60);
            if ((ClientState.flags & 1 << i) != 0) {
                broken = true;
                sprite(minecraft, matrix, x + p[3] + p[1] / 2 - 5, y + p[4] + p[2] / 2 - 5, 36, 64, 11, 11, 0xFFFFFFFF);
            }
        }
        if (bleeding) {
            for (int i = 0; i < PARTS.length; i++) {
                if ((ClientState.flags & 1 << DollMessage.CUT_SHIFT + i) != 0) {
                    int[] p = PARTS[i];
                    int fall = (int) ((now / 60 + i * 5) % 14);
                    sprite(minecraft, matrix, x + p[3] + p[1] / 2 - 5, y + p[4] + p[2] / 2 - 5 + fall, 24, 64, 11, 11,
                            (255 - fall * 14) << 24 | 0xFFFFFF);
                }
            }
        }
        int status = x - 2;
        if (bleeding) {
            sprite(minecraft, matrix, status, y + 68, 24, 64, 11, 11, 0xFFFFFFFF);
            status += 13;
        }
        if (broken) {
            sprite(minecraft, matrix, status, y + 68, 36, 64, 11, 11, 0xFFFFFFFF);
            status += 13;
        }
        if (cracked) {
            sprite(minecraft, matrix, status, y + 68, 48, 64, 11, 11, 0xFFFFFFFF);
        }
        supply(minecraft, matrix, x - 2, y + 81, false, bleeding);
        supply(minecraft, matrix, x - 2, y + 94, true, broken);
        if (now / 400 % 2 == 0) {
            if (bleeding) {
                minecraft.font.drawShadow(matrix, I18n.get("bladewound.need_bandage"), x - 2, y + 108, 0xFF6050);
            }
            if (broken) {
                minecraft.font.drawShadow(matrix, I18n.get("bladewound.need_tincture"), x - 2, y + 118, 0xF0E0B0);
            }
        }
    }
}
