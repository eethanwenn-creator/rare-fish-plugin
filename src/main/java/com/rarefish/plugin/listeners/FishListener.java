package com.rarefish.plugin.listeners;

import com.rarefish.plugin.data.FishRegistry;
import com.rarefish.plugin.data.FishSpecies;
import com.rarefish.plugin.data.PlayerDataManager;
import com.rarefish.plugin.minigame.ReelMinigameManager;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

public class FishListener implements Listener {

    private final JavaPlugin plugin;
    private final FishRegistry fishRegistry;
    private final PlayerDataManager playerDataManager;
    private final ReelMinigameManager reelMinigameManager;
    private final Random random = new Random();

    public FishListener(JavaPlugin plugin, FishRegistry fishRegistry, PlayerDataManager playerDataManager,
                         ReelMinigameManager reelMinigameManager) {
        this.plugin = plugin;
        this.fishRegistry = fishRegistry;
        this.playerDataManager = playerDataManager;
        this.reelMinigameManager = reelMinigameManager;
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();

        // While a reel minigame is running for this player, we own the hook —
        // ignore/cancel any further vanilla fishing events until it resolves.
        if (reelMinigameManager.hasSession(player)) {
            event.setCancelled(true);
            return;
        }

        if (event.getState() != PlayerFishEvent.State.BITE) return;
        if (!(event.getHook() instanceof FishHook hook)) return;

        double baseChance = plugin.getConfig().getDouble("rare-catch-chance", 0.15);
        int rodLevel = playerDataManager.get(player).rodLevel;
        double bonus = rodLevel * plugin.getConfig().getDouble("rod-upgrade-bonus-per-level", 0.03);
        double chance = Math.min(1.0, baseChance + bonus);

        // Every bite goes through the minigame — a "non-rare roll" just means
        // the fish rolled is pulled from the common tier instead of the full table.
        FishSpecies species = (random.nextDouble() <= chance)
                ? fishRegistry.rollRandomFish()
                : fishRegistry.rollCommonFish();

        if (species == null) return;

        reelMinigameManager.startSession(player, species, hook);
    }
}
