package com.moltenveins;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class OreSmeltingRegistry {
    
    private static final Map<Block, Item> ORE_TO_SMELTED = new HashMap<>();
    
    private static final Map<Item, Item> RAW_TO_INGOT = new HashMap<>();
    
    private static final Set<Block> VEIN_MINEABLE_ORES = new HashSet<>();

    public static final TagKey<Block> COMMON_ORES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    
    static {
        registerOre(Blocks.IRON_ORE, Items.IRON_INGOT);
        registerOre(Blocks.DEEPSLATE_IRON_ORE, Items.IRON_INGOT);
        registerRawOre(Items.RAW_IRON, Items.IRON_INGOT);
        
        registerOre(Blocks.GOLD_ORE, Items.GOLD_INGOT);
        registerOre(Blocks.DEEPSLATE_GOLD_ORE, Items.GOLD_INGOT);
        registerOre(Blocks.NETHER_GOLD_ORE, Items.GOLD_NUGGET);
        registerRawOre(Items.RAW_GOLD, Items.GOLD_INGOT);
        
        registerOre(Blocks.COPPER_ORE, Items.COPPER_INGOT);
        registerOre(Blocks.DEEPSLATE_COPPER_ORE, Items.COPPER_INGOT);
        registerRawOre(Items.RAW_COPPER, Items.COPPER_INGOT);
        
        registerOre(Blocks.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP);
        
        registerVeinMineableOnly(Blocks.COAL_ORE);
        registerVeinMineableOnly(Blocks.DEEPSLATE_COAL_ORE);
        registerVeinMineableOnly(Blocks.DIAMOND_ORE);
        registerVeinMineableOnly(Blocks.DEEPSLATE_DIAMOND_ORE);
        registerVeinMineableOnly(Blocks.EMERALD_ORE);
        registerVeinMineableOnly(Blocks.DEEPSLATE_EMERALD_ORE);
        registerVeinMineableOnly(Blocks.LAPIS_ORE);
        registerVeinMineableOnly(Blocks.DEEPSLATE_LAPIS_ORE);
        registerVeinMineableOnly(Blocks.REDSTONE_ORE);
        registerVeinMineableOnly(Blocks.DEEPSLATE_REDSTONE_ORE);
        registerVeinMineableOnly(Blocks.NETHER_QUARTZ_ORE);
        
        registerVeinMineableOnly(Blocks.HAY_BLOCK);
        
        registerOre(Blocks.CLAY, Items.BRICK);
        
        registerVeinMineableOnly(Blocks.OBSIDIAN);
        registerVeinMineableOnly(Blocks.CRYING_OBSIDIAN);
    }
    
    private static void registerOre(Block ore, Item smeltedResult) {
        ORE_TO_SMELTED.put(ore, smeltedResult);
        VEIN_MINEABLE_ORES.add(ore);
    }
    
    private static void registerRawOre(Item rawOre, Item ingot) {
        RAW_TO_INGOT.put(rawOre, ingot);
    }
    
    private static void registerVeinMineableOnly(Block ore) {
        VEIN_MINEABLE_ORES.add(ore);
    }
    
    public static Item getSmeltedItem(Block ore) {
        return ORE_TO_SMELTED.get(ore);
    }
    
    public static Item getIngotFromRaw(Item rawOre) {
        return RAW_TO_INGOT.get(rawOre);
    }
    
    public static boolean isSmeltableOre(Block block) {
        if (!ORE_TO_SMELTED.containsKey(block)) {
            return false;
        }
        if (isBlockedById(block)) {
            return false;
        }
        if (block == Blocks.CLAY) {
            return MoltenVeinsConfig.active().autoSmeltClay;
        }
        return true;
    }
    
    public static boolean isRawOre(Item item) {
        return RAW_TO_INGOT.containsKey(item);
    }
    
    public static boolean isModdedOre(Block block) {
        if (VEIN_MINEABLE_ORES.contains(block)) {
            return false;
        }
        if (isBlockedById(block)) {
            return false;
        }
        String id = block.getDescriptionId();

        if (id.startsWith("block.minecraft.")) {
            return false;
        }
        if (isAllowedById(block)) {
            return true;
        }

        try {
            if (block.builtInRegistryHolder().is(COMMON_ORES)) {
                return true;
            }
        } catch (Throwable ignored) {
        }

        return id.endsWith("_ore") || id.endsWith("_ores");
    }

    public static boolean isManagedBlock(Block block) {
        return VEIN_MINEABLE_ORES.contains(block) || isModdedOre(block);
    }

    public static boolean isVeinMineable(Block block) {
        MoltenVeinsConfig config = MoltenVeinsConfig.active();

        if (isBlockedById(block)) {
            return false;
        }

        if (VEIN_MINEABLE_ORES.contains(block)) {
            if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) {
                return config.veinMineCoal;
            }
            if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
                return config.veinMineDiamond;
            }
            if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
                return config.veinMineEmerald;
            }
            if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) {
                return config.veinMineIron;
            }
            if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) {
                return config.veinMineGold;
            }
            if (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE) {
                return config.veinMineCopper;
            }
            if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) {
                return config.veinMineLapis;
            }
            if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) {
                return config.veinMineRedstone;
            }
            if (block == Blocks.NETHER_QUARTZ_ORE) {
                return config.veinMineQuartz;
            }
            if (block == Blocks.ANCIENT_DEBRIS) {
                return config.veinMineAncientDebris;
            }
            if (block == Blocks.HAY_BLOCK) {
                return config.veinMineHayBale;
            }
            if (block == Blocks.CLAY) {
                return config.veinMineClay;
            }
            if (block == Blocks.OBSIDIAN) {
                return config.veinMineObsidian;
            }
            if (block == Blocks.CRYING_OBSIDIAN) {
                return config.veinMineCryingObsidian;
            }
            return true;
        }

        if (isAllowedById(block)) {
            return true;
        }

        if (config.veinMineModdedOres && isModdedOre(block)) {
            return true;
        }

        return false;
    }

    private static List<String> cachedExtraSource;
    private static Set<String> cachedExtraKeys = Collections.emptySet();
    private static List<String> cachedBlockedSource;
    private static Set<String> cachedBlockedKeys = Collections.emptySet();

    private static String toDescriptionKey(String rawId) {
        if (rawId == null) {
            return null;
        }
        String id = rawId.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty() || id.startsWith("#")) {
            return null;
        }
        int colon = id.indexOf(':');
        String namespace = colon < 0 ? "minecraft" : id.substring(0, colon);
        String path = colon < 0 ? id : id.substring(colon + 1);
        if (namespace.isEmpty() || path.isEmpty()) {
            return null;
        }
        return "block." + namespace + "." + path.replace('/', '.');
    }

    private static Set<String> toKeySet(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> keys = new HashSet<>();
        for (String id : ids) {
            String key = toDescriptionKey(id);
            if (key != null) {
                keys.add(key);
            }
        }
        return keys;
    }

    private static synchronized Set<String> extraKeys() {
        List<String> source = MoltenVeinsConfig.active().extraBlocks;
        if (source != cachedExtraSource) {
            cachedExtraSource = source;
            cachedExtraKeys = toKeySet(source);
        }
        return cachedExtraKeys;
    }

    private static synchronized Set<String> blockedKeys() {
        List<String> source = MoltenVeinsConfig.active().blockedBlocks;
        if (source != cachedBlockedSource) {
            cachedBlockedSource = source;
            cachedBlockedKeys = toKeySet(source);
        }
        return cachedBlockedKeys;
    }

    public static boolean isBlockedById(Block block) {
        Set<String> keys = blockedKeys();
        return !keys.isEmpty() && keys.contains(block.getDescriptionId());
    }

    public static boolean isAllowedById(Block block) {
        Set<String> keys = extraKeys();
        return !keys.isEmpty() && keys.contains(block.getDescriptionId());
    }
}
