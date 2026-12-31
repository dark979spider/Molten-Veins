package com.moltenveins;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VeinMineKeyTracker {

    private static final Map<UUID, Boolean> pressedStates = new ConcurrentHashMap<>();
    private static final Map<UUID, MiningMode> playerModes = new ConcurrentHashMap<>();

    public static void setState(UUID playerId, boolean pressed, MiningMode mode) {
        pressedStates.put(playerId, pressed);
        playerModes.put(playerId, mode);
    }

    public static boolean isActive(Player player) {
        return pressedStates.getOrDefault(player.getUUID(), false);
    }

    public static MiningMode getMode(Player player) {
        return playerModes.getOrDefault(player.getUUID(), MiningMode.VEIN);
    }

    public static void setState(UUID playerId, boolean pressed, MiningMode mode, String configJson) {
        PlayerSettings.accept(playerId, configJson);
        setState(playerId, pressed, mode);
    }

    public static void removePlayer(UUID playerId) {
        pressedStates.remove(playerId);
        playerModes.remove(playerId);
        PlayerSettings.remove(playerId);
        VeinMiner.clearPlayer(playerId);
    }
}
