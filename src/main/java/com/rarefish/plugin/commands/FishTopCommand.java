package com.rarefish.plugin.commands;

import com.rarefish.plugin.data.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class FishTopCommand implements CommandExecutor {

    private final PlayerDataManager playerDataManager;

    public FishTopCommand(PlayerDataManager playerDataManager) {
        this.playerDataManager = playerDataManager;
    }

    private record Entry(String name, int total) {}

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<Entry> entries = new ArrayList<>();

        for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
            org.bukkit.entity.Player online = op.getPlayer();
            int total;
            if (online != null) {
                total = playerDataManager.get(online).totalCatches;
            } else {
                total = readTotalFromDisk(op.getUniqueId());
            }
            if (total > 0) {
                entries.add(new Entry(op.getName() != null ? op.getName() : op.getUniqueId().toString(), total));
            }
        }

        entries.sort(Comparator.comparingInt(Entry::total).reversed());

        sender.sendMessage(ChatColor.AQUA + "=== Fishing Leaderboard ===");
        int rank = 1;
        for (Entry e : entries.subList(0, Math.min(10, entries.size()))) {
            sender.sendMessage(ChatColor.GOLD + "#" + rank + " " + ChatColor.WHITE + e.name() + ChatColor.GRAY + " - " + e.total() + " catches");
            rank++;
        }
        if (entries.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "Nobody has caught any fish yet.");
        }
        return true;
    }

    private int readTotalFromDisk(UUID uuid) {
        File file = new File(Bukkit.getPluginManager().getPlugin("RareFish").getDataFolder(), "playerdata/" + uuid + ".yml");
        if (!file.exists()) return 0;
        return org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(file).getInt("total-catches", 0);
    }
}
