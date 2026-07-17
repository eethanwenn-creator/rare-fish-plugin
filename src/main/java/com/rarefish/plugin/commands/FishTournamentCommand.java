package com.rarefish.plugin.commands;

import com.rarefish.plugin.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class FishTournamentCommand implements CommandExecutor {

    private final TournamentManager tournamentManager;

    public FishTournamentCommand(TournamentManager tournamentManager) {
        this.tournamentManager = tournamentManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /fishtournament <start|stop|info>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start" -> {
                if (!sender.hasPermission("rarefish.tournament.manage")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
                    return true;
                }
                if (tournamentManager.isActive()) {
                    sender.sendMessage(ChatColor.RED + "A tournament is already running.");
                    return true;
                }
                tournamentManager.start();
            }
            case "stop" -> {
                if (!sender.hasPermission("rarefish.tournament.manage")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
                    return true;
                }
                if (!tournamentManager.isActive()) {
                    sender.sendMessage(ChatColor.RED + "No tournament is currently running.");
                    return true;
                }
                tournamentManager.stop();
            }
            case "info" -> {
                sender.sendMessage(ChatColor.AQUA + "Tournament status: "
                        + (tournamentManager.isActive() ? ChatColor.GREEN + "ACTIVE" : ChatColor.GRAY + "not running"));

                List<Map.Entry<UUID, Integer>> sorted = tournamentManager.standings().entrySet().stream()
                        .sorted(Comparator.<Map.Entry<UUID, Integer>>comparingInt(Map.Entry::getValue).reversed())
                        .collect(Collectors.toList());

                int rank = 1;
                for (Map.Entry<UUID, Integer> entry : sorted.subList(0, Math.min(10, sorted.size()))) {
                    OfflinePlayer op = Bukkit.getOfflinePlayer(entry.getKey());
                    sender.sendMessage(ChatColor.GOLD + "#" + rank + " " + ChatColor.WHITE + op.getName() + ChatColor.GRAY + " - " + entry.getValue() + " catches");
                    rank++;
                }
            }
            default -> sender.sendMessage(ChatColor.RED + "Usage: /fishtournament <start|stop|info>");
        }
        return true;
    }
}
