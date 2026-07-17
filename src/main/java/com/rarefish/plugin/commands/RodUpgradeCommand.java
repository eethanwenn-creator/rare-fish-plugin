package com.rarefish.plugin.commands;

import com.rarefish.plugin.data.PlayerDataManager;
import com.rarefish.plugin.economy.EconomyHook;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class RodUpgradeCommand implements CommandExecutor {

    private final PlayerDataManager playerDataManager;
    private final EconomyHook economyHook;
    private final FileConfiguration config;

    public RodUpgradeCommand(PlayerDataManager playerDataManager, EconomyHook economyHook, FileConfiguration config) {
        this.playerDataManager = playerDataManager;
        this.economyHook = economyHook;
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can upgrade their rod.");
            return true;
        }

        PlayerDataManager.PlayerData data = playerDataManager.get(player);
        int maxLevel = config.getInt("max-rod-level", 10);

        if (data.rodLevel >= maxLevel) {
            player.sendMessage(ChatColor.GRAY + "Your rod is already at max level (" + maxLevel + ").");
            return true;
        }

        double costPerLevel = config.getDouble("rod-upgrade-cost-per-level", 250);
        double cost = costPerLevel * (data.rodLevel + 1);

        if (!economyHook.isEnabled()) {
            player.sendMessage(ChatColor.RED + "Rod upgrades require an economy plugin (Vault) to be installed.");
            return true;
        }

        if (!economyHook.has(player, cost)) {
            player.sendMessage(ChatColor.RED + "You need " + economyHook.format(cost) + " to upgrade your rod.");
            return true;
        }
        economyHook.withdraw(player, cost);

        data.rodLevel++;
        double bonus = config.getDouble("rod-upgrade-bonus-per-level", 0.03) * 100;
        player.sendMessage(ChatColor.GREEN + "Rod upgraded to level " + data.rodLevel + "! (+" + bonus + "% rare-catch chance per level, cost: "
                + economyHook.format(cost) + ")");
        return true;
    }
}
