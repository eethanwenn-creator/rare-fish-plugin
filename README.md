# RareFish — Minecraft Fishing Plugin

A Paper/Spigot plugin that turns fishing into a rare-catch collecting game:
rarity-tiered fish (Common → Mythic), a Fishdex collection tracker, a
leaderboard, rod upgrades, tournaments, and selling fish for money.

**The catching minigame:** instead of instantly getting a fish when you
bite, a boss bar and action-bar tracking display appear. Hold **shift** to
climb toward the moving target zone; let go and gravity pulls you back down.
Stay on the zone to fill up the catch meter — drift off it and the meter
drains. Rarer fish move faster and give you a smaller zone to track, so
Mythic fish are a real challenge to land. Miss too much (or run out of time)
and the fish gets away. All of the speeds/rates are tunable in `config.yml`
under `minigame:`.

## 1. Build the plugin

You need **Java 17+** and **Maven** installed, plus an internet connection
(Maven needs to download the Paper and Vault API jars).

```bash
cd fishing-plugin
mvn clean package
```

This produces `target/RareFish.jar`. That's the file you install on your server.

## 2. Get a server to install it on

Since this uses custom plugins, you need **Paper** (or Spigot), not vanilla
Minecraft. Options, easiest to hardest:

| Option | Cost | Notes |
|---|---|---|
| **Aternos** | Free | Easiest for a first public server. Server sleeps when empty. Upload your .jar in the "Plugins" tab. |
| **Shockbyte / Apex / PebbleHost** | ~$3–10/mo | Always-on, better performance, still very beginner-friendly panels. |
| **Your own PC** | Free | Download [Paper](https://papermc.io/downloads) for your Minecraft version, run it, drop the jar in the `plugins` folder. You'll need to port-forward your router (or use a tunnel service like ngrok/playit.gg) for people outside your house to join. |
| **VPS (DigitalOcean, etc.)** | ~$5+/mo | Most control, most setup work — you SSH in and manage it yourself. |

For a first public server, **Aternos or a cheap host like Shockbyte** is the
practical choice. Both let you just upload `RareFish.jar` into a `plugins`
folder through a web panel — no command line needed.

## 3. Install

1. Also download and install **Vault** (https://www.spigotmc.org/resources/vault.34315/)
   and an economy plugin like **EssentialsX** if you want `/fishsell` and
   `/rodupgrade` to work with real currency. Without Vault + an economy
   plugin, those two commands will politely tell players they're disabled —
   nothing breaks.
2. Put `RareFish.jar`, `Vault.jar`, and your economy plugin's jar into your
   server's `plugins/` folder.
3. Restart the server.
4. A `plugins/RareFish/config.yml` will be generated — edit it to add/change
   fish species, rarities, values, and catch odds without touching code.

## 4. Commands

| Command | What it does |
|---|---|
| `/fishdex [player]` | Shows caught/total fish species and which ones are still a mystery |
| `/fishtop` | Leaderboard by total fish caught |
| `/fishsell` | Sells every custom fish in your inventory for coins |
| `/rodupgrade` | Spend coins to permanently raise your rare-catch odds |
| `/fishtournament start\|stop\|info` | Op-only: run a timed catching contest, `info` shows live standings to anyone |

## 5. Tuning the game

Everything in `config.yml` is safe to edit live (server restart or a
`/reload` picks it up):

- `rare-catch-chance` — base odds a catch rolls on the custom fish table
  instead of vanilla loot
- `rod-upgrade-bonus-per-level` / `max-rod-level` — how much rods help, and
  the level cap
- `fish:` list — add as many species as you want; `weight` controls how
  common a fish is *within* the rare table, `value` is its sell price

## 6. What's not included yet (ideas to extend)

- Automatic `/fishtournament start` on a schedule (currently manual, op-run)
- Fishing rod cosmetic skins per tier
- A GUI (chest menu) version of `/fishdex` instead of chat text
- Per-biome or per-region fish pools (e.g. ocean vs. river-only species)

Happy to build any of these out next — just say which.
