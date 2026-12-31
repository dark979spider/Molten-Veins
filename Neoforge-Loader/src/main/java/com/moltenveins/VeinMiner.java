package com.moltenveins;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VeinMiner {

    private static final int[][] DIRECTIONS = {
        {1, 0, 0}, {-1, 0, 0},
        {0, 1, 0}, {0, -1, 0},
        {0, 0, 1}, {0, 0, -1},
        {1, 0, 1}, {1, 0, -1}, {-1, 0, 1}, {-1, 0, -1},
        {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1},
        {1, 1, 1}, {1, 1, -1}, {-1, 1, 1}, {-1, 1, -1},
        {1, -1, 0}, {-1, -1, 0}, {0, -1, 1}, {0, -1, -1},
        {1, -1, 1}, {1, -1, -1}, {-1, -1, 1}, {-1, -1, -1}
    };

    private static final ConcurrentHashMap<UUID, Set<BlockPos>> processingBlocksByPlayer = new ConcurrentHashMap<>();

    public static void handleVeinMine(Level world, Player player, BlockPos pos, BlockState state) {
        MoltenVeinsConfig config = PlayerSettings.forPlayer(player.getUUID());
        MoltenVeinsConfig.beginActive(config);
        try {
            handleVeinMineInner(world, player, pos, state, config);
        } finally {
            MoltenVeinsConfig.endActive();
        }
    }

    private static void handleVeinMineInner(Level world, Player player, BlockPos pos, BlockState state,
                                            MoltenVeinsConfig config) {
        if (!config.veinMineEnabled) {
            return;
        }

        if (!VeinMineKeyTracker.isActive(player)) {
            return;
        }

        MiningMode mode = VeinMineKeyTracker.getMode(player);
        Block block = state.getBlock();

        if (mode == MiningMode.VEIN && !OreSmeltingRegistry.isVeinMineable(block)) {
            return;
        }

        if (mode != MiningMode.VEIN && state.getDestroySpeed(world, pos) < 0) {
            return;
        }

        if (!player.mayBuild()) {
            return;
        }

        UUID playerId = player.getUUID();

        Set<BlockPos> inProgress = processingBlocksByPlayer.get(playerId);
        if (inProgress != null && inProgress.contains(pos)) {
            return;
        }

        Set<BlockPos> targets = switch (mode) {
            case VEIN -> findConnectedBlocks(world, pos, block, config.maxVeinSize, config.mixedOreVeins);
            case EXCAVATE -> findConnectedBlocks(world, pos, block, config.maxVeinSize, config.mixedOreVeins);
            case TUNNEL -> computeTunnel(world, player, pos, config);
            case HAMMER -> computeHammer(world, player, pos);
            case LAYER -> computeLayer(pos, config);
        };

        targets.remove(pos);

        capTargets(targets, config.maxVeinSize);

        if (targets.isEmpty()) {
            return;
        }

        Set<BlockPos> processingBlocks = processingBlocksByPlayer.computeIfAbsent(playerId, k -> new HashSet<>());
        processingBlocks.addAll(targets);

        int totalXp = 0;
        int miningXp = 0;

        try {
            ItemStack tool = player.getMainHandItem();
            ServerLevel serverLevel = (ServerLevel) world;

            boolean hasSilkTouch = EnchantmentHelper.getItemEnchantmentLevel(
                serverLevel.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SILK_TOUCH),
                tool
            ) > 0;

            for (BlockPos targetPos : targets) {
                BlockState targetState = world.getBlockState(targetPos);

                if (!canBreakTarget(world, player, targetPos, targetState, mode)) {
                    continue;
                }

                Block targetBlock = targetState.getBlock();

                if (config.protectToolEnabled && !player.isCreative() && isToolLow(tool, config)) {
                    break;
                }

                if (!player.isCreative() && !tool.isEmpty()
                        && targetState.getDestroySpeed(world, targetPos) != 0.0F) {
                    tool.hurtAndBreak(1, player, player.getEquipmentSlotForItem(tool));
                    if (tool.isEmpty()) {
                        break;
                    }
                }

                BlockEntity targetBe = targetState.hasBlockEntity() ? world.getBlockEntity(targetPos) : null;

                world.destroyBlock(targetPos, false);
                player.awardStat(Stats.BLOCK_MINED.get(targetBlock));
                player.causeFoodExhaustion(0.005F);

                boolean shouldAutoSmelt = config.autoSmeltEnabled
                        && OreSmeltingRegistry.isSmeltableOre(targetBlock)
                        && !hasSilkTouch;
                boolean shouldAutoSmeltModded = config.autoSmeltEnabled
                        && config.autoSmeltModdedOres
                        && !hasSilkTouch
                        && OreSmeltingRegistry.isModdedOre(targetBlock);

                if (hasSilkTouch) {
                    if (config.magnetModeEnabled) {
                        dropResourcesWithMagnet(targetState, serverLevel, targetPos, player, tool, targetBe);
                    } else {
                        dropResourcesNoMagnet(targetState, serverLevel, targetPos, player, tool, targetBe);
                    }
                } else if (shouldAutoSmelt) {
                    int made = AutoSmelter.dropSmeltedOre(serverLevel, targetPos, targetState, player, tool);
                    if (targetBlock == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) {
                        miningXp += getMinedOreXp(targetBlock, serverLevel.getRandom());
                    } else {
                        totalXp += smeltXp(targetBlock, made, serverLevel.getRandom());
                    }
                } else if (shouldAutoSmeltModded) {
                    totalXp += AutoSmelter.dropSmeltedModdedOre(serverLevel, targetPos, targetState, player, tool);
                } else {
                    if (config.magnetModeEnabled) {
                        dropResourcesWithMagnet(targetState, serverLevel, targetPos, player, tool, targetBe);
                    } else {
                        dropResourcesNoMagnet(targetState, serverLevel, targetPos, player, tool, targetBe);
                    }
                    miningXp += getMinedOreXp(targetBlock, serverLevel.getRandom());
                }

                if (OreSmeltingRegistry.isModdedOre(targetBlock)) {
                    ModMineCompat.dropBlockXp(serverLevel, targetPos, targetState, tool, player);
                    ModMineCompat.fireBlockMined(serverLevel, player, targetPos, targetState, tool);
                }
            }

            if (totalXp > 0) {
                if (config.xpMultiplierEnabled) {
                    totalXp *= 1 + serverLevel.getRandom().nextInt(4);
                }
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), totalXp);
            }

            if (miningXp > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), miningXp);
            }

        } finally {
            processingBlocks.removeAll(targets);
            if (processingBlocks.isEmpty()) {
                processingBlocksByPlayer.remove(playerId);
            }
        }
    }

    private static boolean canBreakTarget(Level world, Player player, BlockPos pos, BlockState state, MiningMode mode) {
        if (state.isAir() || state.getDestroySpeed(world, pos) < 0) {
            return false;
        }

        if (state.liquid() || state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) {
            return false;
        }

        if (state.requiresCorrectToolForDrops() && !player.getMainHandItem().isCorrectToolForDrops(state)) {
            return false;
        }

        if (!world.mayInteract(player, pos)) {
            return false;
        }

        Block block = state.getBlock();

        if (OreSmeltingRegistry.isBlockedById(block)) {
            return false;
        }

        if (OreSmeltingRegistry.isManagedBlock(block) && !OreSmeltingRegistry.isVeinMineable(block)) {
            return false;
        }

        if (mode != MiningMode.VEIN && mode != MiningMode.EXCAVATE && state.hasBlockEntity()) {
            return false;
        }

        if (mode != MiningMode.VEIN && mode != MiningMode.EXCAVATE
                && MoltenVeinsConfig.active().protectPlacedBlocks
                && isWalkThroughOrFixture(world, pos, state)) {
            return false;
        }

        return true;
    }

    private static boolean isWalkThroughOrFixture(Level world, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof net.minecraft.world.level.block.LadderBlock
                || block instanceof net.minecraft.world.level.block.LanternBlock
                || block instanceof net.minecraft.world.level.block.BaseRailBlock) {
            return true;
        }
        if (block instanceof net.minecraft.world.level.block.VineBlock
                || block instanceof net.minecraft.world.level.block.MultifaceBlock
                || block instanceof net.minecraft.world.level.block.HangingRootsBlock
                || block instanceof net.minecraft.world.level.block.SnowLayerBlock) {
            return false;
        }
        return state.getCollisionShape(world, pos).isEmpty();
    }

    private static boolean isToolLow(ItemStack tool, MoltenVeinsConfig config) {
        if (tool.isEmpty() || !tool.isDamageableItem()) {
            return false;
        }
        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        return remaining <= Math.max(1, config.toolDurabilityReserve);
    }

    private static void capTargets(Set<BlockPos> targets, int maxTotal) {
        int limit = Math.max(0, maxTotal - 1);
        if (targets.size() <= limit) {
            return;
        }
        Iterator<BlockPos> it = targets.iterator();
        int kept = 0;
        while (it.hasNext()) {
            it.next();
            if (kept >= limit) {
                it.remove();
            } else {
                kept++;
            }
        }
    }

    public static void clearPlayer(UUID playerId) {
        processingBlocksByPlayer.remove(playerId);
    }

    private static Set<BlockPos> findConnectedBlocks(Level world, BlockPos startPos, Block targetBlock, int maxSize,
                                                     boolean mixVariants) {
        String family = mixVariants && OreSmeltingRegistry.isManagedBlock(targetBlock) ? oreFamily(targetBlock) : null;
        Set<BlockPos> visited = new LinkedHashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        queue.add(startPos);
        visited.add(startPos);

        while (!queue.isEmpty() && visited.size() < maxSize) {
            BlockPos current = queue.poll();

            for (int[] dir : DIRECTIONS) {
                if (visited.size() >= maxSize) {
                    break;
                }
                BlockPos neighbor = current.offset(dir[0], dir[1], dir[2]);

                if (visited.contains(neighbor)) {
                    continue;
                }
                if (sameVein(targetBlock, family, world.getBlockState(neighbor).getBlock())) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return visited;
    }

    private static String oreFamily(Block block) {
        String id = block.getDescriptionId();
        if (!id.endsWith("_ore")) {
            return null;
        }
        int dot = id.lastIndexOf('.');
        if (dot < 0) {
            return null;
        }
        String path = id.substring(dot + 1);
        if (path.startsWith("deepslate_")) {
            path = path.substring("deepslate_".length());
        }
        return id.substring(0, dot + 1) + path;
    }

    private static boolean sameVein(Block target, String family, Block other) {
        if (other == target) {
            return true;
        }
        if (family == null) {
            return false;
        }
        return family.equals(oreFamily(other)) && OreSmeltingRegistry.isManagedBlock(other)
                && OreSmeltingRegistry.isVeinMineable(other);
    }

    private static Set<BlockPos> computeTunnel(Level world, Player player, BlockPos pos, MoltenVeinsConfig config) {
        Set<BlockPos> result = new LinkedHashSet<>();

        Direction facing = player.getDirection();
        Direction right = facing.getClockWise();

        int length = Math.max(1, config.tunnelLength);
        boolean wide = config.tunnel3x3;

        int feetY = (int) Math.floor(player.getY() + 0.5);
        int bottom = pos.getY() == feetY + 1 ? -1 : 0;

        for (int forward = 0; forward < length; forward++) {
            BlockPos center = pos.relative(facing, forward);
            if (wide) {
                for (int u = -1; u <= 1; u++) {
                    for (int v = bottom; v <= bottom + 2; v++) {
                        result.add(center.relative(right, u).above(v));
                    }
                }
            } else {
                result.add(center.above(bottom));
                result.add(center.above(bottom + 1));
            }
        }

        return result;
    }

    private static Set<BlockPos> computeHammer(Level world, Player player, BlockPos pos) {
        Set<BlockPos> result = new LinkedHashSet<>();

        Direction normal = hitFace(player, pos);
        if (normal == null) {
            normal = nearestLookDirection(player.getLookAngle());
        }

        Direction axisA;
        Direction axisB;
        if (normal.getAxis() == Direction.Axis.Y) {
            axisA = Direction.EAST;
            axisB = Direction.SOUTH;
        } else if (normal.getAxis() == Direction.Axis.X) {
            axisA = Direction.UP;
            axisB = Direction.SOUTH;
        } else {
            axisA = Direction.UP;
            axisB = Direction.EAST;
        }

        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                result.add(pos.relative(axisA, a).relative(axisB, b));
            }
        }

        return result;
    }

    private static Set<BlockPos> computeLayer(BlockPos pos, MoltenVeinsConfig config) {
        Set<BlockPos> result = new LinkedHashSet<>();
        int r = Math.max(1, config.layerRadius);
        for (int ring = 0; ring <= r; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.abs(dx) == ring || Math.abs(dz) == ring) {
                        result.add(pos.offset(dx, 0, dz));
                    }
                }
            }
        }
        return result;
    }

    private static Direction hitFace(Player player, BlockPos pos) {
        try {
            net.minecraft.world.phys.HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
            if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit
                    && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                    && blockHit.getBlockPos().equals(pos)) {
                return blockHit.getDirection();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Direction nearestLookDirection(Vec3 look) {
        double ax = Math.abs(look.x);
        double ay = Math.abs(look.y);
        double az = Math.abs(look.z);
        if (ax >= ay && ax >= az) {
            return look.x > 0 ? Direction.EAST : Direction.WEST;
        }
        if (ay >= ax && ay >= az) {
            return look.y > 0 ? Direction.UP : Direction.DOWN;
        }
        return look.z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static net.minecraft.world.level.storage.loot.LootParams.Builder lootParams(
            ServerLevel world, BlockPos pos, Player player, ItemStack tool, BlockEntity blockEntity) {
        return new net.minecraft.world.level.storage.loot.LootParams.Builder(world)
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, tool)
            .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
            .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, blockEntity);
    }

    private static void dropResourcesWithMagnet(BlockState state, ServerLevel world, BlockPos pos, Player player,
                                                ItemStack tool, BlockEntity blockEntity) {
        for (ItemStack drop : state.getDrops(lootParams(world, pos, player, tool, blockEntity))) {
            if (!player.getInventory().add(drop)) {
                Block.popResource(world, pos, drop);
            }
        }
    }

    private static void dropResourcesNoMagnet(BlockState state, ServerLevel world, BlockPos pos, Player player,
                                              ItemStack tool, BlockEntity blockEntity) {
        for (ItemStack drop : state.getDrops(lootParams(world, pos, player, tool, blockEntity))) {
            Block.popResource(world, pos, drop);
        }
    }

    public static void awardSmeltXp(ServerLevel level, BlockPos pos, int baseXp) {
        if (baseXp <= 0) {
            return;
        }
        int xp = baseXp;
        if (MoltenVeinsConfig.active().xpMultiplierEnabled) {
            xp *= 1 + level.getRandom().nextInt(4);
        }
        ExperienceOrb.award(level, Vec3.atCenterOf(pos), xp);
    }

    public static void awardAutoSmeltXp(ServerLevel level, BlockPos pos, Block block, int made) {
        if (block == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) {
            awardMinedOreXp(level, pos, block);
        } else {
            awardSmeltXp(level, pos, smeltXp(block, made, level.getRandom()));
        }
    }

    public static int smeltXp(Block block, int count, RandomSource random) {
        if (count <= 0) {
            return 0;
        }
        if (block == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) {
            return 0;
        }
        float each;
        if (block == net.minecraft.world.level.block.Blocks.IRON_ORE
                || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE
                || block == net.minecraft.world.level.block.Blocks.COPPER_ORE
                || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_COPPER_ORE) {
            each = 0.7F;
        } else if (block == net.minecraft.world.level.block.Blocks.GOLD_ORE
                || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_GOLD_ORE) {
            each = 1.0F;
        } else if (block == net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS) {
            each = 2.0F;
        } else if (block == net.minecraft.world.level.block.Blocks.CLAY) {
            each = 0.3F;
        } else {
            each = 1.0F;
        }
        float total = count * each;
        int xp = (int) total;
        float fraction = total - xp;
        if (fraction > 0.0F && random.nextFloat() < fraction) {
            xp++;
        }
        return xp;
    }

    public static void awardMinedOreXp(ServerLevel level, BlockPos pos, Block block) {
        int xp = getMinedOreXp(block, level.getRandom());
        if (xp > 0) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), xp);
        }
    }

    public static int getMinedOreXp(Block block, RandomSource random) {
        var b = block;
        if (b == net.minecraft.world.level.block.Blocks.COAL_ORE
                || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_COAL_ORE) {
            return random.nextInt(3);
        }
        if (b == net.minecraft.world.level.block.Blocks.DIAMOND_ORE
                || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_DIAMOND_ORE) {
            return 3 + random.nextInt(5);
        }
        if (b == net.minecraft.world.level.block.Blocks.EMERALD_ORE
                || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_EMERALD_ORE) {
            return 3 + random.nextInt(5);
        }
        if (b == net.minecraft.world.level.block.Blocks.LAPIS_ORE
                || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_LAPIS_ORE) {
            return 2 + random.nextInt(4);
        }
        if (b == net.minecraft.world.level.block.Blocks.REDSTONE_ORE
                || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_REDSTONE_ORE) {
            return 1 + random.nextInt(5);
        }
        if (b == net.minecraft.world.level.block.Blocks.NETHER_QUARTZ_ORE) {
            return 2 + random.nextInt(4);
        }
        if (b == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) {
            return random.nextInt(2);
        }
        return 0;
    }
}
