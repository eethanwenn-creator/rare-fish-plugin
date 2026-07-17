package com.rarefish.plugin.commands;

import com.rarefish.plugin.data.FishItemFactory;
import com.rarefish.plugin.data.FishRegistry;
import com.rarefish.plugin.data.FishSpecies;
import com.rarefish.plugin.economy.EconomyHook;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FishSellCommand implements CommandExecutor {

    private final FishItemFactory fishItemFactory;
    private final FishRegistry fishRegistry;
    private final EconomyHook economyHook;

    public FishSellCommand(FishItemFactory fishItemFactory, FishRegistry fishRegistry, EconomyHook economyHook) {
        this.fishItemFactory = fishItemFactory;
        this.fishRegistry = fishRegistry;
        this.economyHook = economyHook;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can sell fish.");
            return true;
        }
        if (!economyHook.isEnabled()) {
            sender.sendMessage(ChatColor.RED + "Selling is disabled — no economy plugin (Vault) is installed on this server.");
            return true;
        }

        double totalValue = 0;
        int soldCount = 0;

        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            String fishId = fishItemFactory.readFishId(item);
            if (fishId == null) continue;

            FishSpecies species = fishRegistry.get(fishId);
            if (species == null) continue;

            totalValue += species.value() * item.getAmount();
            soldCount += item.getAmount();
            player.getInventory().setItem(i, null);
        }

        if (soldCount == 0) {
            player.sendMessage(ChatColor.GRAY + "You don't have any fish to sell.");
            return true;
        }

        economyHook.deposit(player, totalValue);
        player.sendMessage(ChatColor.GREEN + "Sold " + soldCount + " fish for " + economyHook.format(totalValue) + "!");
        return true;
    }
}
