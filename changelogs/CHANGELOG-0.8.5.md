# Molten Veins 0.8.5

Three new things this time. Veins now cross the deepslate line in one go, the shape modes stop
eating your torches, and the settings screen finally has a page for the options that used to be
hidden in the config file. Plus two fixes, one of which means you get more XP.

**Minecraft:** 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3
**Loaders:** Fabric and NeoForge

---

## New: veins that cross into deepslate

Iron ore and deepslate iron ore used to count as two different blocks. So when a vein sat right
on the line where stone turns into deepslate, you only got half of it and had to go back for the
rest. Now both versions are mined together as one vein. That works for every ore that has a
deepslate version, and for modded ores too when they're named the same way.

On by default. You can turn it off on the new settings page.

---

## New: shape modes leave your torches alone

Tunnel, Hammer and Layer used to break everything in their path, including the torches you'd
just put up. Mine a tunnel, place torches, keep digging, and the next swing would knock them all
off the wall.

Now those three modes leave alone anything you can walk through: torches, rails, redstone,
buttons, levers, pressure plates, flowers and crops. Ladders and lanterns are spared too. Vein
and Excavate mode aren't affected, since you're aiming those at something on purpose.

On by default. If you'd rather a Layer pass clears grass and flowers as well, switch it off on
the new settings page.

---

## New: a second settings page

The settings screen has a **MORE** button now, next to Done. It opens a second page with the
options that until now you could only change by editing `moltenveins.json`:

- **Mine Deepslate Ores Together** (new)
- **Spare Torches, Rails & Plants** (new)
- **Scroll Mode Switching**, which still needs the Mode Scroll Modifier key bound in Controls
- **Modded ores:** vein mine them, and auto-smelt them
- **Stop Before My Tool Breaks**, with a slider for how much durability to keep

The main page is exactly the same as before. **BACK** takes you back to it.

---

## Fixes

**Auto-smelting paid a flat 1 XP per block, no matter how much came out.** A Fortune III pickaxe
giving you four iron ingots from one ore paid the same XP as a plain pickaxe giving one, and
copper, which drops a handful, was the same story. You now get what a furnace would pay for the
same ingots: 0.7 per iron or copper ingot, 1 per gold ingot, 2 per netherite scrap and 0.3 per
brick. The leftover fraction is paid as a chance, the way the furnace does it. Fortune and copper
pay noticeably more now. A single iron ingot with no Fortune works out a touch lower on average,
since a furnace only pays 0.7 for it.

**Tunnel mode left the floor behind when you mined at eye level.** The tunnel always grew upward
from whichever block you hit. Mine the block in front of your face and it dug that row and the
one above it, leaving the floor row standing so you couldn't walk in. A wide 3x3 tunnel sat one
row too high for the same reason. It now lines up with you, so you can walk straight in.

---

## Which jar do I want

| Minecraft | Fabric | NeoForge |
|-----------|--------|----------|
| 1.21.8 | `moltenveins-0.8.5-mc1.21.8.jar` | `moltenveins-neoforge-0.8.5-mc1.21.8.jar` |
| 1.21.9 | `moltenveins-0.8.5-mc1.21.9.jar` | `moltenveins-neoforge-0.8.5-mc1.21.9.jar` |
| 1.21.10 | `moltenveins-0.8.5-mc1.21.10.jar` | `moltenveins-neoforge-0.8.5-mc1.21.10.jar` |
| 1.21.11 | `moltenveins-0.8.5-mc1.21.11.jar` | `moltenveins-neoforge-0.8.5-mc1.21.11.jar` |
| 26.1 / 26.1.1 / 26.1.2 | `moltenveins-0.8.5-mc26.1-26.1.1-26.1.2.jar` | `moltenveins-neoforge-0.8.5-mc26.1-26.1.1-26.1.2.jar` |
| 26.2 | `moltenveins-0.8.5-mc26.2.jar` | `moltenveins-neoforge-0.8.5-mc26.2.jar` |
| 26.3 | `moltenveins-0.8.5-mc26.3.jar` | `moltenveins-neoforge-0.8.5-mc26.3.jar` |

Grab the one matching your version and your loader, drop it in `mods`, done.

**Fabric:** Fabric Loader plus Fabric API. **NeoForge:** the matching NeoForge version, and
`26.3.0.76` or newer if you are on 26.3.
**Java:** 21 for the 1.21.x jars, 25 for the 26.x jars.

Your config carries straight over. The two new options switch themselves on the first time you
launch.

---

Found something broken? Come tell me, I'd genuinely rather know.

[![Discord](https://img.shields.io/badge/Discord-Join%20the%20Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZPXPEXdQQ9)
