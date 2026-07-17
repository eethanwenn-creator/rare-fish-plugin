package com.rarefish.plugin.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EconomyHook {

    private Economy economy;
    private boolean enabled = false;

    public EconomyHook(JavaPlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault not found — /fishsell will be disabled until an economy plugin + Vault are installed.");
            return;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().warning("No economy plugin found via Vault — /fishsell will be disabled.");
            return;
        }
        this.economy = rsp.getProvider();
        this.enabled = true;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void deposit(Player player, double amount) {
        if (enabled) {
            economy.depositPlayer(player, amount);
        }
    }

    public boolean has(Player player, double amount) {
        return enabled && economy.has(player, amount);
    }

    public boolean withdraw(Player player, double amount) {
        if (!enabled) return false;
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public String format(double amount) {
        return enabled ? economy.format(amount) : String.valueOf(amount);
    }
}
