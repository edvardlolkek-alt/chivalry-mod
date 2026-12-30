package com.example.bladewound;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

/** What everybody sees of a fight: the path of a blade, sparks and blood. */
final class Fx {
    private static final IParticleData TRAIL = new RedstoneParticleData(0.92F, 0.95F, 1.0F, 0.55F);
    private static final IParticleData BLOOD = new RedstoneParticleData(0.6F, 0.0F, 0.0F, 1.1F);

    private Fx() {
    }

    private static void spawn(LivingEntity at, IParticleData type, Vector3d point, int count, double spread,
                              double speed) {
        if (at.level instanceof ServerWorld) {
            ((ServerWorld) at.level).sendParticles(type, point.x, point.y, point.z, count, spread, spread, spread,
                    speed);
        }
    }

    /** An arc in front of the attacker, shaped like the swing: down for axes, a line for spears. */
    static void trail(PlayerEntity player, SwingStyle style, double reach) {
        Vector3d forward = player.getViewVector(1.0F);
        Vector3d right = forward.cross(new Vector3d(0, 1, 0)).normalize();
        Vector3d up = right.cross(forward);
        Vector3d eye = player.getEyePosition(1.0F).add(0, -0.25D, 0);
        double radius = Math.min(2.4D, reach * 0.65D);
        for (int i = 0; i <= 14; i++) {
            double t = i / 14.0D;
            double a = Math.toRadians(-55 + 110 * t);
            Vector3d side;
            if (style == SwingStyle.THRUST) {
                spawn(player, TRAIL, eye.add(forward.scale(0.9D + t * reach * 0.6D)).add(right.scale(0.15D)), 1, 0, 0);
                continue;
            } else if (style == SwingStyle.CHOP) {
                side = up.scale(-Math.sin(a));
            } else if (style == SwingStyle.SWEEP) {
                side = right.scale(-Math.sin(a));
            } else {
                side = right.scale(-Math.sin(a)).add(up.scale(-Math.sin(a) * 0.7D)).scale(0.82D);
            }
            spawn(player, TRAIL, eye.add(forward.scale(Math.cos(a) * radius)).add(side.scale(radius)), 1, 0, 0);
        }
    }

    /** Steel on steel, just in front of the defender. */
    static void sparks(PlayerEntity defender, boolean parry) {
        Vector3d point = defender.getEyePosition(1.0F).add(defender.getViewVector(1.0F).scale(0.8D)).add(0, -0.3D, 0);
        spawn(defender, ParticleTypes.CRIT, point, parry ? 30 : 14, 0.08D, parry ? 0.6D : 0.35D);
        spawn(defender, ParticleTypes.LAVA, point, parry ? 6 : 2, 0.05D, 0);
        if (parry) {
            spawn(defender, ParticleTypes.FIREWORK, point, 12, 0.05D, 0.15D);
        }
    }

    static void hit(LivingEntity target, Kind kind, int part) {
        double height = part == Body.HEAD ? 0.88D : part == Body.LEFT_LEG || part == Body.RIGHT_LEG ? 0.25D : 0.6D;
        Vector3d point = target.position().add(0, target.getBbHeight() * height, 0);
        if (kind == Kind.BLUNT) {
            spawn(target, ParticleTypes.CRIT, point, 12, 0.2D, 0.25D);
            spawn(target, ParticleTypes.POOF, point, 4, 0.15D, 0.03D);
            return;
        }
        boolean cut = kind == Kind.CUT;
        spawn(target, BLOOD, point, cut ? 14 : 10, 0.18D, 0);
        spawn(target, new BlockParticleData(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), point,
                cut ? 8 : 14, 0.12D, 0.08D);
    }

    /** Camera shake and, for a stopped blade, recoil. */
    static void impact(LivingEntity entity, int type, float strength) {
        if (entity instanceof ServerPlayerEntity) {
            Network.sendTo((ServerPlayerEntity) entity, new ImpactMessage(type, strength));
        }
    }
}
