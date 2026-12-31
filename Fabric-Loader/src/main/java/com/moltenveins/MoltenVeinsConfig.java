package com.moltenveins;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class MoltenVeinsConfig {
    
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Object IO_LOCK = new Object();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("moltenveins.json");
    
    private static volatile MoltenVeinsConfig INSTANCE;
    
    public boolean autoSmeltEnabled = true;
    public boolean veinMineEnabled = true;
    public int maxVeinSize = 64;
    public boolean veinMineCoal = true;
    public boolean veinMineDiamond = true;
    public boolean veinMineEmerald = true;
    public boolean veinMineIron = true;
    public boolean veinMineGold = true;
    public boolean veinMineCopper = true;
    public boolean veinMineLapis = true;
    public boolean veinMineRedstone = true;
    public boolean veinMineQuartz = true;
    public boolean veinMineAncientDebris = true;
    public boolean veinMineHayBale = true;
    public boolean veinMineClay = true;
    public boolean veinMineObsidian = true;
    public boolean veinMineCryingObsidian = true;
    public boolean autoSmeltClay = true;
    public boolean xpMultiplierEnabled = true;
    public boolean magnetModeEnabled = true;

    public boolean veinMineModdedOres = true;
    public boolean autoSmeltModdedOres = true;

    public int miningMode = 0;
    public boolean scrollCycleEnabled = true;
    public int tunnelLength = 8;
    public boolean tunnel3x3 = false;
    public int layerRadius = 8;

    public boolean mixedOreVeins = true;
    public boolean protectPlacedBlocks = true;

    public boolean protectToolEnabled = true;
    public int toolDurabilityReserve = 5;

    public List<String> extraBlocks = new ArrayList<>();
    public List<String> blockedBlocks = new ArrayList<>();
    
    public static MoltenVeinsConfig get() {
        MoltenVeinsConfig config = INSTANCE;
        if (config == null) {
            synchronized (IO_LOCK) {
                if (INSTANCE == null) {
                    load();
                }
                config = INSTANCE;
            }
        }
        return config;
    }
    
    public static void load() {
        synchronized (IO_LOCK) {
            if (Files.exists(CONFIG_PATH)) {
                try {
                    String json = Files.readString(CONFIG_PATH);
                    MoltenVeinsConfig loaded = GSON.fromJson(json, MoltenVeinsConfig.class);
                    if (loaded == null) {
                        loaded = new MoltenVeinsConfig();
                    }
                    loaded.validate();
                    INSTANCE = loaded;
                } catch (IOException e) {
                    MoltenVeins.LOGGER.error("Failed to load config file", e);
                    INSTANCE = new MoltenVeinsConfig();
                } catch (JsonSyntaxException e) {
                    MoltenVeins.LOGGER.error("Config file is corrupted, using defaults", e);
                    INSTANCE = new MoltenVeinsConfig();
                    try {
                        Files.move(CONFIG_PATH, CONFIG_PATH.resolveSibling("moltenveins.json.broken"),
                                StandardCopyOption.REPLACE_EXISTING);
                        MoltenVeins.LOGGER.error("Your old settings were saved as moltenveins.json.broken. "
                                + "Fix the mistake in it and rename it back to moltenveins.json to get them back.");
                        writeToDisk();
                    } catch (IOException moveFailed) {
                        MoltenVeins.LOGGER.error("Couldn't move the broken config aside, so it was left untouched", moveFailed);
                    }
                } catch (RuntimeException e) {
                    MoltenVeins.LOGGER.error("Config file could not be read, using defaults", e);
                    INSTANCE = new MoltenVeinsConfig();
                }
            } else {
                INSTANCE = new MoltenVeinsConfig();
                writeToDisk();
            }
        }
    }
    
    private void validate() {
        if (maxVeinSize < 1) maxVeinSize = 1;
        if (maxVeinSize > 256) maxVeinSize = 256;

        if (miningMode < 0 || miningMode > 4) miningMode = 0;
        if (tunnelLength < 2) tunnelLength = 2;
        if (tunnelLength > 32) tunnelLength = 32;
        if (layerRadius < 1) layerRadius = 1;
        if (layerRadius > 16) layerRadius = 16;

        if (toolDurabilityReserve < 1) toolDurabilityReserve = 1;
        if (toolDurabilityReserve > 1000) toolDurabilityReserve = 1000;

        if (extraBlocks == null) extraBlocks = new ArrayList<>();
        if (blockedBlocks == null) blockedBlocks = new ArrayList<>();
    }

    private static final ThreadLocal<ArrayDeque<MoltenVeinsConfig>> ACTIVE =
            ThreadLocal.withInitial(ArrayDeque::new);

    public static MoltenVeinsConfig active() {
        MoltenVeinsConfig config = ACTIVE.get().peek();
        return config != null ? config : get();
    }

    public static void beginActive(MoltenVeinsConfig config) {
        ACTIVE.get().push(config != null ? config : get());
    }

    public static void endActive() {
        ArrayDeque<MoltenVeinsConfig> stack = ACTIVE.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            ACTIVE.remove();
        }
    }

    public void clampTo(MoltenVeinsConfig server) {
        autoSmeltEnabled      = autoSmeltEnabled      && server.autoSmeltEnabled;
        veinMineEnabled       = veinMineEnabled       && server.veinMineEnabled;
        xpMultiplierEnabled   = xpMultiplierEnabled   && server.xpMultiplierEnabled;
        magnetModeEnabled     = magnetModeEnabled     && server.magnetModeEnabled;
        autoSmeltClay         = autoSmeltClay         && server.autoSmeltClay;
        veinMineModdedOres    = veinMineModdedOres    && server.veinMineModdedOres;
        autoSmeltModdedOres   = autoSmeltModdedOres   && server.autoSmeltModdedOres;

        veinMineCoal          = veinMineCoal          && server.veinMineCoal;
        veinMineDiamond       = veinMineDiamond       && server.veinMineDiamond;
        veinMineEmerald       = veinMineEmerald       && server.veinMineEmerald;
        veinMineIron          = veinMineIron          && server.veinMineIron;
        veinMineGold          = veinMineGold          && server.veinMineGold;
        veinMineCopper        = veinMineCopper        && server.veinMineCopper;
        veinMineLapis         = veinMineLapis         && server.veinMineLapis;
        veinMineRedstone      = veinMineRedstone      && server.veinMineRedstone;
        veinMineQuartz        = veinMineQuartz        && server.veinMineQuartz;
        veinMineAncientDebris = veinMineAncientDebris && server.veinMineAncientDebris;
        veinMineHayBale       = veinMineHayBale       && server.veinMineHayBale;
        veinMineClay          = veinMineClay          && server.veinMineClay;
        veinMineObsidian      = veinMineObsidian      && server.veinMineObsidian;
        veinMineCryingObsidian = veinMineCryingObsidian && server.veinMineCryingObsidian;

        maxVeinSize  = Math.min(maxVeinSize,  server.maxVeinSize);
        tunnelLength = Math.min(tunnelLength, server.tunnelLength);
        layerRadius  = Math.min(layerRadius,  server.layerRadius);

        mixedOreVeins = mixedOreVeins && server.mixedOreVeins;

        extraBlocks = server.extraBlocks;
        blockedBlocks = server.blockedBlocks;
    }
    
    public static void save() {
        get();
        synchronized (IO_LOCK) {
            writeToDisk();
        }
        markDirtyForSync();
    }

    private static volatile boolean dirtyForSync = true;

    public static void markDirtyForSync() {
        dirtyForSync = true;
    }

    public static boolean consumeDirtyForSync() {
        boolean dirty = dirtyForSync;
        dirtyForSync = false;
        return dirty;
    }

    private static final Gson WIRE_GSON = new Gson();

    public static String toJson() {
        com.google.gson.JsonObject tree = WIRE_GSON.toJsonTree(get()).getAsJsonObject();
        tree.remove("extraBlocks");
        tree.remove("blockedBlocks");
        return WIRE_GSON.toJson(tree);
    }

    public static MoltenVeinsConfig fromJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            MoltenVeinsConfig parsed = GSON.fromJson(json, MoltenVeinsConfig.class);
            if (parsed == null) {
                return null;
            }
            parsed.validate();
            return parsed;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void writeToDisk() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Path tmp = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");
            Files.writeString(tmp, GSON.toJson(INSTANCE));
            try {
                Files.move(tmp, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            MoltenVeins.LOGGER.error("Failed to save config", e);
        }
    }
}
