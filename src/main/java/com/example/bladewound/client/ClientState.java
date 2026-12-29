package com.example.bladewound.client;

import java.util.Arrays;

/** What the server last said about our own body. */
public final class ClientState {
    static final byte[] HEALTH = new byte[6];
    static int flags;
    static int stamina = 100;

    static {
        reset();
    }

    private ClientState() {
    }

    static void reset() {
        Arrays.fill(HEALTH, (byte) 100);
        flags = 0;
        stamina = 100;
    }

    public static void update(byte[] health, int newFlags, int newStamina) {
        stamina = newStamina;
        System.arraycopy(health, 0, HEALTH, 0, HEALTH.length);
        flags = newFlags;
    }
}
