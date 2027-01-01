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
import net.minecraftforge.client.event.RenderLivingEvent;
import com.example.bladewound.Plans;
import com.example.bladewound.BwShieldItem;
import com.example.bladewound.AttackMessage;
import com.example.bladewound.BwBowItem;
import com.example.bladewound.BwCrossbowItem;
import com.example.bladewound.RangedMessage;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.FOVUpdateEvent;
import com.example.bladewound.ThrowingItem;
import com.example.bladewound.WeaponItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.item.ArmorItem;
import com.example.bladewound.BladeWound;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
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
    /** Ticks left in which an early click still turns into a swing. */
    private int queued;
    private static final int BUFFER = 8;
    /** What is under the crosshair now, for the hint; aimPart is -1 with nothing there. */
    private int aimPart = -1;
    private double aimDistance;
    private boolean aimNear;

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
        if (event.isAttack() && player != null && player.getMainHandItem().getItem() instanceof BwCrossbowItem
                && CrossbowItem.isCharged(player.getMainHandItem())) {
            event.setCanceled(true);
            event.setSwingHand(false);
            Network.sendToServer(new RangedMessage());
            return;
        }
        if (!event.isAttack() || player == null || !(player.getMainHandItem().getItem() instanceof WeaponItem)) {
            return;
        }
        Entity target = aimed(player, Plans.reach(player.getMainHandItem()));
        if (target == null && minecraft.hitResult != null
                && minecraft.hitResult.getType() == RayTraceResult.Type.BLOCK) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (ready(player)) {
            strike(player);
        } else {
            queued = BUFFER;
        }
    }

    private void strike(ClientPlayerEntity player) {
        queued = 0;
        float cost = Combat.swingCost(player);
        if (ClientState.stamina < Math.floor(cost)) {
            player.displayClientMessage(new TranslationTextComponent("bladewound.tired"), true);
            return;
        }
        // Spent here at once so a second click cannot slip in before the server answers.
        ClientState.stamina -= Math.round(cost);
        swing(player, aimed(player, Plans.reach(player.getMainHandItem())));
    }

    /** Delivers a buffered swing and looks at what is under the crosshair. */
    @SubscribeEvent
    public void onAim(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (event.phase != TickEvent.Phase.END || player == null) {
            return;
        }
        aimPart = -1;
        if (!(player.getMainHandItem().getItem() instanceof WeaponItem)) {
            queued = 0;
            return;
        }
        if (queued > 0) {
            queued--;
            if (minecraft.screen == null && !player.isUsingItem() && ClientState.down == 0 && ready(player)) {
                strike(player);
            }
        }
        double reach = Plans.reach(player.getMainHandItem());
        Entity target = aimed(player, reach + 2.5D);
        if (target instanceof LivingEntity) {
            Vector3d eye = player.getEyePosition(1.0F);
            AxisAlignedBB box = hitBox((LivingEntity) target);
            aimDistance = box.contains(eye) ? 0 : box.clip(eye, eye.add(player.getViewVector(1.0F).scale(reach + 3)))
                    .map(eye::distanceTo).orElse(reach + 2.5D);
            aimNear = aimDistance <= reach;
            aimPart = Combat.partAt((LivingEntity) target, eye, player.getViewVector(1.0F));
        }
    }

    /** A little wider than the body, so the arms of the model can be aimed at. */
    private static AxisAlignedBB hitBox(LivingEntity entity) {
        return entity.getBoundingBox().inflate(0.2D, 0.05D, 0.2D);
    }

    private static void swing(ClientPlayerEntity player, Entity target) {
        Network.sendToServer(new AttackMessage(target == null ? -1 : target.getId(), false,
                target instanceof LivingEntity
                        ? Combat.partAt((LivingEntity) target, player.getEyePosition(1.0F), player.getViewVector(1.0F))
                        : 0));
        SwingAnim.start((float) Plans.speed(player.getMainHandItem()));
        player.swing(Hand.MAIN_HAND);
        player.resetAttackStrengthTicker();
    }

    /** The nearest living thing on the crosshair within reach and not behind a block. */
    private static Entity aimed(ClientPlayerEntity player, double reach) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d end = eye.add(player.getViewVector(1.0F).scale(reach));
        // Only solid blocks stop a blade: grass and flowers must not eat the swing.
        RayTraceResult block = player.level.clip(new RayTraceContext(eye, end, RayTraceContext.BlockMode.COLLIDER,
                RayTraceContext.FluidMode.NONE, player));
        double best = block.getType() == RayTraceResult.Type.BLOCK
                ? block.getLocation().distanceToSqr(eye) : reach * reach;
        Entity found = null;
        for (LivingEntity entity : player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(reach + 1.0D),
                other -> other != player && other.isAlive() && other.isPickable() && !other.isSpectator())) {
            AxisAlignedBB box = hitBox(entity);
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
                Network.sendToServer(new AttackMessage(-1, true, 0));
            }
        } else if (Combat.drawn(player.getUseItem()) || using instanceof BwCrossbowItem) {
            while (minecraft.options.keyAttack.consumeClick()) {
                Network.sendToServer(new RangedMessage());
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
            if (player.getOffhandItem().getItem() instanceof ThrowingItem
                    || player.getMainHandItem().getItem() instanceof ThrowingItem) {
                // The server checks class, stamina and the pause.
                Network.sendToServer(new ThrowMessage());
                player.swing(player.getOffhandItem().getItem() instanceof ThrowingItem
                        ? Hand.OFF_HAND : Hand.MAIN_HAND);
            } else if (Combat.throwable(player.getMainHandItem()) && ClientState.stamina >= Combat.THROW_COST) {
                Network.sendToServer(new ThrowMessage());
                SwingAnim.start(1.6F);
                player.swing(Hand.MAIN_HAND);
            }
        }
    }

    /** Drawing a bow and aiming a crossbow look closer. */
    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        ItemStack using = event.getEntity().isUsingItem() ? event.getEntity().getUseItem() : ItemStack.EMPTY;
        if (using.getItem() instanceof BwBowItem) {
            float pull = Math.min(1.0F, event.getEntity().getTicksUsingItem() / (20.0F * ((BwBowItem) using.getItem()).draw));
            event.setNewfov(event.getNewfov() * (1.0F - pull * pull * 0.18F));
        } else if (using.getItem() instanceof BwCrossbowItem && CrossbowItem.isCharged(using)) {
            event.setNewfov(event.getNewfov() * 0.72F);
        }
    }

    /** An arm that holds a bow drawn for too long starts to shake. */
    @SubscribeEvent
    public void onSway(TickEvent.ClientTickEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (event.phase != TickEvent.Phase.END || player == null || !player.isUsingItem()
                || !(player.getUseItem().getItem() instanceof BwBowItem)) {
            return;
        }
        int held = player.getTicksUsingItem();
        if (held > 50) {
            float shake = Math.min(1.0F, (held - 50) / 60.0F);
            player.yRot += (float) Math.sin(held * 0.45D) * shake * 0.7F;
            player.xRot += (float) Math.cos(held * 0.31D) * shake * 0.5F;
        }
    }

    @SubscribeEvent
    public void onClassKey(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.START && minecraft.player != null) {
            while (ClientSetup.CLASSES.consumeClick()) {
                if (minecraft.screen == null) {
                    minecraft.setScreen(new ClassScreen());
                }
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


    /** Vanilla's "in main hand" block repeats our own stat lines, so it is removed. */
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        armourHint(event);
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

    private static void armourHint(ItemTooltipEvent event) {
        ResourceLocation id = event.getItemStack().getItem().getRegistryName();
        if (id == null || !id.getNamespace().equals(BladeWound.MOD_ID) || !(event.getItemStack().getItem() instanceof ArmorItem)) {
            return;
        }
        String set = id.getPath().substring(0, id.getPath().indexOf('_'));
        if (set.equals("plate") || set.equals("brigandine") || set.equals("gambeson")) {
            event.getToolTip().add(new TranslationTextComponent("bladewound.armor." + set).withStyle(TextFormatting.GOLD));
            event.getToolTip().add(new TranslationTextComponent("bladewound.armor.part").withStyle(TextFormatting.GRAY));
            if (!set.equals("brigandine")) {
                event.getToolTip().add(new TranslationTextComponent("bladewound.armor." + set + ".set")
                        .withStyle(TextFormatting.GRAY));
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
        if (aimPart >= 0 && player.getMainHandItem().getItem() instanceof WeaponItem) {
            Hud.aim(minecraft, matrix, width, height, aimPart, aimDistance, aimNear);
        }
        Hud.draw(minecraft, matrix, width, height);
        Hud.doll(minecraft, matrix, height);
        Hud.bars(minecraft, matrix, width, height);
        Hud.war(minecraft, matrix, width, height);
    }
}
