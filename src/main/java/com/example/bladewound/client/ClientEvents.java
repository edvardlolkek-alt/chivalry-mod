package com.example.bladewound.client;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.Item;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import com.example.bladewound.Network;
import com.example.bladewound.Body;
import com.example.bladewound.Combat;
import com.example.bladewound.DodgeMessage;
import com.example.bladewound.ThrowMessage;
import net.minecraft.entity.Pose;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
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

    private int dodgeWait;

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
            float cost = Combat.swingCost(player);
            if (ClientState.stamina < Math.floor(cost)) {
                player.displayClientMessage(new TranslationTextComponent("bladewound.tired"), true);
                return;
            }
            // Spent here at once so a second click cannot slip in before the server answers.
            ClientState.stamina -= Math.round(cost);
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
        if (using instanceof BwShieldItem) {
            while (minecraft.options.keyAttack.consumeClick()) {
                Network.sendToServer(new AttackMessage(-1, true));
            }
        } else if (using instanceof WeaponItem) {
            // A raised weapon cannot strike: clicks are thrown away.
            while (minecraft.options.keyAttack.consumeClick()) {
            }
        }
    }

    /** The wounded crawl; the server's pose alone would not move our own camera. */
    @SubscribeEvent
    public void onCrawl(TickEvent.PlayerTickEvent event) {
        if (event.side.isClient() && event.phase == TickEvent.Phase.START
                && event.player == Minecraft.getInstance().player) {
            if (ClientState.down > 0) {
                event.player.setForcedPose(Pose.SWIMMING);
            } else if (event.player.getForcedPose() == Pose.SWIMMING) {
                event.player.setForcedPose(null);
            }
        }
    }

    @SubscribeEvent
    public void onThrow(TickEvent.ClientTickEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (event.phase != TickEvent.Phase.START || player == null) {
            return;
        }
        while (ClientSetup.THROW.consumeClick()) {
            if (Combat.throwable(player.getMainHandItem()) && ClientState.stamina >= Combat.THROW_COST) {
                Network.sendToServer(new ThrowMessage());
                player.swing(Hand.MAIN_HAND);
            }
        }
    }

    @SubscribeEvent
    public void onDodge(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (event.phase != TickEvent.Phase.START || player == null) {
            return;
        }
        if (dodgeWait > 0) {
            dodgeWait--;
        }
        while (ClientSetup.DODGE.consumeClick()) {
            if (ClientState.down > 0 || ClientState.captive > 0) {
                continue;
            }
            boolean lame = (ClientState.flags & (1 << Body.LEFT_LEG | 1 << Body.RIGHT_LEG)) != 0;
            if (dodgeWait > 0 || lame || player.isUsingItem() || !player.isOnGround()
                    || ClientState.stamina < Combat.DODGE_COST) {
                continue;
            }
            dodgeWait = 20;
            float forward = player.input.forwardImpulse;
            float left = player.input.leftImpulse;
            if (forward == 0 && left == 0) {
                forward = -1;
            }
            double length = Math.sqrt(forward * forward + left * left);
            double sin = Math.sin(Math.toRadians(player.yRot));
            double cos = Math.cos(Math.toRadians(player.yRot));
            player.setDeltaMovement((left * cos - forward * sin) / length * 0.95D, 0.22D,
                    (forward * cos + left * sin) / length * 0.95D);
            Network.sendToServer(new DodgeMessage());
        }
    }

    /** Both arms guard with two weapons; vanilla would only raise the one in use. */
    @SubscribeEvent
    public void onRender(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.isUsingItem() && entity.getUseItem().getItem() instanceof WeaponItem && WeaponItem.paired(entity)
                && event.getRenderer().getModel() instanceof BipedModel) {
            BipedModel<?> model = (BipedModel<?>) event.getRenderer().getModel();
            model.leftArmPose = BipedModel.ArmPose.BLOCK;
            model.rightArmPose = BipedModel.ArmPose.BLOCK;
        }
    }

    /** The second weapon swings together with the first one in first person. */
    @SubscribeEvent
    public void onHand(RenderHandEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (event.getHand() != Hand.OFF_HAND || player == null || !WeaponItem.paired(player) || player.isUsingItem()
                || player.swingingArm != Hand.MAIN_HAND) {
            return;
        }
        float progress = player.getAttackAnim(event.getPartialTicks());
        float swing = (float) Math.sin(Math.sqrt(progress) * Math.PI);
        if (swing <= 0) {
            return;
        }
        MatrixStack matrix = event.getMatrixStack();
        // Turn around the hand, the mirror image of the right one. The off hand is drawn last.
        matrix.translate(-0.56D + 0.2D * swing, -0.52D + 0.05D * swing, -0.72D - 0.2D * swing);
        matrix.mulPose(Vector3f.ZP.rotationDegrees(-25 * swing));
        matrix.mulPose(Vector3f.XP.rotationDegrees(-70 * swing));
        matrix.translate(0.56D, 0.52D, 0.72D);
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
                || player.isSpectator() || minecraft.options.hideGui) {
            return;
        }
        MatrixStack matrix = event.getMatrixStack();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        Hud.doll(minecraft, matrix, height);
        Hud.bars(minecraft, matrix, width, height);
        Hud.war(minecraft, matrix, width, height);
    }
}
