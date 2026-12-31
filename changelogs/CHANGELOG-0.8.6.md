# Molten Veins 0.8.6

A fix release. The big one is for NeoForge: if you had Molten Veins installed, you couldn't join
any server that didn't also have it. That's fixed, along with a settings screen that didn't fit
on smaller windows.

**Minecraft:** 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3
**Loaders:** Fabric and NeoForge

---

## Fixes

**On NeoForge, you couldn't join servers that didn't have Molten Veins.** NeoForge checks that
both sides of a connection have the same mods talking to each other, and Molten Veins told it
that it absolutely had to be on both sides. So with the mod installed, you got turned away from
vanilla servers, Paper servers, Fabric servers, and any NeoForge server without the mod. It
worked the other way round too: a NeoForge server running Molten Veins kicked every player who
didn't have it.

Now it's happy either way. You can keep it installed and join any server you like. Vein mining
only kicks in on servers that have the mod, since the server is the one that does the mining. A
server running it can also have players without it join, and auto-smelt still works for them.

Fabric never had this problem.

**The settings screen didn't fit on smaller windows.** The main settings page is fairly tall, and
at the default GUI scale on a 1080p screen, or in a normal sized window, the bottom of it ran
off the bottom of the screen. That left the last row of block toggles and the Done button where
you couldn't click them. Now, if the screen is too short, you can scroll it with the mouse wheel,
and a little "Scroll down for more" strip at the bottom shows there's more below.

**The Fabric 1.21.x jars loaded on the wrong Minecraft version.** Each of the 1.21.8, 1.21.9,
1.21.10 and 1.21.11 Fabric jars said it would run on any 1.21 version from 1.21.8 up. So if you
grabbed the wrong one, Fabric loaded it anyway and the game could crash. Each jar is now locked
to its own version, so you get a clear "wrong version" message instead. If you download through
Modrinth or a launcher you always got the right one, so this only affected people picking jars
by hand.

---

## Which jar do I want

| Minecraft | Fabric | NeoForge |
|-----------|--------|----------|
| 1.21.8 | `moltenveins-0.8.6-mc1.21.8.jar` | `moltenveins-neoforge-0.8.6-mc1.21.8.jar` |
| 1.21.9 | `moltenveins-0.8.6-mc1.21.9.jar` | `moltenveins-neoforge-0.8.6-mc1.21.9.jar` |
| 1.21.10 | `moltenveins-0.8.6-mc1.21.10.jar` | `moltenveins-neoforge-0.8.6-mc1.21.10.jar` |
| 1.21.11 | `moltenveins-0.8.6-mc1.21.11.jar` | `moltenveins-neoforge-0.8.6-mc1.21.11.jar` |
| 26.1 / 26.1.1 / 26.1.2 | `moltenveins-0.8.6-mc26.1-26.1.1-26.1.2.jar` | `moltenveins-neoforge-0.8.6-mc26.1-26.1.1-26.1.2.jar` |
| 26.2 | `moltenveins-0.8.6-mc26.2.jar` | `moltenveins-neoforge-0.8.6-mc26.2.jar` |
| 26.3 | `moltenveins-0.8.6-mc26.3.jar` | `moltenveins-neoforge-0.8.6-mc26.3.jar` |

Grab the one matching your version and your loader, drop it in `mods`, done.

**Fabric:** Fabric Loader plus Fabric API. **NeoForge:** the matching NeoForge version, and
`26.3.0.76` or newer if you are on 26.3.
**Java:** 21 for the 1.21.x jars, 25 for the 26.x jars.

Your config carries straight over and no settings changed this release.

---

Found something broken? Come tell me, I'd genuinely rather know.

[![Discord](https://img.shields.io/badge/Discord-Join%20the%20Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZPXPEXdQQ9)
