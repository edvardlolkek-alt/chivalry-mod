package com.example.chivalry.client.anim;

import com.example.chivalry.combat.WeaponProfile;

import java.util.Arrays;
import java.util.List;

/** Which way of holding belongs to which weapon. */
public final class Stances {
    private static final List<String> DAGGERS = Arrays.asList("dagger", "knife", "katar");
    private static final List<String> GREATSWORDS = Arrays.asList("longsword", "greatsword", "messer");
    private static final List<String> SHOULDERED = Arrays.asList("maul", "battle_axe", "war_axe",
            "two_handed_hammer", "sledgehammer", "heavy_mace", "war_club", "shovel", "highland_sword");

    private Stances() {
    }

    /** Where the second hand sits, in skin pixels along the weapon from the first one. */
    public static float offHand(int stance) {
        if (stance == AnimationLibrary.SPEAR) {
            return 9.0F;
        }
        return stance == AnimationLibrary.POLE ? 8.0F : -4.5F;
    }

    public static int of(WeaponProfile weapon) {
        if ("spear".equals(weapon.id)) {
            return AnimationLibrary.SPEAR;
        }
        if ("short_spear".equals(weapon.id)) {
            return AnimationLibrary.SHORT_SPEAR;
        }
        if (DAGGERS.contains(weapon.id)) {
            return AnimationLibrary.DAGGER;
        }
        if (GREATSWORDS.contains(weapon.id)) {
            return AnimationLibrary.GREATSWORD;
        }
        if (SHOULDERED.contains(weapon.id)) {
            return AnimationLibrary.SHOULDER;
        }
        return weapon.twoHanded ? AnimationLibrary.POLE : AnimationLibrary.ONE_HAND;
    }
}
