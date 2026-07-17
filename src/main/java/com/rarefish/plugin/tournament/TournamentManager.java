package com.rarefish.plugin.tournament;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TournamentManager {

    private boolean active = false;
    private final Map<UUID, Integer> catches = new HashMap<>();

    public boolean isActive() {
        return active;
    }

    public void start() {
        active = true;
        catches.clear();
        Bukkit.broadcastMessage(ChatColor.AQUA + "A fishing tournament has started! Catch as many fish as you can. Use /fishtournament info to check standings.");
    }

    public String stop() {
        active = false;
        UUID winner = null;
        int best = -1;
        for (Map.Entry<UUID, Integer> entry : catches.entrySet()) {
            if (entry.getValue() > best) {
                best = entry.getValue();
                winner = entry.getKey();
            }
        }
        String winnerName = "Nobody";
        if (winner != null) {
            Player p = Bukkit.getPlayer(winner);
            winnerName = p != null ? p.getName() : winnerName;
        }
        Bukkit.broadcastMessage(ChatColor.AQUA + "The fishing tournament has ended! Winner: "
                + ChatColor.GOLD + winnerName + ChatColor.AQUA + " with " + best + " catches.");
        return winnerName;
    }

    public void recordCatch(Player player) {
        if (!active) return;
        catches.merge(player.getUniqueId(), 1, Integer::sum);
    }

    public Map<UUID, Integer> standings() {
        return catches;
    }
}
