package com.rarefish.plugin.commands;

import com.rarefish.plugin.data.FishRegistry;
import com.rarefish.plugin.data.FishSpecies;
import com.rarefish.plugin.data.PlayerDataManager;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FishDexCommand implements CommandExecutor {

    private final PlayerDataManager playerDataManager;
    private final FishRegistry fishRegistry;

    public FishDexCommand(PlayerDataManager playerDataManager, FishRegistry fishRegistry) {
        this.playerDataManager = playerDataManager;
        this.fishRegistry = fishRegistry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player target;
        if (args.length > 0) {
            OfflinePlayer off = Bukkit.getPlayer(args[0]);
            if (!(off instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "That player isn't online.");
                return true;
            }
            target = (Player) off;
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            sender.sendMessage(ChatColor.RED + "Console must specify a player name.");
            return true;
        }

        PlayerDataManager.PlayerData data = playerDataManager.get(target);
        int total = fishRegistry.all().size();
        int caught = data.caughtSpeciesIds.size();

        sender.sendMessage(ChatColor.AQUA + "=== " + target.getName() + "'s Fishdex (" + caught + "/" + total + ") ===");
        for (FishSpecies species : fishRegistry.all()) {
            boolean has = data.caughtSpeciesIds.contains(species.id());
            String rarityColor = ChatColor.translateAlternateColorCodes('&', species.rarity().color());
            String line = has
                    ? ChatColor.GREEN + "[X] " + rarityColor + ChatColor.translateAlternateColorCodes('&', species.displayName())
                    : ChatColor.GRAY + "[ ] ??? (" + species.rarity().name() + ")";
            sender.sendMessage(line);
        }
        return true;
    }
}
