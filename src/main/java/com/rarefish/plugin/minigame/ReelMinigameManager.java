package com.rarefish.plugin.minigame;

import com.rarefish.plugin.data.FishItemFactory;
import com.rarefish.plugin.data.FishSpecies;
import com.rarefish.plugin.data.PlayerDataManager;
import com.rarefish.plugin.data.Rarity;
import com.rarefish.plugin.tournament.TournamentManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ReelMinigameManager {

    private final JavaPlugin plugin;
    private final PlayerDataManager playerDataManager;
    private final FishItemFactory fishItemFactory;
    private final TournamentManager tournamentManager;

    private final Map<UUID, FishingSession> sessions = new ConcurrentHashMap<>();
    private BukkitTask tickTask;

    public ReelMinigameManager(JavaPlugin plugin, PlayerDataManager playerDataManager,
                                FishItemFactory fishItemFactory, TournamentManager tournamentManager) {
        this.plugin = plugin;
        this.playerDataManager = playerDataManager;
        this.fishItemFactory = fishItemFactory;
        this.tournamentManager = tournamentManager;
    }

    public boolean hasSession(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public void startSession(Player player, FishSpecies species, FishHook hook) {
        if (hasSession(player)) return;

        FileConfiguration config = plugin.getConfig();
        double climbRate = config.getDouble("minigame.climb-rate", 0.045);
        double fallRate = config.getDouble("minigame.fall-rate", 0.035);
        double fillRate = config.getDouble("minigame.fill-rate", 0.018);
        double drainRate = config.getDouble("minigame.drain-rate", 0.012);
        int timeoutSeconds = config.getInt("minigame.timeout-seconds", 12);

        double[] tuning = difficultyFor(species.rarity());
        double targetSpeed = tuning[0];
        double zoneWidth = tuning[1];

        BossBar bossBar = Bukkit.createBossBar(
                barTitle(species, 0.4), barColorFor(0.4), BarStyle.SOLID);
        bossBar.addPlayer(player);
        bossBar.setProgress(0.4);

        FishingSession session = new FishingSession(player, species, hook, bossBar,
                targetSpeed, zoneWidth, climbRate, fallRate, fillRate, drainRate, timeoutSeconds * 20);
        sessions.put(player.getUniqueId(), session);

        player.sendMessage(ChatColor.AQUA + "Something's biting! " + ChatColor.YELLOW
                + "Hold SHIFT to climb, let go to fall — stay on the marked zone to reel it in!");

        ensureTickTaskRunning();
    }

    public void cancelSession(Player player) {
        FishingSession session = sessions.remove(player.getUniqueId());
        if (session != null) {
            session.bossBar.removeAll();
            if (session.hook != null && !session.hook.isDead()) {
                session.hook.remove();
            }
        }
    }

    private void ensureTickTaskRunning() {
        if (tickTask != null) return;
        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                tickAll();
            }
        }.runTaskTimer(plugin, 2L, 2L);
    }

    private void tickAll() {
        if (sessions.isEmpty()) {
            if (tickTask != null) {
                tickTask.cancel();
                tickTask = null;
            }
            return;
        }

        for (UUID uuid : sessions.keySet()) {
            FishingSession session = sessions.get(uuid);
            if (session == null) continue;
            if (!session.player.isOnline() || session.hook == null || session.hook.isDead()) {
                sessions.remove(uuid);
                session.bossBar.removeAll();
                continue;
            }
            tickOne(session);
        }
    }

    private void tickOne(FishingSession session) {
        session.ticksElapsed += 2;

        // Move the target zone back and forth.
        session.targetCenter += session.targetDirection * session.targetSpeed;
        if (session.targetCenter >= 1.0) {
            session.targetCenter = 1.0;
            session.targetDirection = -1.0;
        } else if (session.targetCenter <= 0.0) {
            session.targetCenter = 0.0;
            session.targetDirection = 1.0;
        }

        // Move the player's reel marker based on sneak input.
        if (session.player.isSneaking()) {
            session.reelPosition += session.climbRate;
        } else {
            session.reelPosition -= session.fallRate;
        }
        session.reelPosition = Math.max(0.0, Math.min(1.0, session.reelPosition));

        // Update overall progress.
        if (session.isReelInZone()) {
            session.progress += session.fillRate;
        } else {
            session.progress -= session.drainRate;
        }
        session.progress = Math.max(0.0, Math.min(1.0, session.progress));

        session.bossBar.setTitle(barTitle(session.species, session.progress));
        session.bossBar.setProgress(session.progress);
        session.bossBar.setColor(barColorFor(session.progress));
        renderTrackingBar(session);

        if (session.progress >= 1.0) {
            resolveCatch(session, true);
        } else if (session.progress <= 0.0) {
            resolveCatch(session, false);
        } else if (session.ticksElapsed >= session.maxTicks) {
            resolveCatch(session, false);
        }
    }

    private void renderTrackingBar(FishingSession session) {
        int width = 40;
        char[] bar = new char[width];
        java.util.Arrays.fill(bar, '-');

        int zoneStart = (int) Math.round((session.targetCenter - session.zoneWidth / 2.0) * (width - 1));
        int zoneEnd = (int) Math.round((session.targetCenter + session.zoneWidth / 2.0) * (width - 1));
        zoneStart = Math.max(0, Math.min(width - 1, zoneStart));
        zoneEnd = Math.max(0, Math.min(width - 1, zoneEnd));
        for (int i = zoneStart; i <= zoneEnd; i++) {
            bar[i] = '=';
        }

        int reelIndex = (int) Math.round(session.reelPosition * (width - 1));
        reelIndex = Math.max(0, Math.min(width - 1, reelIndex));
        bar[reelIndex] = 'O';

        String barString = ChatColor.GRAY + "[" + ChatColor.AQUA + new String(bar) + ChatColor.GRAY + "]";
        session.player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(barString));
    }

    private void resolveCatch(FishingSession session, boolean success) {
        sessions.remove(session.player.getUniqueId());
        session.bossBar.removeAll();
        if (session.hook != null && !session.hook.isDead()) {
            session.hook.remove();
        }

        Player player = session.player;
        FishSpecies species = session.species;

        if (!success) {
            player.sendMessage(ChatColor.RED + "The " + ChatColor.translateAlternateColorCodes('&', species.displayName())
                    + ChatColor.RED + " got away!");
            return;
        }

        player.getInventory().addItem(fishItemFactory.build(species));

        PlayerDataManager.PlayerData data = playerDataManager.get(player);
        boolean isNew = data.caughtSpeciesIds.add(species.id());
        data.totalCatches++;

        tournamentManager.recordCatch(player);

        String rarityColor = ChatColor.translateAlternateColorCodes('&', species.rarity().color());
        player.sendMessage(ChatColor.GREEN + "Caught it! " + rarityColor + species.rarity().name()
                + ChatColor.GREEN + " — " + ChatColor.translateAlternateColorCodes('&', species.displayName()));

        if (isNew) {
            player.sendMessage(ChatColor.GREEN + "New Fishdex entry! Use /fishdex to view your collection.");
        }

        if (species.rarity() == Rarity.LEGENDARY || species.rarity() == Rarity.MYTHIC) {
            player.getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " just reeled in a "
                    + rarityColor + ChatColor.translateAlternateColorCodes('&', species.displayName()) + ChatColor.GOLD + "!");
        }
    }

    private String barTitle(FishSpecies species, double progress) {
        String rarityColor = ChatColor.translateAlternateColorCodes('&', species.rarity().color());
        return ChatColor.AQUA + "Reeling in... " + rarityColor + species.rarity().name()
                + ChatColor.AQUA + " (" + (int) (progress * 100) + "%)";
    }

    private BarColor barColorFor(double progress) {
        if (progress < 0.33) return BarColor.RED;
        if (progress < 0.66) return BarColor.YELLOW;
        return BarColor.GREEN;
    }

    /**
     * Returns {targetSpeed, zoneWidth} — rarer fish move faster and give you a smaller zone to track.
     */
    private double[] difficultyFor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> new double[]{0.008, 0.38};
            case UNCOMMON -> new double[]{0.011, 0.30};
            case RARE -> new double[]{0.015, 0.22};
            case EPIC -> new double[]{0.019, 0.16};
            case LEGENDARY -> new double[]{0.023, 0.12};
            case MYTHIC -> new double[]{0.028, 0.09};
        };
    }
}
