# Molten Veins 0.8.7

Minecraft 26.4 is here, on Fabric and NeoForge both. I also fixed a batch of smaller bugs, most
of them in the stuff that came out in the last two updates.

**Minecraft:** 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4
**Loaders:** Fabric and NeoForge

---

## Minecraft 26.4

Both loaders. Everything works the same as on 26.3, so you won't notice any difference.

Under the hood, 26.4 changed how menus get drawn and how blocks hand out their XP when they
break, so the settings screen and the modded ore XP needed a little rework. The parts of the
game the mod hooks into for mining and scrolling didn't change at all.

**On NeoForge you'll want `26.4.0.31-beta` or newer.** NeoForge only has betas for 26.4 so far.
I went through everything Molten Veins needs from NeoForge in that beta and it's all there, and
the title screen crash from the early 26.3 betas doesn't happen here. Newer 26.4 betas, and the
stable release when it lands, will load it too.

---

## Fixes

**Tunnel mode dug the wrong rows when you stood on anything shorter than a full block.** Standing
on a slab, soul sand, a dirt path, farmland or a carpet confused the mod about which row your feet
were in. Mining at eye level left the floor row standing so you couldn't walk in, and mining at
your feet dug a hole in the floor instead. It now works out your feet properly, so tunnels line
up no matter what you're standing on.

**Clicking "Scroll down for more" toggled whatever was underneath.** That strip at the bottom of
the settings screen looks like something you can click, and clicking it would quietly flip the
block toggle hidden under it. On a 1080p screen that was usually Ancient Debris. Clicks on the
strip now do nothing.

**The last ore lost its Fortune when your pickaxe broke on it.** If your pickaxe broke on the very
block you were mining, that block's auto-smelt forgot about Fortune and gave you one ingot instead
of up to four. It now uses the pickaxe you actually broke it with.

**Nether gold ore got the XP Bonus on top of its mining XP.** Nether gold ore isn't really smelted,
since gold nuggets go in and gold nuggets come out, but it was still getting the 1-4x XP Bonus.
That meant up to 4 XP a block instead of vanilla's 0 or 1. It pays the normal amount now.

**Tunnels and layers left vines and roots behind.** The option that spares torches and rails also
spared vines, glow lichen, sculk veins, hanging roots and thin snow, since none of them have a
hitbox. Nobody puts those there on purpose, so they get cleared again now. Torches, rails,
redstone, ladders, lanterns, flowers and crops are still spared.

**Mixed ore veins could come out short.** If you'd switched off or blocked one version of an ore,
say deepslate iron, a mixed vein still counted those blocks toward your Mining Limit before
skipping them. So you got fewer blocks than you asked for. They're left out from the start now.

**Your settings now get resent every time you join a server.** Before, they were only sent again
after a full disconnect. On server networks that move you between servers without disconnecting
you, the new server could end up not knowing your settings and use its own instead.

---

## Which jar do I want

| Minecraft | Fabric | NeoForge |
|-----------|--------|----------|
| 1.21.8 | `moltenveins-0.8.7-mc1.21.8.jar` | `moltenveins-neoforge-0.8.7-mc1.21.8.jar` |
| 1.21.9 | `moltenveins-0.8.7-mc1.21.9.jar` | `moltenveins-neoforge-0.8.7-mc1.21.9.jar` |
| 1.21.10 | `moltenveins-0.8.7-mc1.21.10.jar` | `moltenveins-neoforge-0.8.7-mc1.21.10.jar` |
| 1.21.11 | `moltenveins-0.8.7-mc1.21.11.jar` | `moltenveins-neoforge-0.8.7-mc1.21.11.jar` |
| 26.1 / 26.1.1 / 26.1.2 | `moltenveins-0.8.7-mc26.1-26.1.1-26.1.2.jar` | `moltenveins-neoforge-0.8.7-mc26.1-26.1.1-26.1.2.jar` |
| 26.2 | `moltenveins-0.8.7-mc26.2.jar` | `moltenveins-neoforge-0.8.7-mc26.2.jar` |
| 26.3 | `moltenveins-0.8.7-mc26.3.jar` | `moltenveins-neoforge-0.8.7-mc26.3.jar` |
| 26.4 | `moltenveins-0.8.7-mc26.4.jar` | `moltenveins-neoforge-0.8.7-mc26.4.jar` |

Grab the one matching your version and your loader, drop it in `mods`, done.

**Fabric:** Fabric Loader plus Fabric API. You need Loader `0.20.1` or newer on 26.4.
**NeoForge:** the matching NeoForge version. `26.3.0.76` or newer on 26.3, and `26.4.0.31-beta`
or newer on 26.4.
**Java:** 21 for the 1.21.x jars, 25 for the 26.x jars.

Your config carries straight over and no settings changed this release.

---

Found something broken? Come tell me, I'd genuinely rather know.

[![Discord](https://img.shields.io/badge/Discord-Join%20the%20Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZPXPEXdQQ9)
