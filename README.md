# SkyBlockClone

A Minecraft **Paper plugin** that recreates the SkyBlock experience as an
original implementation: private void islands, resource collections, skills,
minions, and a coin economy — the classic "one block at a time" progression,
without any Hypixel assets, code, or text.

## Features (phase 1)

- **Private islands** — every player gets their own procedurally generated
  void island (grass patch, trees, pond, ore mound). Falls into the void
  teleport you safely home.
- **Island protection** — only the owner can break/place on their island;
  crops must be fully grown to harvest, pistons are disabled, TNT never
  damages islands.
- **Collections** — over 40 materials tracked in tiers; every block you mine,
  chop, or harvest counts. Collection level-ups pay coins.
- **Skills** — Mining, Foraging, and Farming with an XP curve
  (`xpToNext = 100·level + 10·level²`, cap 50). Level-ups show an action-bar
  flash, a chat/title fanfare, a sound, and a coin reward.
- **Economy** — per-player coin balances, `/sell` at sell-price tiers from
  config, `/pay` to trade with others, starting balance for new players.
- **Interface** — scoreboard sidebar (date, skills, coins), tab list
  header/footer, chest-inventory menus for skills/collections, a hotbar
  "SkyBlock Menu" star, level badges in chat, level-up titles and sounds.
- **Persistence** — everything saved as YAML (`registry.yml`,
  `players/<uuid>.yml`) with autosave every 5 minutes.

## Commands

| Command | Aliases | Description |
|---|---|---|
| `/island` | `/is`, `/home` | Teleport to your island (or `create`) |
| `/collection` | `/coll`, `/collections` | View your collection tiers |
| `/skills` | `/skill` | View Mining / Foraging / Farming levels |
| `/sell` | — | Sell inventory at configured sell prices |
| `/balance` | `/bal`, `/coins` | Check your coin balance |
| `/pay <player> <amount>` | — | Pay another player |

## Building

Requires **JDK 25+** and Maven.

```bash
mvn clean package
```

The plugin jar lands in `target/SkyBlockClone-1.0.0.jar`.
Drop it into your Paper server's `plugins/` folder and restart.

Target platform: **Paper 26.3** (`api-version: 26.3`).

## Configuration

`plugins/SkyBlockClone/config.yml` (defaults shipped in the jar):

- `island.world` / `island.spacing` / `island.void-y` — island grid layout
- `economy.starting-coins` — balance for brand-new players
- `economy.skill-levelup-reward` — coins per skill level-up
- `economy.collection-tier-rewards.*` — coins per collection tier completed
- `sell-prices.*` — per-material sell prices used by `/sell`

## Project layout

```
src/main/java/com/skyblockclone/
├── SkyblockClone.java        # plugin entry point, manager wiring, autosave
├── util/Text.java            # legacy/hex chat formatting helpers
├── island/                   # grid registry, template generation, protection
├── player/                   # per-player profile + YAML storage
├── skills/                   # skill types, XP curve, manager
├── collections/              # tiered collection tracking
├── economy/                  # coin balances, sell prices, rewards
├── listeners/                # break/place, death, void-fall handling
└── commands/                 # island, collection, skills, sell, balance, pay
```

## Note

This is an original work inspired by the *mechanics* of SkyBlock-style
gameplay. It contains no copied assets, code, text, or trademarks from
Hypixel or any other server.
