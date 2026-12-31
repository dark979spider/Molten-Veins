package com.moltenveins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;

public final class ModMineCompat {
    private ModMineCompat() {}

    public static void fireBlockMined(ServerLevel level, Player player, BlockPos pos, BlockState state, ItemStack tool) {
        try {
            BlockDropsEvent event = new BlockDropsEvent(level, pos, state, null, new ArrayList<>(), player, tool);
            NeoForge.EVENT_BUS.post(event);
            if (!event.isCanceled()) {
                int xp = event.getDroppedExperience();
                if (xp > 0) {
                    ExperienceOrb.award(level, Vec3.atCenterOf(pos), xp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void dropBlockXp(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool, Player player) {
    }
}
