package com.example.chivalry.combat;

/**
 * State of one fighter. Pure Java, decided only on the server.
 * Every change sets {@code dirty} so the owner can be told.
 */
public final class CombatMachine {
    public enum Defense { HIT, PARRY, BLOCK, GUARD_BREAK, COUNTER }

    private final CombatRules rules;
    private WeaponProfile weapon = WeaponProfile.DEFAULT;
    private CombatState state = CombatState.IDLE;
    private AttackDirection direction = AttackDirection.SLASH_RIGHT;
    private AttackDirection queued;
    private int elapsed;
    private int duration;
    private int releaseTicks;
    private int recoveryTicks;
    private int riposte;
    private int blockLock;
    private int regenWait;
    private int chain;
    private boolean morphed;
    private boolean landed;
    private float stamina;
    private int revision;
    public boolean dirty = true;
    private int parryGrace;

    /** Extra parry ticks for a player with a high ping. */
    public void setParryGrace(int ticks) {
        parryGrace = ticks;
    }

    public CombatMachine(CombatRules rules) {
        this.rules = rules;
        this.stamina = rules.maxStamina;
    }

    /** Changing weapons stops whatever the old one was doing. */
    public void setWeapon(WeaponProfile next) {
        if (next != weapon) {
            cancel();
            weapon = next;
        }
    }

    /** A blunt swing stops in its target and recovers in half the time. */
    public void hitStop() {
        if (state == CombatState.RELEASE) {
            if (queued != null) {
                startCombo();
            } else {
                recoveryTicks = Math.max(4, recoveryTicks / 2);
                enter(CombatState.RECOVERY, recoveryTicks);
            }
        }
    }

    public WeaponProfile getWeapon() { return weapon; }
    public CombatState getState() { return state; }
    public AttackDirection getDirection() { return direction; }
    public int getElapsed() { return elapsed; }
    public int getDuration() { return duration; }
    public float getStamina() { return stamina; }
    /** Grows with every state change. */
    public int getRevision() { return revision; }
    public boolean hasRiposte() { return riposte > 0; }
    public boolean hasLanded() { return landed; }
    public void markLanded() { landed = true; }

    public void attack(AttackDirection wanted) {
        if (weapon.has(Trait.STAB_ONLY)) {
            wanted = AttackDirection.STAB;
        }
        if (state == CombatState.IDLE) {
            chain = 0;
            startWindup(wanted, riposte > 0 ? 4 : 0);
        } else if (state == CombatState.WINDUP) {
            // Morph: change the attack type once, before the point of no return.
            if (wanted != direction && !morphed && elapsed < duration - rules.pointOfNoReturn
                    && stamina >= rules.morphCost) {
                spend(rules.morphCost);
                AttackTimings timings = weapon.timings(wanted, rules.windupScale);
                direction = wanted;
                enter(CombatState.WINDUP, Math.max(4, timings.windup - 3));
                releaseTicks = timings.release;
                recoveryTicks = timings.recovery;
                morphed = true;
            }
        } else if (state == CombatState.RELEASE
                || state == CombatState.RECOVERY && elapsed < rules.comboInput && duration == recoveryTicks) {
            if (chain + 1 < rules.maxChain) {
                queued = wanted;
                if (state == CombatState.RECOVERY) {
                    startCombo();
                }
            }
        }
    }

    /** Block button pressed. During a windup it feints instead. */
    public void blockPress() {
        if (state == CombatState.WINDUP) {
            if (elapsed < duration - rules.pointOfNoReturn && stamina >= rules.feintCost) {
                spend(rules.feintCost);
                enter(CombatState.IDLE, 0);
            }
        } else if ((state == CombatState.IDLE || state == CombatState.RECOVERY && duration == recoveryTicks)
                && blockLock == 0) {
            queued = null;
            riposte = 0;
            enter(CombatState.BLOCK, rules.maxBlock);
        }
    }

    public void blockRelease() {
        if (state == CombatState.BLOCK) {
            blockLock = rules.blockCooldown;
            enter(CombatState.IDLE, 0);
        }
    }

    public void tick() {
        if (riposte > 0 && --riposte == 0) {
            dirty = true;
        }
        if (blockLock > 0) {
            blockLock--;
        }
        if (state == CombatState.BLOCK) {
            regenWait = rules.regenDelay;
        } else if (regenWait > 0) {
            regenWait--;
        } else if (stamina < rules.maxStamina) {
            stamina = Math.min(rules.maxStamina, stamina + rules.regenPerTick);
            dirty = true;
        }
        if (state == CombatState.IDLE || ++elapsed < duration) {
            return;
        }
        switch (state) {
            case WINDUP:
                enter(CombatState.RELEASE, releaseTicks);
                landed = false;
                break;
            case RELEASE:
                if (!landed) {
                    spend(rules.missCost);
                }
                if (queued != null) {
                    startCombo();
                } else {
                    enter(CombatState.RECOVERY, recoveryTicks);
                }
                break;
            case BLOCK:
                blockLock = rules.blockCooldown;
                enter(CombatState.IDLE, 0);
                break;
            default:
                enter(CombatState.IDLE, 0);
        }
    }

    /**
     * An attack is about to land on this fighter.
     *
     * @param incoming direction of the attack, or null for an ordinary mob hit
     * @param facing   whether this fighter looks towards the attacker
     */
    public Defense defend(AttackDirection incoming, boolean facing) {
        return defend(incoming, facing, 1.0F);
    }

    /** @param drain how much harder than usual the attacking weapon is to block */
    public Defense defend(AttackDirection incoming, boolean facing, float drain) {
        if (facing && state == CombatState.BLOCK) {
            if (elapsed < rules.parryWindow + parryGrace) {
                spend(rules.parryCost);
                enter(CombatState.IDLE, 0);
                riposte = rules.riposteWindow;
                return Defense.PARRY;
            }
            if (stamina > rules.blockCost * drain) {
                spend(rules.blockCost * drain);
                return Defense.BLOCK;
            }
            spend(stamina);
            stagger(rules.guardBreakStagger);
            return Defense.GUARD_BREAK;
        }
        if (facing && incoming != null && state == CombatState.WINDUP && elapsed < rules.counterWindow
                && direction == counterFor(incoming)) {
            spend(rules.parryCost);
            return Defense.COUNTER;
        }
        stagger(rules.hitStagger);
        return Defense.HIT;
    }

    /** This fighter's attack was parried or countered. */
    public void parried() {
        queued = null;
        enter(CombatState.RECOVERY, rules.parriedRecovery);
    }

    /** Stops an attack or block, for example when the weapon is put away. */
    public void cancel() {
        if (state != CombatState.IDLE && state != CombatState.STAGGER) {
            queued = null;
            enter(CombatState.IDLE, 0);
        }
    }

    private AttackDirection counterFor(AttackDirection incoming) {
        if (rules.mirrorSlashCounter && incoming == AttackDirection.SLASH_LEFT) {
            return AttackDirection.SLASH_RIGHT;
        }
        if (rules.mirrorSlashCounter && incoming == AttackDirection.SLASH_RIGHT) {
            return AttackDirection.SLASH_LEFT;
        }
        return incoming;
    }

    private void startCombo() {
        int next = chain + 1;
        AttackDirection wanted = queued;
        startWindup(wanted, 3);
        chain = next;
    }

    private void startWindup(AttackDirection wanted, int faster) {
        AttackTimings timings = weapon.timings(wanted, rules.windupScale);
        // An exhausted fighter still attacks, only slower.
        int slower = stamina < rules.attackCost ? 4 : 0;
        spend(rules.attackCost);
        direction = wanted;
        queued = null;
        riposte = 0;
        morphed = false;
        releaseTicks = timings.release;
        recoveryTicks = timings.recovery;
        enter(CombatState.WINDUP, Math.max(4, timings.windup - faster + slower));
    }

    private void stagger(int ticks) {
        queued = null;
        riposte = 0;
        enter(CombatState.STAGGER, ticks);
    }

    private void spend(float amount) {
        stamina = Math.max(0, stamina - amount);
        regenWait = rules.regenDelay;
        dirty = true;
    }

    private void enter(CombatState next, int ticks) {
        state = next;
        elapsed = 0;
        duration = ticks;
        revision++;
        dirty = true;
    }
}
