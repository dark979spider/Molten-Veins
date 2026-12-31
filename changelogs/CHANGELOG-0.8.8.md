# Molten Veins 0.8.8

Minecraft 26.4.1 is supported on Fabric and NeoForge, and I fixed a few bugs, one of which could
wipe your whole config over a single typo.

**Minecraft:** 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1
**Loaders:** Fabric and NeoForge

---

## Minecraft 26.4.1

The 26.4 jars run on 26.4.1 too, so there's no separate jar for it. 26.4.1 is a tiny patch, and
I checked: nothing Molten Veins uses changed between 26.4 and 26.4.1.

NeoForge has 26.4.1 betas out now, and I checked the newest one (`26.4.1.7-beta`) the same way.
Everything Molten Veins needs is there and unchanged, so the NeoForge 26.4 jar works on it.

---

## Fixes

**One typo in your config file wiped all your settings.** If `moltenveins.json` had a mistake in
it, like a missing comma or a number where a list should be, the mod threw the whole file away
and started over with defaults. That included your `extraBlocks` and `blockedBlocks` lists, with
nothing to get them back from. Now the broken file gets saved as `moltenveins.json.broken` before
the defaults are written. Fix the mistake in it, rename it back to `moltenveins.json`, and your
settings are back.

**Scroll mode switching skipped modes on trackpads and smooth-scrolling mice.** Those send lots
of tiny scroll steps instead of one big one, and every tiny step switched the mode. So one swipe
could jump straight past the mode you wanted. Now it adds the small steps up and switches once
per full notch, the same way the hotbar does.

**Auto-smelting a big modded ore drop could make items vanish later.** If a modded ore dropped a
lot of something that smelts into several items each, the mod could make one oversized stack,
like 108 nuggets in a single stack. Those don't stack with anything, and a stack that big on the
ground disappeared the next time its chunk was saved and loaded. Smelted drops are now split into
normal sized stacks.

**Block ids with a slash in them never worked in your block lists.** Some mods name their blocks
with a folder in the name, like `mymod:ores/tin`. Putting one of those in `extraBlocks` or
`blockedBlocks` did nothing. They work now.

---

## Which jar do I want

| Minecraft | Fabric | NeoForge |
|-----------|--------|----------|
| 1.21.8 | `moltenveins-0.8.8-mc1.21.8.jar` | `moltenveins-neoforge-0.8.8-mc1.21.8.jar` |
| 1.21.9 | `moltenveins-0.8.8-mc1.21.9.jar` | `moltenveins-neoforge-0.8.8-mc1.21.9.jar` |
| 1.21.10 | `moltenveins-0.8.8-mc1.21.10.jar` | `moltenveins-neoforge-0.8.8-mc1.21.10.jar` |
| 1.21.11 | `moltenveins-0.8.8-mc1.21.11.jar` | `moltenveins-neoforge-0.8.8-mc1.21.11.jar` |
| 26.1 / 26.1.1 / 26.1.2 | `moltenveins-0.8.8-mc26.1-26.1.1-26.1.2.jar` | `moltenveins-neoforge-0.8.8-mc26.1-26.1.1-26.1.2.jar` |
| 26.2 | `moltenveins-0.8.8-mc26.2.jar` | `moltenveins-neoforge-0.8.8-mc26.2.jar` |
| 26.3 | `moltenveins-0.8.8-mc26.3.jar` | `moltenveins-neoforge-0.8.8-mc26.3.jar` |
| 26.4 / 26.4.1 | `moltenveins-0.8.8-mc26.4.jar` | `moltenveins-neoforge-0.8.8-mc26.4.jar` |

Grab the one matching your version and your loader, drop it in `mods`, done.

**Fabric:** Fabric Loader plus Fabric API. You need Loader `0.20.1` or newer on 26.4 and 26.4.1.
**NeoForge:** the matching NeoForge version. `26.3.0.76` or newer on 26.3, `26.4.0.31-beta` or
newer on 26.4, and any 26.4.1 build on 26.4.1.
**Java:** 21 for the 1.21.x jars, 25 for the 26.x jars.

Your config carries straight over and no settings changed this release.

---

Found something broken? Come tell me, I'd genuinely rather know.

[![Discord](https://img.shields.io/badge/Discord-Join%20the%20Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZPXPEXdQQ9)
