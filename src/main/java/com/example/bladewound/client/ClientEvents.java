package com.example.bladewound.client;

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

    private static boolean offNext;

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
        // With a weapon in each hand they take turns.
        offNext = WeaponItem.paired(player) && !offNext;
        player.swing(WeaponItem.paired(player) && !offNext ? Hand.OFF_HAND : Hand.MAIN_HAND);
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
        Hud.doll(minecraft, matrix, height);
        Hud.bars(minecraft, matrix, width, height);
    }
}
