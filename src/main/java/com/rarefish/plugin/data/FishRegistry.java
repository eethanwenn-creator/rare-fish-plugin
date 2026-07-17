package com.rarefish.plugin.data;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class FishRegistry {

    private final List<FishSpecies> allFish = new ArrayList<>();
    private final Map<String, FishSpecies> byId = new HashMap<>();
    private final Random random = new Random();

    public void load(FileConfiguration config) {
        allFish.clear();
        byId.clear();

        List<Map<?, ?>> entries = config.getMapList("fish");
        for (Map<?, ?> entry : entries) {
            String id = String.valueOf(entry.get("id"));
            String displayName = String.valueOf(entry.get("display-name"));
            Rarity rarity = Rarity.valueOf(String.valueOf(entry.get("rarity")));
            double weight = entry.get("weight") instanceof Number n ? n.doubleValue() : 1.0;
            double value = entry.get("value") instanceof Number n ? n.doubleValue() : 0.0;

            FishSpecies species = new FishSpecies(id, displayName, rarity, weight, value);
            allFish.add(species);
            byId.put(id, species);
        }
    }

    /**
     * Rolls a weighted-random fish from the whole table.
     */
    public FishSpecies rollRandomFish() {
        double totalWeight = allFish.stream().mapToDouble(FishSpecies::weight).sum();
        double roll = random.nextDouble() * totalWeight;
        double cumulative = 0;
        for (FishSpecies species : allFish) {
            cumulative += species.weight();
            if (roll <= cumulative) {
                return species;
            }
        }
        // Fallback (shouldn't happen unless list is empty)
        return allFish.isEmpty() ? null : allFish.get(allFish.size() - 1);
    }

    /**
     * Rolls a weighted-random fish restricted to the COMMON rarity tier —
     * used for the "not a rare roll" case so every bite still goes through
     * the reel minigame, just with an easier common fish on the line.
     */
    public FishSpecies rollCommonFish() {
        List<FishSpecies> common = allFish.stream().filter(f -> f.rarity() == Rarity.COMMON).toList();
        if (common.isEmpty()) return rollRandomFish();

        double totalWeight = common.stream().mapToDouble(FishSpecies::weight).sum();
        double roll = random.nextDouble() * totalWeight;
        double cumulative = 0;
        for (FishSpecies species : common) {
            cumulative += species.weight();
            if (roll <= cumulative) {
                return species;
            }
        }
        return common.get(common.size() - 1);
    }

    public List<FishSpecies> all() {
        return allFish;
    }

    public FishSpecies get(String id) {
        return byId.get(id);
    }
}
