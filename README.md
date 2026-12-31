# Molten Veins

Molten Veins is a Minecraft mod for Fabric and NeoForge. Mined ores drop smelted items instead of raw ore, and holding a key while mining breaks the whole vein, or a tunnel, a 3x3 area or a flat layer.

Current version: 0.8.8

## Features

### Auto-smelting

When you mine one of these blocks in survival without Silk Touch, it drops the smelted item:

| Block | Drop |
| --- | --- |
| Iron ore, deepslate iron ore | Iron ingot |
| Gold ore, deepslate gold ore | Gold ingot |
| Nether gold ore | Gold nuggets |
| Copper ore, deepslate copper ore | Copper ingots |
| Ancient debris | Netherite scrap |
| Clay | Bricks (can be turned off with Smelt Clay) |

- Fortune increases the number of ingots. It does not change clay or ancient debris.
- Ores from other mods are smelted using their furnace or blast furnace recipe. A block counts as a modded ore if it is in the `c:ores` tag or its id ends in `_ore` or `_ores`.
- Smelting XP is paid at the same rate a furnace would pay. With XP Bonus on, smelting XP is multiplied by a random factor from 1 to 4.

### Vein mining and mining modes

Hold the Vein Mine key (Left Alt by default) while breaking a block. Vein mining does not run in creative mode. There are five modes:

| Mode | What it breaks |
| --- | --- |
| Vein | Connected blocks of the same type, for blocks on the vein mine list. Diagonals count as connected. |
| Excavate | Connected blocks of the same type, for any block. |
| Tunnel | A tunnel 2 to 32 blocks long in the direction you face, 1x2 or 3x3. |
| 3x3 | A 3x3 area on the face of the block you hit. |
| Layer | A flat square around the block, from 3x3 up to 33x33. |

- The Mining Limit (1 to 256 blocks, default 64) applies to every mode.
- The vein mine list covers coal, diamond, emerald, iron, gold, copper, lapis and redstone ores, including the deepslate versions, plus nether gold ore, nether quartz ore, ancient debris, hay bales, clay, obsidian and crying obsidian. Each one can be turned off on its own. Modded ores are included unless the Vein Mine toggle under Modded Ores is off.
- Ores and their deepslate versions can be mined as one vein (Mine Deepslate Ores Together).
- Tool Protection stops mining while the tool still has some durability left, 5 by default.
- Blocks the tool cannot harvest, liquids and unbreakable blocks are skipped.
- Blocks that only break instantly do not use durability.
- Tunnel, 3x3 and Layer never break blocks with a block entity, such as chests. By default they also leave ladders, lanterns, rails and blocks you can walk through (torches, plants, redstone dust) in place. Vines, glow lichen, hanging roots and snow layers are still cleared.

### Magnet

With Magnet on, drops from blocks on the vein mine list go straight into your inventory. Items that do not fit are dropped on the ground.

### Advancements

There are 14 advancements under a Molten Veins tab, such as Hot Hands (auto-smelt gold ore) and Ore Lord (collect a stack of every ore type).

## Controls

| Key | Default | Action |
| --- | --- | --- |
| Vein Mine | Left Alt | Hold while breaking a block to use the current mode |
| Open Settings | Z | Opens the settings screen |
| Cycle Mining Mode | V | Switches to the next mode |
| Mode Scroll Modifier | Not bound | Hold and scroll to change the mode |

All keys can be changed in Options > Controls under Molten Veins.

## Commands

Molten Veins has no commands.

## Configuration

Settings are changed in the settings screen (Z) and saved to `config/moltenveins.json`.

| Option | Default | Description |
| --- | --- | --- |
| `autoSmeltEnabled` | `true` | Auto-smelt ore drops |
| `veinMineEnabled` | `true` | Allow vein mining and the other modes |
| `maxVeinSize` | `64` | Mining Limit: the most blocks one break can take, 1 to 256 |
| `miningMode` | `0` | Current mode: 0 Vein, 1 Excavate, 2 Tunnel, 3 3x3, 4 Layer |
| `tunnelLength` | `8` | Tunnel length, 2 to 32 |
| `tunnel3x3` | `false` | Use a 3x3 tunnel instead of 1x2 |
| `layerRadius` | `8` | Layer radius, 1 to 16 (3x3 to 33x33) |
| `xpMultiplierEnabled` | `true` | XP Bonus for smelted drops |
| `magnetModeEnabled` | `true` | Put drops straight into the inventory |
| `autoSmeltClay` | `true` | Smelt clay into bricks |
| `veinMineModdedOres` | `true` | Vein mine ores from other mods |
| `autoSmeltModdedOres` | `true` | Auto-smelt ores from other mods |
| `mixedOreVeins` | `true` | Mine ores and their deepslate versions as one vein |
| `protectPlacedBlocks` | `true` | Leave ladders, lanterns, rails, torches and plants in Tunnel, 3x3 and Layer |
| `scrollCycleEnabled` | `true` | Allow scroll mode switching while the Mode Scroll Modifier key is held |
| `protectToolEnabled` | `true` | Stop mining before the tool breaks |
| `toolDurabilityReserve` | `5` | Durability to keep when Tool Protection is on |
| `veinMineCoal`, `veinMineDiamond`, `veinMineEmerald`, `veinMineIron`, `veinMineGold`, `veinMineCopper`, `veinMineLapis`, `veinMineRedstone`, `veinMineQuartz`, `veinMineAncientDebris`, `veinMineHayBale`, `veinMineClay`, `veinMineObsidian`, `veinMineCryingObsidian` | `true` | Per-block toggles for the vein mine list |
| `extraBlocks` | `[]` | Extra block ids to vein mine, for example `"mymod:tin_ore"`. Modded ids listed here are also auto-smelted. |
| `blockedBlocks` | `[]` | Block ids that are never mined by the mod in any mode |

Ids without a namespace are read as `minecraft:`. Tags (`#...`) are not supported in these lists.

If the file cannot be read, the mod uses default settings and renames the broken file to `moltenveins.json.broken`.

### Multiplayer

Each player's client sends its settings to the server. The server uses them for that player but limits them to its own config: a feature turned off on the server stays off, and the server's Mining Limit, tunnel length and layer radius are the maximum. `extraBlocks` and `blockedBlocks` always come from the server.

## Supported versions

### Fabric

| Minecraft | Jar | Fabric Loader | Java |
| --- | --- | --- | --- |
| 1.21.8 | `moltenveins-0.8.8-mc1.21.8.jar` | 0.18.3 or newer | 21 |
| 1.21.9 | `moltenveins-0.8.8-mc1.21.9.jar` | 0.18.3 or newer | 21 |
| 1.21.10 | `moltenveins-0.8.8-mc1.21.10.jar` | 0.18.3 or newer | 21 |
| 1.21.11 | `moltenveins-0.8.8-mc1.21.11.jar` | 0.18.3 or newer | 21 |
| 26.1, 26.1.1, 26.1.2 | `moltenveins-0.8.8-mc26.1-26.1.1-26.1.2.jar` | 0.18.4 or newer | 25 |
| 26.2.x | `moltenveins-0.8.8-mc26.2.jar` | 0.18.4 or newer | 25 |
| 26.3.x | `moltenveins-0.8.8-mc26.3.jar` | 0.19.5 or newer | 25 |
| 26.4.x | `moltenveins-0.8.8-mc26.4.jar` | 0.20.1 or newer | 25 |

Fabric API is required.

### NeoForge

| Minecraft | Jar | NeoForge | Java |
| --- | --- | --- | --- |
| 1.21.8 | `moltenveins-neoforge-0.8.8-mc1.21.8.jar` | 21.8.53 or newer | 21 |
| 1.21.9 | `moltenveins-neoforge-0.8.8-mc1.21.9.jar` | 21.9.16-beta or newer | 21 |
| 1.21.10 | `moltenveins-neoforge-0.8.8-mc1.21.10.jar` | 21.10.64 or newer | 21 |
| 1.21.11 | `moltenveins-neoforge-0.8.8-mc1.21.11.jar` | 21.11.42 or newer | 21 |
| 26.1.x | `moltenveins-neoforge-0.8.8-mc26.1-26.1.1-26.1.2.jar` | 26.1.2.78 or newer | 25 |
| 26.2.x | `moltenveins-neoforge-0.8.8-mc26.2.jar` | 26.2.0.8-beta or newer | 25 |
| 26.3.x | `moltenveins-neoforge-0.8.8-mc26.3.jar` | 26.3.0.76 or newer | 25 |
| 26.4.x | `moltenveins-neoforge-0.8.8-mc26.4.jar` | 26.4.0.31-beta or newer | 25 |

## Installation

1. Install Fabric Loader and Fabric API, or NeoForge, for your Minecraft version.
2. Download the jar for your loader and Minecraft version from the table above.
3. Put it in the `mods` folder.

For vein mining in multiplayer, the mod must be installed on both the client and the server. The client sends the key press, and the server does the mining. With the mod only on the server, auto-smelting and Magnet still work, using the server's settings.

## Building

The build scripts are PowerShell scripts for Windows.

Build every version for both loaders:

```
powershell -ExecutionPolicy Bypass -File .\build-release-all.ps1
```

Use `-Only Fabric` or `-Only NeoForge` to build one loader. The mod version is read from `gradle.properties` in each loader folder, and the build stops if the two do not match. Finished jars are copied to `Fabric-Loader/releases` and `Neoforge-Loader/releases`.

The script needs two JDKs. For 1.21.x it looks for a JDK 23 or 21 in `C:\Program Files\Java\` or a JDK 21 in `%USERPROFILE%\.jdks\`. For 26.x it looks for a JDK 25 in the same places. The 0.8.8 jars were built with JDK 21.0.9 and JDK 25.0.5.

Build a single version from inside a loader folder:

```
.\build-version.ps1 -version 1.21.11
```

Set `JAVA_HOME` to the matching JDK first. In `Neoforge-Loader`, `-task runClient` starts a test client instead of building a jar.

### Project layout

- `Fabric-Loader/src` and `Neoforge-Loader/src` hold the Minecraft 1.21.8 sources.
- `versions/<version>/` in each loader holds the files that differ for newer Minecraft versions. `build-version.ps1` copies them over the base sources for the build and restores the base files afterwards.

## License

MIT. See [LICENSE](LICENSE).
