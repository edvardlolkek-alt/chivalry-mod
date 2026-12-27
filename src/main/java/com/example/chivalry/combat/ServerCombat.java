package com.example.chivalry.combat;

import com.example.chivalry.network.AttackStartedMessage;
import com.example.chivalry.network.CombatNetwork;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The server owns every attack. Hit detection here is temporary (nearest target in a cone);
 * blade trajectories replace it in stage 9.
 */
public final class ServerCombat {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<UUID, Attack> ATTACKS = new HashMap<>();

    private static final class Attack {
        private final ServerPlayerEntity player;
        private final AttackDirection direction;
        private final AttackTimings timings;
        private final Item weapon;
        private int elapsed;
        private boolean hit;

        private Attack(ServerPlayerEntity player, AttackDirection direction, Item weapon) {
            this.player = player;
            this.direction = direction;
            this.timings = SwordProfile.timings(direction);
            this.weapon = weapon;
        }
    }

    public static void requestAttack(ServerPlayerEntity player, AttackDirection direction) {
        Item weapon = player.getMainHandItem().getItem();
        // One attack at a time: spam and duplicated packets are ignored.
        if (!player.isAlive() || player.isSpectator() || !(weapon instanceof SwordItem)
                || ATTACKS.containsKey(player.getUUID())) {
            return;
        }
        Attack attack = new Attack(player, direction, weapon);
        ATTACKS.put(player.getUUID(), attack);
        CombatNetwork.sendTo(player, new AttackStartedMessage(direction, attack.timings));
        LOGGER.info("{} attacks {} at tick {}", player.getGameProfile().getName(), direction,
                player.level.getGameTime());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Iterator<Attack> iterator = ATTACKS.values().iterator();
        while (iterator.hasNext()) {
            Attack attack = iterator.next();
            ServerPlayerEntity player = attack.player;
            if (!player.isAlive() || player.getMainHandItem().getItem() != attack.weapon) {
                iterator.remove();
                CombatNetwork.sendTo(player, AttackStartedMessage.cancelled());
                continue;
            }
            AttackPhase phase = attack.timings.phaseAt(attack.elapsed);
            if (phase == AttackPhase.RELEASE) {
                if (attack.elapsed == attack.timings.windup) {
                    player.swing(Hand.MAIN_HAND, true);
                    player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
                if (!attack.hit) {
                    tryHit(attack);
                }
            }
            attack.elapsed++;
            if (phase == AttackPhase.DONE) {
                iterator.remove();
            }
        }
    }

    private static void tryHit(Attack attack) {
        ServerPlayerEntity player = attack.player;
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getViewVector(1.0F);
        double reach = SwordProfile.REACH;
        double minCos = SwordProfile.minAimCos(attack.direction);

        List<LivingEntity> candidates = player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(reach + 1.0D),
                entity -> entity != player && entity.isAlive());

        LivingEntity best = null;
        double bestDistance = reach * reach;
        for (LivingEntity target : candidates) {
            AxisAlignedBB box = target.getBoundingBox();
            // Point of the target's box closest to the eyes, at the height the player looks at.
            Vector3d closest = new Vector3d(
                    MathHelper.clamp(eye.x, box.minX, box.maxX),
                    MathHelper.clamp(eye.y, box.minY, box.maxY),
                    MathHelper.clamp(eye.z, box.minZ, box.maxZ));
            double distance = eye.distanceToSqr(closest);
            Vector3d toCenter = box.getCenter().subtract(eye).normalize();
            boolean aimed = toCenter.dot(look) >= minCos
                    || box.clip(eye, eye.add(look.scale(reach))).isPresent();
            if (aimed && distance <= bestDistance && player.canSee(target)) {
                best = target;
                bestDistance = distance;
            }
        }

        if (best != null) {
            attack.hit = true;
            float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE)
                    * SwordProfile.damageMultiplier(attack.direction);
            best.hurt(DamageSource.playerAttack(player), damage);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ATTACKS.remove(event.getPlayer().getUUID());
    }

    @SubscribeEvent
    public void onServerStopped(FMLServerStoppedEvent event) {
        ATTACKS.clear();
    }
}
