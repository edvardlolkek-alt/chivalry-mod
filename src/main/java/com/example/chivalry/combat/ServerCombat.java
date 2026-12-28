package com.example.chivalry.combat;

import com.example.chivalry.config.CommonConfig;
import com.example.chivalry.network.ActionMessage;
import com.example.chivalry.network.AnimationMessage;
import com.example.chivalry.network.CombatNetwork;
import com.example.chivalry.network.StateMessage;
import com.example.chivalry.weapon.WeaponItem;
import com.example.chivalry.weapon.Weapons;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The server owns every fighter's state and every result. */
public final class ServerCombat {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<UUID, Fighter> FIGHTERS = new HashMap<>();
    private static final int MAX_ACTIONS_PER_SECOND = 20;
    /** True while this mod itself deals damage, so it is not treated as a mob hit. */
    private static boolean dealingDamage;
    private static final Map<UUID, PositionHistory> HISTORY = new HashMap<>();
    private static final double[] OFFSET = new double[3];
    private static final UUID PIERCE_ID = UUID.fromString("6c1d3c5e-8a0f-4c1e-9d43-0b8f4b7a1a01");
    private static final UUID WEIGHT_ID = UUID.fromString("6c1d3c5e-8a0f-4c1e-9d43-0b8f4b7a1a02");

    private static final class Fighter {
        private ServerPlayerEntity player;
        private final CombatMachine machine = new CombatMachine(CommonConfig.rules());
        private final Set<Integer> struck = new HashSet<>();
        private float lastYaw;
        private float lastPitch;
        private int actions;
        private int sentRevision;
        private int stateRevision = -1;
    }

    private static Fighter fighter(ServerPlayerEntity player) {
        Fighter fighter = FIGHTERS.computeIfAbsent(player.getUUID(), id -> new Fighter());
        fighter.player = player;
        return fighter;
    }

    private static boolean armed(ServerPlayerEntity player) {
        return Weapons.isWeapon(player.getMainHandItem().getItem());
    }

    public static void onAction(ServerPlayerEntity player, ActionMessage.Type type, AttackDirection direction) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        Fighter fighter = fighter(player);
        WeaponProfile held = Weapons.profile(player.getMainHandItem().getItem());
        if (held != null) {
            fighter.machine.setWeapon(held);
        }
        if (type == ActionMessage.Type.BLOCK_RELEASE) {
            fighter.machine.blockRelease();
        } else if (armed(player) && ++fighter.actions <= MAX_ACTIONS_PER_SECOND) {
            if (type == ActionMessage.Type.ATTACK) {
                fighter.machine.attack(direction);
            } else {
                fighter.machine.blockPress();
            }
            if (CommonConfig.DEBUG_LOG.get()) {
                LOGGER.info("{} {} {} -> {}", player.getGameProfile().getName(), type, direction,
                        fighter.machine.getState());
            }
        }
        sync(fighter);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        // Copy: a hit can create a new fighter while we iterate.
        List<Fighter> fighters = new ArrayList<>(FIGHTERS.values());
        for (Fighter fighter : fighters) {
            ServerPlayerEntity player = fighter.player;
            if (!player.isAlive()) {
                FIGHTERS.remove(player.getUUID());
                continue;
            }
            if (player.tickCount % 20 == 0) {
                fighter.actions = 0;
            }
            CombatMachine machine = fighter.machine;
            WeaponProfile held = Weapons.profile(player.getMainHandItem().getItem());
            if (held == null) {
                machine.cancel();
            } else {
                machine.setWeapon(held);
            }
            CombatState before = machine.getState();
            if (before == CombatState.RELEASE) {
                if (machine.getElapsed() == 0) {
                    fighter.struck.clear();
                    sound(player, SoundEvents.PLAYER_ATTACK_SWEEP);
                }
                sweep(fighter);
            }
            // A parry during the sweep changes the state; do not advance the new one in the same tick.
            if (machine.getState() == before) {
                machine.tick();
            }
            fighter.lastYaw = player.yRot;
            fighter.lastPitch = player.xRot;
            sync(fighter);
        }
    }

    private static int lagTicks(ServerPlayerEntity player) {
        return Math.min(player.latency, CommonConfig.MAX_COMPENSATION_MS.get()) / 50;
    }

    private static boolean isFriend(ServerPlayerEntity player, LivingEntity target) {
        if (target instanceof TameableEntity && ((TameableEntity) target).isOwnedBy(player)) {
            return true;
        }
        return player.getTeam() != null && player.isAlliedTo(target) && !player.getTeam().isAllowFriendlyFire();
    }

    private static void sweep(Fighter fighter) {
        ServerPlayerEntity player = fighter.player;
        CombatMachine machine = fighter.machine;
        Vector3d eye = player.getEyePosition(1.0F);
        WeaponProfile weapon = machine.getWeapon();
        double reach = weapon.reach;
        int maxTargets = machine.getDirection() == AttackDirection.STAB ? 1 : weapon.maxTargets;
        List<LivingEntity> targets = player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(reach + 1.5D),
                entity -> entity != player && entity.isAlive());

        for (LivingEntity target : targets) {
            if (machine.getState() != CombatState.RELEASE || fighter.struck.size() >= maxTargets) {
                return;
            }
            AxisAlignedBB box = target.getBoundingBox();
            if (target instanceof ServerPlayerEntity) {
                PositionHistory history = HISTORY.get(target.getUUID());
                if (history != null) {
                    history.offset(lagTicks(player), OFFSET);
                    box = box.move(OFFSET[0], OFFSET[1], OFFSET[2]);
                }
            }
            Vector3d center = box.getCenter();
            // Allies and own pets neither take damage nor stop the swing.
            if (isFriend(player, target) || fighter.struck.contains(target.getId()) || !player.canSee(target)
                    || !BladeSweep.hits(machine.getDirection(), machine.getElapsed(), machine.getDuration(),
                    fighter.lastYaw, player.yRot, fighter.lastPitch, player.xRot,
                    center.x - eye.x, box.minY - eye.y, box.maxY - eye.y, center.z - eye.z,
                    box.getXsize() / 2, reach)) {
                continue;
            }
            fighter.struck.add(target.getId());
            machine.markLanded();
            resolve(fighter, target);
        }
    }

    private static void resolve(Fighter attacker, LivingEntity target) {
        ServerPlayerEntity player = attacker.player;
        AttackDirection direction = attacker.machine.getDirection();
        WeaponProfile weapon = attacker.machine.getWeapon();
        if (target instanceof ServerPlayerEntity) {
            if (!player.canHarmPlayer((ServerPlayerEntity) target)) {
                return;
            }
            Fighter defender = fighter((ServerPlayerEntity) target);
            defender.machine.setParryGrace(Math.min(3, lagTicks(defender.player) / 2));
            CombatMachine.Defense defense =
                    defender.machine.defend(direction, facing(defender.player, player), weapon.type.blockDrain * (weapon.has(Trait.CRUSH_BLOCK) ? 1.5F : 1.0F));
            announce(defender.player, defense);
            if (defense != CombatMachine.Defense.HIT) {
                player.displayClientMessage(new TranslationTextComponent(
                        "chivalry.attacker." + defense.name().toLowerCase(java.util.Locale.ROOT)), true);
            }
            sync(defender);
            if (defense == CombatMachine.Defense.PARRY || defense == CombatMachine.Defense.COUNTER) {
                attacker.machine.parried();
                return;
            }
            if (defense == CombatMachine.Defense.BLOCK && !weapon.has(Trait.THROUGH_BLOCK)) {
                attacker.machine.parried();
                return;
            }
        }
        damage(player, target, weapon, direction);
        if (weapon.type == DamageType.BLUNT && direction != AttackDirection.STAB) {
            attacker.machine.hitStop();
        }
    }

    private static void damage(ServerPlayerEntity player, LivingEntity target, WeaponProfile weapon,
                               AttackDirection direction) {
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (player.getMainHandItem().getItem() instanceof WeaponItem) {
            // The item attribute is a whole number; restore the half points of the table.
            damage += weapon.damage - Math.round(weapon.damage);
        }
        damage *= weapon.damageMultiplier(direction);
        if (weapon.has(Trait.MOUNTED) && player.getVehicle() instanceof AbstractHorseEntity) {
            damage += 4;
        }
        if (weapon.has(Trait.BACKSTAB) && behind(player, target)) {
            damage *= 2;
        }

        float pierce = weapon.has(Trait.PIERCE_ON_STAB) && direction != AttackDirection.STAB
                ? 0 : weapon.armorPierce;
        // Armour is lowered only for the duration of this one hit.
        ModifiableAttributeInstance armor = target.getAttribute(Attributes.ARMOR);
        ModifiableAttributeInstance toughness = target.getAttribute(Attributes.ARMOR_TOUGHNESS);
        AttributeModifier lower = new AttributeModifier(PIERCE_ID, "chivalry armor pierce", -pierce,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        boolean hurt;
        if (pierce > 0 && armor != null) {
            armor.addTransientModifier(lower);
        }
        if (pierce > 0 && toughness != null) {
            toughness.addTransientModifier(lower);
        }
        if (weapon.type == DamageType.CHOP && target instanceof PlayerEntity && target.isBlocking()) {
            ((PlayerEntity) target).disableShield(true);
        }
        dealingDamage = true;
        try {
            hurt = target.hurt(DamageSource.playerAttack(player), damage);
        } finally {
            dealingDamage = false;
            if (armor != null) {
                armor.removeModifier(lower);
            }
            if (toughness != null) {
                toughness.removeModifier(lower);
            }
        }
        if (!hurt) {
            return;
        }
        if (weapon.knockback > 0) {
            target.knockback(weapon.knockback, player.getX() - target.getX(), player.getZ() - target.getZ());
            target.hurtMarked = true;
        }
        if (weapon.has(Trait.STUN)) {
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2));
        }
    }

    private static boolean behind(ServerPlayerEntity attacker, LivingEntity target) {
        Vector3d look = target.getViewVector(1.0F);
        Vector3d to = attacker.position().subtract(target.position());
        return new Vector3d(look.x, 0, look.z).normalize().dot(new Vector3d(to.x, 0, to.z).normalize()) < -0.5D;
    }

    /** Heavy blades slow whoever holds them. */
    private static void updateWeight(ServerPlayerEntity player, WeaponProfile held) {
        ModifiableAttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean heavy = held != null && held.has(Trait.SLOW_HOLDER);
        AttributeModifier current = speed.getModifier(WEIGHT_ID);
        if (heavy && current == null) {
            speed.addTransientModifier(new AttributeModifier(WEIGHT_ID, "chivalry weight", -0.15D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!heavy && current != null) {
            speed.removeModifier(current);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayerEntity) {
            HISTORY.computeIfAbsent(event.player.getUUID(), id -> new PositionHistory())
                    .add(event.player.getX(), event.player.getY(), event.player.getZ());
            updateWeight((ServerPlayerEntity) event.player,
                    Weapons.profile(event.player.getMainHandItem().getItem()));
        }
    }

    /** Lets a player block and parry ordinary mob hits, so defence can be practised alone. */
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (dealingDamage || !(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        DamageSource source = event.getSource();
        Fighter fighter = FIGHTERS.get(player.getUUID());
        if (fighter == null || player.isCreative() || source.isProjectile()
                || !(source.getEntity() instanceof LivingEntity) || source.getDirectEntity() != source.getEntity()
                || fighter.machine.getState() != CombatState.BLOCK
                || !facing(player, (LivingEntity) source.getEntity())) {
            return;
        }
        event.setCanceled(true);
        // The same mob can touch every tick; charge the block only once per hit.
        if (player.invulnerableTime <= 10) {
            player.invulnerableTime = 20;
            announce(player, fighter.machine.defend(null, true));
            sync(fighter);
        }
    }

    private static boolean facing(ServerPlayerEntity defender, LivingEntity attacker) {
        Vector3d look = defender.getViewVector(1.0F);
        Vector3d to = attacker.position().subtract(defender.position());
        Vector3d flatLook = new Vector3d(look.x, 0, look.z).normalize();
        Vector3d flatTo = new Vector3d(to.x, 0, to.z).normalize();
        return flatLook.dot(flatTo) > 0.4D;
    }

    private static void announce(ServerPlayerEntity player, CombatMachine.Defense defense) {
        if (defense == CombatMachine.Defense.HIT) {
            return;
        }
        player.displayClientMessage(new TranslationTextComponent(
                "chivalry.defense." + defense.name().toLowerCase(java.util.Locale.ROOT)), true);
        Vector3d front = player.getEyePosition(1.0F).add(player.getViewVector(1.0F).scale(0.8D));
        ((ServerWorld) player.level).sendParticles(ParticleTypes.CRIT, front.x, front.y - 0.2D, front.z,
                12, 0.1D, 0.1D, 0.1D, 0.35D);
        sound(player, defense == CombatMachine.Defense.GUARD_BREAK
                ? SoundEvents.SHIELD_BREAK : SoundEvents.SHIELD_BLOCK);
    }

    private static void sound(ServerPlayerEntity player, SoundEvent sound) {
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static void sync(Fighter fighter) {
        CombatMachine machine = fighter.machine;
        if (machine.getRevision() != fighter.sentRevision) {
            fighter.sentRevision = machine.getRevision();
            CombatNetwork.sendToWatchers(fighter.player, new AnimationMessage(fighter.player.getId(), machine));
        }
        // Stamina regeneration alone is sent less often, which matters with many players.
        if (machine.dirty && (fighter.player.tickCount % 4 == 0 || machine.getRevision() != fighter.stateRevision)) {
            fighter.stateRevision = machine.getRevision();
            machine.dirty = false;
            CombatNetwork.sendTo(fighter.player, new StateMessage(machine));
        }
    }

    /** Someone came into view of a fighter who is already in the middle of an action. */
    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayerEntity) {
            Fighter fighter = FIGHTERS.get(event.getTarget().getUUID());
            if (fighter != null) {
                CombatNetwork.sendTo((ServerPlayerEntity) event.getPlayer(),
                        new AnimationMessage(event.getTarget().getId(), fighter.machine));
            }
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        FIGHTERS.remove(event.getPlayer().getUUID());
        HISTORY.remove(event.getPlayer().getUUID());
    }

    @SubscribeEvent
    public void onServerStopped(FMLServerStoppedEvent event) {
        FIGHTERS.clear();
        HISTORY.clear();
    }
}
