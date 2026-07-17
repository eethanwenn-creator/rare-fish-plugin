package com.rarefish.plugin;

import com.rarefish.plugin.commands.FishDexCommand;
import com.rarefish.plugin.commands.FishSellCommand;
import com.rarefish.plugin.commands.FishTopCommand;
import com.rarefish.plugin.commands.FishTournamentCommand;
import com.rarefish.plugin.commands.RodUpgradeCommand;
import com.rarefish.plugin.data.FishItemFactory;
import com.rarefish.plugin.data.FishRegistry;
import com.rarefish.plugin.data.PlayerDataManager;
import com.rarefish.plugin.economy.EconomyHook;
import com.rarefish.plugin.listeners.FishListener;
import com.rarefish.plugin.listeners.JoinQuitListener;
import com.rarefish.plugin.minigame.ReelMinigameManager;
import com.rarefish.plugin.tournament.TournamentManager;
import org.bukkit.plugin.java.JavaPlugin;

public class RareFishPlugin extends JavaPlugin {

    private FishRegistry fishRegistry;
    private PlayerDataManager playerDataManager;
    private FishItemFactory fishItemFactory;
    private EconomyHook economyHook;
    private TournamentManager tournamentManager;
    private ReelMinigameManager reelMinigameManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.fishRegistry = new FishRegistry();
        this.fishRegistry.load(getConfig());

        this.playerDataManager = new PlayerDataManager(this);
        this.fishItemFactory = new FishItemFactory(this);
        this.economyHook = new EconomyHook(this);
        this.tournamentManager = new TournamentManager();
        this.reelMinigameManager = new ReelMinigameManager(this, playerDataManager, fishItemFactory, tournamentManager);

        getServer().getPluginManager().registerEvents(
                new FishListener(this, fishRegistry, playerDataManager, reelMinigameManager), this);
        getServer().getPluginManager().registerEvents(
                new JoinQuitListener(playerDataManager, reelMinigameManager), this);

        getCommand("fishdex").setExecutor(new FishDexCommand(playerDataManager, fishRegistry));
        getCommand("fishtop").setExecutor(new FishTopCommand(playerDataManager));
        getCommand("fishsell").setExecutor(new FishSellCommand(fishItemFactory, fishRegistry, economyHook));
        getCommand("rodupgrade").setExecutor(new RodUpgradeCommand(playerDataManager, economyHook, getConfig()));
        getCommand("fishtournament").setExecutor(new FishTournamentCommand(tournamentManager));

        getLogger().info("RareFish enabled — " + fishRegistry.all().size() + " fish species loaded.");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
    }

    public FishRegistry getFishRegistry() {
        return fishRegistry;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }
}
