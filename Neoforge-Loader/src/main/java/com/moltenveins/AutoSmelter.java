package com.moltenveins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AutoSmelter {
    
    public static int dropSmeltedOre(ServerLevel world, BlockPos pos, BlockState state, Player player, ItemStack tool) {
        Block block = state.getBlock();
        if (tool == null) {
            tool = player.getMainHandItem();
        }
        
        int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(
            world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FORTUNE),
            tool
        );
        
        int baseCount = 1;
        
        Item smeltedItem = OreSmeltingRegistry.getIngotFromRaw(getExpectedRawOre(block));
        
        if (smeltedItem != null) {
            int count = applyFortune(baseCount, fortuneLevel, world.getRandom());
            ItemStack smeltedDrop = new ItemStack(smeltedItem, count);
            spawnItemEntity(world, pos, smeltedDrop, player);
            return count;
        }
        
        Item blockSmeltResult = OreSmeltingRegistry.getSmeltedItem(block);
        if (blockSmeltResult != null) {
            int blockBaseCount = getBaseDropCount(block, world.getRandom());
            int count = (block == net.minecraft.world.level.block.Blocks.CLAY
                    || block == net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS)
                    ? blockBaseCount
                    : applyFortune(blockBaseCount, fortuneLevel, world.getRandom());
            ItemStack smeltedDrop = new ItemStack(blockSmeltResult, count);
            spawnItemEntity(world, pos, smeltedDrop, player);
            return count;
        }
        return 0;
    }
    
    public static int dropSmeltedModdedOre(ServerLevel world, BlockPos pos, BlockState state, Player player, ItemStack tool) {
        int xp = 0;
        java.util.List<ItemStack> drops = Block.getDrops(state, world, pos, null, player, tool);
        var server = world.getServer();
        if (server == null) {
            for (ItemStack drop : drops) {
                spawnItemEntity(world, pos, drop, player);
            }
            return 0;
        }
        var recipes = server.getRecipeManager();
        for (ItemStack drop : drops) {
            ItemStack smelted = smeltViaRecipe(world, recipes, drop);
            if (smelted != null) {
                spawnItemEntity(world, pos, smelted, player);
                xp += Math.max(1, recipeXp(world, recipes, drop, smelted));
            } else {
                spawnItemEntity(world, pos, drop, player);
            }
        }
        return xp;
    }

    private static ItemStack smeltViaRecipe(ServerLevel world,
                                            net.minecraft.world.item.crafting.RecipeManager recipes,
                                            ItemStack input) {
        if (input.isEmpty()) {
            return null;
        }
        net.minecraft.world.item.crafting.SingleRecipeInput recipeInput =
                new net.minecraft.world.item.crafting.SingleRecipeInput(input);

        var smelting = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, recipeInput, world);
        if (smelting.isPresent()) {
            return assembleResult(smelting.get().value(), recipeInput, world, input.getCount());
        }
        var blasting = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.BLASTING, recipeInput, world);
        if (blasting.isPresent()) {
            return assembleResult(blasting.get().value(), recipeInput, world, input.getCount());
        }
        return null;
    }

    private static int recipeXp(ServerLevel world,
                               net.minecraft.world.item.crafting.RecipeManager recipes,
                               ItemStack input, ItemStack smelted) {
        try {
            net.minecraft.world.item.crafting.SingleRecipeInput recipeInput =
                    new net.minecraft.world.item.crafting.SingleRecipeInput(input);
            var smelting = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, recipeInput, world);
            float each = smelting.isPresent()
                    ? smelting.get().value().experience()
                    : 0.0F;
            if (each <= 0.0F) {
                var blasting = recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.BLASTING, recipeInput, world);
                each = blasting.isPresent() ? blasting.get().value().experience() : 0.0F;
            }
            return (int) (each * Math.max(1, input.getCount()));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static ItemStack assembleResult(net.minecraft.world.item.crafting.AbstractCookingRecipe recipe,
                                            net.minecraft.world.item.crafting.SingleRecipeInput recipeInput,
                                            ServerLevel world, int inputCount) {
        ItemStack result = recipe.assemble(recipeInput, world.registryAccess());
        if (result.isEmpty()) {
            return null;
        }
        ItemStack out = result.copy();
        out.setCount(result.getCount() * inputCount);
        return out;
    }

    private static Item getExpectedRawOre(Block block) {
        if (block == net.minecraft.world.level.block.Blocks.IRON_ORE || 
            block == net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE) {
            return net.minecraft.world.item.Items.RAW_IRON;
        }
        if (block == net.minecraft.world.level.block.Blocks.GOLD_ORE || 
            block == net.minecraft.world.level.block.Blocks.DEEPSLATE_GOLD_ORE) {
            return net.minecraft.world.item.Items.RAW_GOLD;
        }
        return null;
    }
    
    private static int getBaseDropCount(Block block, RandomSource random) {
        if (block == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) {
            return 2 + random.nextInt(5);
        }
        if (block == net.minecraft.world.level.block.Blocks.COPPER_ORE ||
            block == net.minecraft.world.level.block.Blocks.DEEPSLATE_COPPER_ORE) {
            return 2 + random.nextInt(4);
        }
        if (block == net.minecraft.world.level.block.Blocks.CLAY) {
            return 4;
        }
        return 1;
    }
    
    private static int applyFortune(int baseCount, int fortuneLevel, RandomSource random) {
        if (fortuneLevel <= 0) {
            return baseCount;
        }
        
        int multiplier = 1 + random.nextInt(fortuneLevel + 1);
        return baseCount * multiplier;
    }
    
    public static void spawnItemEntity(ServerLevel world, BlockPos pos, ItemStack stack, Player player) {
        if (stack.isEmpty()) {
            return;
        }
        int max = stack.getMaxStackSize();
        if (stack.getCount() > max) {
            ItemStack rest = stack.copy();
            while (rest.getCount() > max) {
                spawnItemEntity(world, pos, rest.split(max), player);
            }
            stack = rest;
        }
        
        if (MoltenVeinsConfig.active().magnetModeEnabled && player != null) {
            if (!player.getInventory().add(stack)) {
                dropItemEntity(world, pos, stack);
            }
            return;
        }
        
        dropItemEntity(world, pos, stack);
    }
    
    private static void dropItemEntity(ServerLevel world, BlockPos pos, ItemStack stack) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        
        ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
        itemEntity.setDefaultPickUpDelay();
        world.addFreshEntity(itemEntity);
    }
}
