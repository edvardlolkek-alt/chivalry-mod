package com.example.bladewound.client;

import java.util.Arrays;

/** What the server last said about our own body. */
public final class ClientState {
    static final byte[] HEALTH = new byte[6];
    static int flags;

    static {
        reset();
    }

    private ClientState() {
    }

    static void reset() {
        Arrays.fill(HEALTH, (byte) 100);
        flags = 0;
    }

    public static void update(byte[] health, int newFlags) {
        System.arraycopy(health, 0, HEALTH, 0, HEALTH.length);
        flags = newFlags;
    }
}
