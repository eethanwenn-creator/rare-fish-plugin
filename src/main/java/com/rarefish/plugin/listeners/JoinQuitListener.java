package com.rarefish.plugin.listeners;

import com.rarefish.plugin.data.PlayerDataManager;
import com.rarefish.plugin.minigame.ReelMinigameManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuitListener implements Listener {

    private final PlayerDataManager playerDataManager;
    private final ReelMinigameManager reelMinigameManager;

    public JoinQuitListener(PlayerDataManager playerDataManager, ReelMinigameManager reelMinigameManager) {
        this.playerDataManager = playerDataManager;
        this.reelMinigameManager = reelMinigameManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Warms the cache so the player's data is ready immediately.
        playerDataManager.get(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        playerDataManager.save(event.getPlayer());
        reelMinigameManager.cancelSession(event.getPlayer());
    }
}
