package com.moltenveins.mixin;

import com.moltenveins.AutoSmelter;
import com.moltenveins.ModMineCompat;
import com.moltenveins.MoltenVeinsConfig;
import com.moltenveins.OreSmeltingRegistry;
import com.moltenveins.VeinMiner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public class BlockMixin {
    
    @Inject(
        method = "playerDestroy",
        at = @At("HEAD"),
        cancellable = true
    )
    private void moltenveins$onPlayerDestroy(
            net.minecraft.world.level.Level world,
            Player player,
            BlockPos pos,
            BlockState state,
            net.minecraft.world.level.block.entity.BlockEntity blockEntity,
            ItemStack tool,
            CallbackInfo ci
    ) {
        Block block = state.getBlock();
        
        if (world.isClientSide() || player.isCreative()) {
            return;
        }
        
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }

        MoltenVeinsConfig config = com.moltenveins.PlayerSettings.forPlayer(player.getUUID());
        MoltenVeinsConfig.beginActive(config);
        try {
            moltenveins$handle(serverLevel, player, pos, state, block, tool, blockEntity, config, ci);
        } finally {
            MoltenVeinsConfig.endActive();
        }
    }

    private void moltenveins$handle(
            ServerLevel serverLevel,
            Player player,
            BlockPos pos,
            BlockState state,
            Block block,
            ItemStack tool,
            net.minecraft.world.level.block.entity.BlockEntity blockEntity,
            MoltenVeinsConfig config,
            CallbackInfo ci
    ) {
        
        boolean hasSilkTouch = EnchantmentHelper.getItemEnchantmentLevel(
            serverLevel.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH),
            tool
        ) > 0;
        
        if (hasSilkTouch) {
            if (config.magnetModeEnabled && OreSmeltingRegistry.isVeinMineable(block)) {
                ci.cancel();
                player.awardStat(Stats.BLOCK_MINED.get(block));
                player.causeFoodExhaustion(0.005F);
                dropWithMagnet(serverLevel, pos, state, player, tool, blockEntity);
                if (OreSmeltingRegistry.isModdedOre(block)) {
                    ModMineCompat.fireBlockMined(serverLevel, player, pos, state, tool);
                }
            }
            return;
        }
        
        boolean shouldAutoSmelt = config.autoSmeltEnabled && OreSmeltingRegistry.isSmeltableOre(block);
        
        boolean shouldAutoSmeltModded = config.autoSmeltEnabled && config.autoSmeltModdedOres
                && OreSmeltingRegistry.isModdedOre(block);
        
        boolean shouldMagnet = config.magnetModeEnabled && OreSmeltingRegistry.isVeinMineable(block);
        
        if (!shouldAutoSmelt && !shouldAutoSmeltModded && !shouldMagnet) {
            return;
        }
        
        ci.cancel();
        
        player.awardStat(Stats.BLOCK_MINED.get(block));
        player.causeFoodExhaustion(0.005F);
        
        if (shouldAutoSmelt) {
            int made = AutoSmelter.dropSmeltedOre(serverLevel, pos, state, player, tool);
            VeinMiner.awardAutoSmeltXp(serverLevel, pos, block, made);
        } else if (shouldAutoSmeltModded) {
            int xp = AutoSmelter.dropSmeltedModdedOre(serverLevel, pos, state, player, tool);
            VeinMiner.awardSmeltXp(serverLevel, pos, xp);
        } else if (shouldMagnet) {
            dropWithMagnet(serverLevel, pos, state, player, tool, blockEntity);
            VeinMiner.awardMinedOreXp(serverLevel, pos, block);
        }

        if (OreSmeltingRegistry.isModdedOre(block)) {
            ModMineCompat.fireBlockMined(serverLevel, player, pos, state, tool);
        }
    }
    
    private void dropWithMagnet(ServerLevel world, BlockPos pos, BlockState state, Player player, ItemStack tool,
                                net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        var builder = new net.minecraft.world.level.storage.loot.LootParams.Builder(world)
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos))
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, tool)
            .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
            .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, blockEntity);
        
        for (ItemStack drop : state.getDrops(builder)) {
            if (!player.getInventory().add(drop)) {
                Block.popResource(world, pos, drop);
            }
        }
    }
}
