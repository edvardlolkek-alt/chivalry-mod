package com.example.bladewound;

import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BannerItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Battles between factions: being struck down, rescue, captivity and banners. Factions are vanilla teams. */
public final class War {
    static final ForgeConfigSpec CONFIG;
    private static final ForgeConfigSpec.BooleanValue KNOCKDOWN;
    private static final ForgeConfigSpec.IntValue DOWN_SECONDS;
    private static final ForgeConfigSpec.BooleanValue CAPTURE;
    private static final ForgeConfigSpec.IntValue CAPTIVE_MINUTES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        KNOCKDOWN = builder.comment("Players fall wounded instead of dying at once").define("knockdown", true);
        DOWN_SECONDS = builder.comment("Seconds a wounded player lasts without help")
                .defineInRange("knockdownSeconds", 40, 5, 600);
        CAPTURE = builder.comment("Wounded enemies can be taken prisoner with a rope").define("capture", true);
        CAPTIVE_MINUTES = builder.comment("Minutes until a prisoner gets free on their own")
                .defineInRange("captivityMinutes", 10, 1, 180);
        CONFIG = builder.build();
    }

    private static final int REVIVE_TICKS = 80;
    private static final int SURRENDER_TICKS = 60;

    private static final class BledOut extends DamageSource {
        private BledOut() {
            super("bladewound.bledout");
            bypassArmor();
            bypassInvul();
        }
    }

    private static final DamageSource BLED_OUT = new BledOut();

    /** Same team, or neither has one. */
    static boolean friends(PlayerEntity a, PlayerEntity b) {
        return a.getTeam() == null ? b.getTeam() == null : a.isAlliedTo(b);
    }

    /** Wounded or tied up: cannot fight, use things or break blocks. */
    static boolean helpless(PlayerEntity player) {
        if (player.level.isClientSide) {
            return false;
        }
        Body body = Body.of(player);
        return body.get("down") > 0 || body.get("captive") > 0;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity) || !KNOCKDOWN.get()) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        DamageSource source = event.getSource();
        Body body = Body.of(player);
        // Only wounds of battle: falls, lava and /kill still kill outright.
        if (body.get("down") > 0 || source.isBypassInvul()
                || source.getEntity() == null && !"bladewound.bleed".equals(source.getMsgId())) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(6.0F);
        player.stopUsingItem();
        player.removeEffect(Wounds.BLEEDING.get());
        body.set("down", DOWN_SECONDS.get() * 20);
        body.set("revive", 0);
        body.set("surrender", 0);
        body.set("iframes", 30);
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_HURT,
                SoundCategory.PLAYERS, 1.5F, 0.6F);
    }

    @SubscribeEvent
    public void onTick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity) || !event.getEntityLiving().isAlive()) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        Body body = Body.of(player);
        if (body.get("down") > 0) {
            downed(player, body);
        } else if (player.getForcedPose() == Pose.SWIMMING) {
            player.setForcedPose(null);
        }
        if (body.get("captive") > 0) {
            captive(player, body);
        }
        if (player.tickCount % 20 == 0 && !helpless(player)
                && (player.getMainHandItem().getItem() instanceof BannerItem
                || player.getOffhandItem().getItem() instanceof BannerItem)) {
            inspire(player, 10.0D, 60);
        }
    }

    static void inspire(ServerPlayerEntity leader, double radius, int ticks) {
        for (PlayerEntity other : leader.level.getEntitiesOfClass(PlayerEntity.class,
                leader.getBoundingBox().inflate(radius), other -> other == leader || friends(leader, other))) {
            other.addEffect(new EffectInstance(Wounds.INSPIRED.get(), ticks, 0, true, false, true));
        }
    }

    private void downed(ServerPlayerEntity player, Body body) {
        player.setForcedPose(Pose.SWIMMING);
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 10, 1, false, false, false));
        // A jump level this high means no jumping at all.
        player.addEffect(new EffectInstance(Effects.JUMP, 10, 128, false, false, false));
        PlayerEntity helper = null;
        for (PlayerEntity other : player.level.getEntitiesOfClass(PlayerEntity.class,
                player.getBoundingBox().inflate(1.5D), other -> other != player && other.isAlive())) {
            if (other.isShiftKeyDown() && !other.isSpectator() && !helpless(other) && friends(other, player)) {
                helper = other;
                break;
            }
        }
        if (helper != null) {
            body.set("revive", body.get("revive") + 1);
            if (player.tickCount % 5 == 0) {
                helper.displayClientMessage(new TranslationTextComponent("bladewound.war.reviving",
                        String.valueOf(body.get("revive") * 100 / REVIVE_TICKS)), true);
            }
            if (body.get("revive") >= REVIVE_TICKS) {
                stand(player, body);
                return;
            }
        } else {
            body.set("revive", Math.max(0, body.get("revive") - 2));
        }
        body.set("surrender", player.isShiftKeyDown() && helper == null ? body.get("surrender") + 1 : 0);
        // A helper stops the clock.
        if (helper == null) {
            body.countDown("down");
        }
        if (body.get("down") <= 0 || body.get("surrender") >= SURRENDER_TICKS) {
            body.set("down", 0);
            player.setForcedPose(null);
            player.hurt(BLED_OUT, Float.MAX_VALUE);
        }
    }

    private static void stand(ServerPlayerEntity player, Body body) {
        body.set("down", 0);
        body.set("revive", 0);
        player.setForcedPose(null);
        player.removeEffect(Effects.JUMP);
        player.setHealth(Math.max(player.getHealth(), 8.0F));
    }

    private void captive(ServerPlayerEntity player, Body body) {
        body.countDown("captive");
        PlayerEntity captor = body.captor() == null ? null
                : player.server.getPlayerList().getPlayer(body.captor());
        if (body.get("captive") == 0 || captor != null && (!captor.isAlive() || Body.of(captor).get("down") > 0)) {
            free(player, body);
            return;
        }
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 10, 0, false, false, false));
        if (captor != null && captor.level == player.level) {
            double distance = captor.distanceTo(player);
            if (distance > 32.0D) {
                player.teleportTo(captor.getX(), captor.getY(), captor.getZ());
            } else if (distance > 4.0D) {
                Vector3d pull = captor.position().subtract(player.position()).normalize().scale(0.25D);
                double lift = player.horizontalCollision ? 0.3D : player.getDeltaMovement().y;
                player.setDeltaMovement(pull.x, lift, pull.z);
                player.hurtMarked = true;
            }
        }
    }

    private static void free(PlayerEntity player, Body body) {
        body.set("captive", 0);
        body.setCaptor(null);
        player.displayClientMessage(new TranslationTextComponent("bladewound.war.freed"), true);
    }

    /** Rope takes a wounded enemy prisoner; blades and shears cut a friend loose. */
    @SubscribeEvent
    public void onTouch(PlayerInteractEvent.EntityInteract event) {
        PlayerEntity player = event.getPlayer();
        if (player.level.isClientSide || event.getHand() != Hand.MAIN_HAND
                || !(event.getTarget() instanceof PlayerEntity) || helpless(player)) {
            return;
        }
        PlayerEntity other = (PlayerEntity) event.getTarget();
        Body body = Body.of(other);
        ItemStack held = player.getMainHandItem();
        if (held.getItem() == Weapons.ROPE.get() && body.get("down") > 0 && CAPTURE.get() && !friends(player, other)) {
            body.set("down", 0);
            other.setForcedPose(null);
            other.removeEffect(Effects.JUMP);
            other.setHealth(Math.max(other.getHealth(), 8.0F));
            body.set("captive", CAPTIVE_MINUTES.get() * 1200);
            body.setCaptor(player.getUUID());
            if (!player.isCreative()) {
                held.shrink(1);
            }
            other.displayClientMessage(new TranslationTextComponent("bladewound.war.captured",
                    player.getDisplayName()), false);
            player.displayClientMessage(new TranslationTextComponent("bladewound.war.took",
                    other.getDisplayName()), false);
            event.setCanceled(true);
        } else if (body.get("captive") > 0) {
            boolean cuts = held.getItem() == Items.SHEARS || held.getItem() instanceof WeaponItem
                    && ((WeaponItem) held.getItem()).stats.kind == Kind.CUT;
            boolean releases = player.getUUID().equals(body.captor()) && player.isShiftKeyDown();
            if (releases || cuts && friends(player, other)) {
                free(other, body);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onStrike(AttackEntityEvent event) {
        if (helpless(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAnyAttack(LivingAttackEvent event) {
        if (event.getSource().getDirectEntity() instanceof PlayerEntity
                && helpless((PlayerEntity) event.getSource().getDirectEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onUse(PlayerInteractEvent.RightClickItem event) {
        if (helpless(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        if (helpless(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (helpless(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onHeal(LivingHealEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity && !event.getEntityLiving().level.isClientSide
                && Body.of(event.getEntityLiving()).get("down") > 0) {
            event.setCanceled(true);
        }
    }
}
