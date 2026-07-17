package com.rarefish.plugin.minigame;

import com.rarefish.plugin.data.FishSpecies;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;

public class FishingSession {

    public final Player player;
    public final FishSpecies species;
    public final FishHook hook;
    public final BossBar bossBar;

    // Position of the moving target zone's center, 0.0 - 1.0
    public double targetCenter = 0.5;
    public double targetDirection = 1.0;
    public final double targetSpeed;
    public final double zoneWidth;

    // Position of the player-controlled reel marker, 0.0 - 1.0
    public double reelPosition = 0.5;
    public final double climbRate;
    public final double fallRate;

    // Overall catch progress, 0.0 (fish escapes) - 1.0 (caught)
    public double progress = 0.4;
    public final double fillRate;
    public final double drainRate;

    public int ticksElapsed = 0;
    public final int maxTicks;

    public FishingSession(Player player, FishSpecies species, FishHook hook, BossBar bossBar,
                           double targetSpeed, double zoneWidth, double climbRate, double fallRate,
                           double fillRate, double drainRate, int maxTicks) {
        this.player = player;
        this.species = species;
        this.hook = hook;
        this.bossBar = bossBar;
        this.targetSpeed = targetSpeed;
        this.zoneWidth = zoneWidth;
        this.climbRate = climbRate;
        this.fallRate = fallRate;
        this.fillRate = fillRate;
        this.drainRate = drainRate;
        this.maxTicks = maxTicks;
    }

    public boolean isReelInZone() {
        double half = zoneWidth / 2.0;
        return reelPosition >= (targetCenter - half) && reelPosition <= (targetCenter + half);
    }
}
