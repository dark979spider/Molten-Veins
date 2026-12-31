package com.moltenveins;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class ModMineCompat {
    private ModMineCompat() {}

    public static void fireBlockMined(ServerLevel level, Player player, BlockPos pos, BlockState state, ItemStack tool) {
        try {
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, player, pos, state, null);
        } catch (Throwable ignored) {
        }
    }

    public static void dropBlockXp(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool, Player player) {
        try {
            state.spawnAfterBreak(level, pos, tool, true, player);
        } catch (Throwable ignored) {
        }
    }
}
