package com.crystalrealm.compat;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;

/** Permission policy must be set before this command is attached to its parent. */
public abstract class PluginAsyncCommand extends AbstractAsyncCommand {
    protected PluginAsyncCommand(String name, String description) {
        super(name, description);
        requireNoPermission();
    }
}
