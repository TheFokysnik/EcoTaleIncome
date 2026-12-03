package com.crystalrealm.ecotaleincome.util;

import org.joml.Vector3i;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves block positions from Hytale ECS events without hard-linking to a single API version.
 */
public final class EventTargetBlockResolver {

    private static final PluginLogger LOGGER = PluginLogger.forEnclosingClass();
    private static final String[] POSITION_METHOD_NAMES = {
            "getTargetBlock",
            "getBlockPosition",
            "getBlockPos",
            "getTargetPosition",
            "getPosition",
            "getLocation"
    };
    private static final Set<String> LOGGED_MISSING_CLASSES = ConcurrentHashMap.newKeySet();

    private EventTargetBlockResolver() {}

    @Nullable
    public static Vector3i resolve(@Nullable Object event) {
        if (event == null) {
            return null;
        }

        Class<?> eventClass = event.getClass();
        for (String methodName : POSITION_METHOD_NAMES) {
            try {
                Method method = eventClass.getMethod(methodName);
                Object result = method.invoke(event);
                if (result instanceof Vector3i vector) {
                    return vector;
                }
            } catch (ReflectiveOperationException | SecurityException | NoSuchMethodError | NoSuchFieldError ignored) {
            }
        }

        String className = eventClass.getName();
        if (LOGGED_MISSING_CLASSES.add(className)) {
            LOGGER.warn("Could not resolve block position for {}. Tried methods: {}",
                    className, String.join(", ", POSITION_METHOD_NAMES));
        }
        return null;
    }
}