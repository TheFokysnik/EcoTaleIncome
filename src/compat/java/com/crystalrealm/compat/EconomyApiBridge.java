package com.crystalrealm.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/** Uses the public API interface, including when the implementation class is not public. */
public final class EconomyApiBridge {
    private Class<?> apiType;
    private Object api;

    public boolean isAvailable() {
        try {
            if (apiType == null) apiType = Class.forName("com.sennecoolgames.economyapi.EconomyAPI");
            api = apiType.getMethod("getAPI").invoke(null);
            return api != null;
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            api = null;
            return false;
        }
    }

    public boolean deposit(UUID uuid, double amount, String reason) {
        return transact("deposit", uuid, amount, reason);
    }

    public boolean withdraw(UUID uuid, double amount, String reason) {
        return transact("withdraw", uuid, amount, reason);
    }

    private boolean transact(String operation, UUID uuid, double amount, String reason) {
        if (uuid == null || !Double.isFinite(amount) || amount < 0 || !isAvailable()) return false;
        try {
            Method method = apiType.getMethod(operation, UUID.class, double.class, String.class);
            Object result = method.invoke(api, uuid, amount, reason);
            return method.getReturnType() == void.class || Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | LinkageError failed) {
            return false;
        }
    }

    public double getBalance(UUID uuid) {
        if (!isAvailable()) return -1;
        try {
            return ((Number) apiType.getMethod("getBalance", UUID.class).invoke(api, uuid)).doubleValue();
        } catch (ReflectiveOperationException | LinkageError failed) {
            return -1;
        }
    }

    public String format(double amount) {
        if (isAvailable()) {
            try {
                return String.valueOf(apiType.getMethod("format", double.class).invoke(api, amount));
            } catch (ReflectiveOperationException | LinkageError ignored) { }
        }
        return String.format(java.util.Locale.ROOT, "%.2f", amount);
    }
}
