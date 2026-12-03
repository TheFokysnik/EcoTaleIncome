package com.crystalrealm.ecotaleincome.economy;

import com.crystalrealm.compat.EconomyApiBridge;
import java.util.UUID;

/** EconomyAPI adapter; supports delayed startup and the public interface contract. */
public class EconomyApiProvider implements EconomyProvider {
    private final EconomyApiBridge bridge = new EconomyApiBridge();

    @Override public String getName() { return "EconomyAPI"; }
    @Override public boolean isAvailable() { return bridge.isAvailable(); }
    @Override public boolean deposit(UUID uuid, double amount, String reason) {
        return bridge.deposit(uuid, amount, reason);
    }
    public boolean withdraw(UUID uuid, double amount, String reason) {
        return bridge.withdraw(uuid, amount, reason);
    }
    @Override public double getBalance(UUID uuid) { return bridge.getBalance(uuid); }
    public boolean hasBalance(UUID uuid, double amount) {
        return amount >= 0 && bridge.isAvailable() && bridge.getBalance(uuid) >= amount;
    }
    public String format(double amount) { return bridge.format(amount); }
}
