package com.example.chivalry.client.anim;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatState;

import java.util.HashMap;
import java.util.Map;

/** Current animation of every visible fighter, keyed by entity id. */
public final class Animations {
    private static final float BLEND_TICKS = 2.5F;
    private static final Map<Integer, Actor> ACTORS = new HashMap<>();

    public static final class Actor {
        private CombatState state = CombatState.IDLE;
        private AttackDirection direction = AttackDirection.SLASH_RIGHT;
        private int elapsed;
        private int duration;
        private int age;
        private int stance;
        private final float[] from = new float[AnimationLibrary.SIZE];
        private final float[] pose = new float[AnimationLibrary.SIZE];

        private Actor() {
            AnimationLibrary.sample(CombatState.IDLE, direction, 0, from, stance);
            AnimationLibrary.sample(CombatState.IDLE, direction, 0, pose, stance);
        }

        public boolean isActive() {
            return state != CombatState.IDLE || age < BLEND_TICKS;
        }

        public CombatState getState() {
            return state;
        }

        public AttackDirection getDirection() {
            return direction;
        }

        public int getStance() {
            return stance;
        }

        /** Switching weapons eases into the new way of holding it. */
        public void setStance(int next) {
            if (next != stance) {
                System.arraycopy(pose(0), 0, from, 0, AnimationLibrary.SIZE);
                stance = next;
                age = 0;
            }
        }

        /** The returned array is reused; read it immediately. */
        public float[] pose(float partialTicks) {
            float progress = duration == 0 ? 0 : (elapsed + partialTicks) / duration;
            AnimationLibrary.sample(state, direction, progress, pose, stance);
            float blend = Math.min(1, (age + partialTicks) / BLEND_TICKS);
            AnimationLibrary.blend(from, pose, blend, pose);
            return pose;
        }
    }

    private Animations() {
    }

    public static Actor get(int entityId) {
        return ACTORS.computeIfAbsent(entityId, id -> new Actor());
    }

    public static void apply(int entityId, CombatState state, AttackDirection direction,
                             int elapsed, int duration) {
        Actor actor = get(entityId);
        // Start blending from whatever is on screen now, so feints and interrupts do not snap.
        System.arraycopy(actor.pose(0), 0, actor.from, 0, AnimationLibrary.SIZE);
        actor.state = state;
        actor.direction = direction;
        actor.elapsed = elapsed;
        actor.duration = duration;
        actor.age = 0;
    }

    public static void tick() {
        for (Actor actor : ACTORS.values()) {
            actor.age++;
            if (actor.elapsed < actor.duration) {
                actor.elapsed++;
            }
        }
    }

    public static void clear() {
        ACTORS.clear();
    }
}
