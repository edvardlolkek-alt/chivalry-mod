package com.example.bladewound.client;

import java.util.Arrays;

/** What the server last said about our own body. */
public final class ClientState {
    /** Index in ClassMessage.CLASSES, or -1. */
    public static int playerClass = -1;
    static final byte[] HEALTH = new byte[6];
    static int flags;
    static int stamina = 100;
    /** Seconds left while wounded or captive, and the rescue progress in percent. */
    static int down;
    static int revive;
    static int captive;

    static {
        reset();
    }

    private ClientState() {
    }

    static void reset() {
        playerClass = -1;
        Arrays.fill(HEALTH, (byte) 100);
        flags = 0;
        stamina = 100;
        down = 0;
        revive = 0;
        captive = 0;
    }

    public static void update(byte[] health, int newFlags, int newStamina, int newDown, int newRevive,
                              int newCaptive) {
        down = newDown;
        revive = newRevive;
        captive = newCaptive;
        stamina = newStamina;
        System.arraycopy(health, 0, HEALTH, 0, HEALTH.length);
        flags = newFlags;
    }
}
