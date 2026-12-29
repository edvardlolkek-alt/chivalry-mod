package com.example.bladewound.client;

import com.example.bladewound.DollMessage;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.Item;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import com.example.bladewound.Network;
import com.example.bladewound.Plans;
import com.example.bladewound.BwShieldItem;
import com.example.bladewound.AttackMessage;
import com.example.bladewound.WeaponItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Optional;

/** Cooldown gate, hitting while blocking, the cooldown line and the health doll. */
public final class ClientEvents {

    private static boolean ready(ClientPlayerEntity player) {
        return player.getAttackStrengthScale(0.0F) >= 0.95F;
    }

    /**
     * Our weapons have their own reach, so their swings go through our own message. No swinging
     * before the weapon has recovered. Mining blocks stays as usual.
     */
    @SubscribeEvent
    public void onClick(InputEvent.ClickInputEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (!event.isAttack() || player == null || !(player.getMainHandItem().getItem() instanceof WeaponItem)) {
            return;
        }
        double reach = Plans.reach(player.getMainHandItem());
        Entity target = aimed(player, reach);
        if (target == null && minecraft.hitResult != null
                && minecraft.hitResult.getType() == RayTraceResult.Type.BLOCK) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (ready(player)) {
            swing(player, target);
        }
    }

    private static void swing(ClientPlayerEntity player, Entity target) {
        Network.sendToServer(new AttackMessage(target == null ? -1 : target.getId(), false));
        player.swing(Hand.MAIN_HAND);
        player.resetAttackStrengthTicker();
    }

    /** The nearest living thing on the crosshair within reach and not behind a block. */
    private static Entity aimed(ClientPlayerEntity player, double reach) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d end = eye.add(player.getViewVector(1.0F).scale(reach));
        RayTraceResult block = player.pick(reach, 1.0F, false);
        double best = block.getType() == RayTraceResult.Type.BLOCK
                ? block.getLocation().distanceToSqr(eye) : reach * reach;
        Entity found = null;
        for (LivingEntity entity : player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(reach + 1.0D),
                other -> other != player && other.isAlive() && other.isPickable() && !other.isSpectator())) {
            AxisAlignedBB box = entity.getBoundingBox().inflate(entity.getPickRadius());
            Optional<Vector3d> hit = box.clip(eye, end);
            double distance = box.contains(eye) ? 0 : hit.map(eye::distanceToSqr).orElse(Double.MAX_VALUE);
            if (distance <= best) {
                best = distance;
                found = entity;
            }
        }
        return found;
    }

    /** Attack while blocking: a weapon hits (block hit), a shield bashes. Vanilla ignores the button here. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (event.phase != TickEvent.Phase.START || player == null || minecraft.screen != null
                || !player.isUsingItem()) {
            return;
        }
        Item using = player.getUseItem().getItem();
        if (!(using instanceof WeaponItem || using instanceof BwShieldItem)) {
            return;
        }
        while (minecraft.options.keyAttack.consumeClick()) {
            if (using instanceof BwShieldItem) {
                Network.sendToServer(new AttackMessage(-1, true));
            } else if (ready(player)) {
                swing(player, aimed(player, Plans.reach(player.getUseItem())));
            }
        }
    }

    /** Vanilla's "in main hand" block repeats our own stat lines, so it is removed. */
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof WeaponItem)) {
            return;
        }
        List<ITextComponent> lines = event.getToolTip();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i) instanceof TranslationTextComponent
                    && ((TranslationTextComponent) lines.get(i)).getKey().equals("item.modifiers.mainhand")) {
                // The blank line, the header, damage and speed.
                for (int n = 0; n < 4 && i - 1 < lines.size(); n++) {
                    lines.remove(i - 1);
                }
                return;
            }
        }
    }

    @SubscribeEvent
    public void onLogout(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        ClientState.reset();
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || player == null
                || player.isCreative() && !(player.getMainHandItem().getItem() instanceof WeaponItem)
                || player.isSpectator() || minecraft.options.hideGui) {
            return;
        }
        MatrixStack matrix = event.getMatrixStack();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        doll(matrix, 8, height / 2 - 30);
        if (player.getMainHandItem().getItem() instanceof WeaponItem) {
            cooldown(minecraft, matrix, width - 96, height - 14, player.getAttackStrengthScale(0.0F));
        }
        stamina(minecraft, matrix, width - 96, height - 36);
    }

    private void cooldown(Minecraft minecraft, MatrixStack matrix, int x, int y, float charge) {
        boolean counter = (ClientState.flags & DollMessage.COUNTER) != 0;
        int colour = counter ? 0xFFFFC830 : charge >= 0.95F ? 0xFF60D060 : 0xFFB0B0B0;
        AbstractGui.fill(matrix, x - 2, y - 2, x + 90, y + 7, 0x90000000);
        AbstractGui.fill(matrix, x, y, x + Math.round(88 * Math.min(1.0F, charge)), y + 5, colour);
        String text = counter ? I18n.get("bladewound.counter")
                : charge >= 0.95F ? I18n.get("bladewound.ready") : Math.round(charge * 100) + "%";
        minecraft.font.drawShadow(matrix, text, x + 88 - minecraft.font.width(text), y - 12, colour);
    }

    private void stamina(Minecraft minecraft, MatrixStack matrix, int x, int y) {
        int value = ClientState.stamina;
        int colour = value < 25 ? 0xFFFF5040 : 0xFF50C8FF;
        AbstractGui.fill(matrix, x - 2, y - 2, x + 90, y + 7, 0x90000000);
        AbstractGui.fill(matrix, x, y, x + Math.round(88 * value / 100.0F), y + 5, colour);
        String text = I18n.get("bladewound.stamina") + " " + value;
        minecraft.font.drawShadow(matrix, text, x - 8 - minecraft.font.width(text), y - 2, colour);
    }

    /** The doll faces away, like the player: its left is on the left. */
    private void doll(MatrixStack matrix, int x, int y) {
        part(matrix, 0, x + 9, y, 10, 10);
        part(matrix, 1, x + 7, y + 11, 14, 20);
        part(matrix, 2, x + 1, y + 11, 5, 20);
        part(matrix, 3, x + 22, y + 11, 5, 20);
        part(matrix, 4, x + 7, y + 32, 6, 22);
        part(matrix, 5, x + 15, y + 32, 6, 22);
        if ((ClientState.flags & DollMessage.BLEEDING) != 0) {
            // Falling drops.
            int fall = (int) (System.currentTimeMillis() / 60 % 16);
            for (int i = 0; i < 3; i++) {
                int drop = y + 16 + (fall + i * 6) % 18;
                AbstractGui.fill(matrix, x + 31 + i * 4, drop, x + 33 + i * 4, drop + 3, 0xFFE02020);
            }
        }
    }

    private void part(MatrixStack matrix, int part, int x, int y, int w, int h) {
        float health = ClientState.HEALTH[part] / 100.0F;
        int red = health > 0.5F ? Math.round((1 - health) * 2 * 230) : 230;
        int green = health > 0.5F ? 200 : Math.round(health * 2 * 200);
        boolean cracked = (ClientState.flags & DollMessage.CRACKED) != 0 && part == 1;
        AbstractGui.fill(matrix, x - 1, y - 1, x + w + 1, y + h + 1, cracked ? 0xFFFF8800 : 0xC0000000);
        AbstractGui.fill(matrix, x, y, x + w, y + h, 0xE0000000 | red << 16 | green << 8 | 40);
        if ((ClientState.flags & 1 << part) != 0) {
            // A broken bone: a white zigzag across the part.
            for (int i = 0; i < w; i++) {
                int dy = y + h / 2 + (i % 4 < 2 ? i % 4 : 3 - i % 4) * 2 - 1;
                AbstractGui.fill(matrix, x + i, dy, x + i + 1, dy + 2, 0xFFFFFFFF);
            }
        }
    }
}
