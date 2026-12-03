package com.crystalrealm.compat;

import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.console.ConsoleSender;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import java.lang.reflect.Method;
import java.util.UUID;

/** Provider decisions are final: a denied leaf must not be retried as a wildcard. */
public final class PermissionResolver {
    private PermissionResolver() {}

    public static boolean hasPermission(CommandSender sender, String node) {
        if (sender instanceof ConsoleSender) return sender.hasPermission(node);
        Boolean result = check(sender.getUuid(), node);
        return result != null ? result : sender.hasPermission(node);
    }

    /** Null means that no permission service is available, not a denied permission. */
    public static Boolean check(UUID uuid, String node) {
        if (uuid == null || node == null || node.isBlank()) return false;
        Boolean result = luckPerms(uuid, node);
        if (result != null) return result;
        result = hyperPerms(uuid, node);
        if (result != null) return result;
        try {
            PermissionsModule module = PermissionsModule.get();
            return module == null ? null : module.hasPermission(uuid, node);
        } catch (IllegalStateException | LinkageError unavailable) {
            return null;
        }
    }

    private static Boolean luckPerms(UUID uuid, String node) {
        try {
            Class<?> provider = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object api = provider.getMethod("get").invoke(null);
            Class<?> apiType = Class.forName("net.luckperms.api.LuckPerms");
            Object manager = apiType.getMethod("getUserManager").invoke(api);
            Class<?> managerType = Class.forName("net.luckperms.api.model.user.UserManager");
            Object user = managerType.getMethod("getUser", UUID.class).invoke(manager, uuid);
            // Loading an offline user must not block a world/command thread on database IO.
            if (user == null) return false;
            Class<?> userType = Class.forName("net.luckperms.api.model.user.User");
            Method cachedMethod = userType.getMethod("getCachedData");
            Object cached = cachedMethod.invoke(user);
            Method dataMethod = cachedMethod.getReturnType().getMethod("getPermissionData");
            Object data = dataMethod.invoke(cached);
            Object state = dataMethod.getReturnType().getMethod("checkPermission", String.class)
                    .invoke(data, node);
            return "TRUE".equals(state.toString());
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return null;
        }
    }

    private static Boolean hyperPerms(UUID uuid, String node) {
        try {
            Class<?> entry = Class.forName("com.hyperperms.HyperPerms");
            Object api = entry.getMethod("getApi").invoke(null);
            if (api == null) return null; // Retry on the next check after the provider starts.
            Class<?> apiType = Class.forName("com.hyperperms.api.HyperPermsAPI");
            Method contextsMethod = apiType.getMethod("getContexts", UUID.class);
            Object contexts = contextsMethod.invoke(api, uuid);
            Object state = apiType.getMethod("getPermissionValue", UUID.class, String.class,
                    contextsMethod.getReturnType()).invoke(api, uuid, node, contexts);
            return "TRUE".equals(state.toString());
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return null;
        }
    }
}
