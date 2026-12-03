package com.crystalrealm.compat;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

/** Leaf handlers enforce the plugin's documented permission nodes. */
public class PluginCommandCollection extends AbstractCommandCollection {
    public PluginCommandCollection(String name, String description) {
        super(name, description);
        requireNoPermission();
    }
}
