package com.hypixel.hytale.server.core.universe;

/**
 * Stub — Universe provides access to global server state.
 */
public class Universe {
    private static final Universe INSTANCE = new Universe();

    public static Universe get() { return INSTANCE; }

    public int getPlayerCount() { return 0; }
}
