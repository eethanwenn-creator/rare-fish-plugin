package com.rarefish.plugin.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {

    private final JavaPlugin plugin;
    private final File dataFolder;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public PlayerDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public PlayerData get(Player player) {
        return cache.computeIfAbsent(player.getUniqueId(), uuid -> load(uuid));
    }

    private PlayerData load(UUID uuid) {
        File file = new File(dataFolder, uuid + ".yml");
        PlayerData data = new PlayerData();
        if (file.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            data.rodLevel = yaml.getInt("rod-level", 0);
            data.totalCatches = yaml.getInt("total-catches", 0);
            data.tournamentCatches = yaml.getInt("tournament-catches", 0);
            data.caughtSpeciesIds = new HashSet<>(yaml.getStringList("caught-species"));
        }
        return data;
    }

    public void save(Player player) {
        PlayerData data = cache.get(player.getUniqueId());
        if (data == null) return;

        File file = new File(dataFolder, player.getUniqueId() + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("rod-level", data.rodLevel);
        yaml.set("total-catches", data.totalCatches);
        yaml.set("tournament-catches", data.tournamentCatches);
        yaml.set("caught-species", new java.util.ArrayList<>(data.caughtSpeciesIds));
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save data for " + player.getName() + ": " + e.getMessage());
        }
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            org.bukkit.entity.Player p = plugin.getServer().getPlayer(uuid);
            if (p != null) save(p);
        }
    }

    public static class PlayerData {
        public int rodLevel = 0;
        public int totalCatches = 0;
        public int tournamentCatches = 0;
        public Set<String> caughtSpeciesIds = new HashSet<>();
    }
}
