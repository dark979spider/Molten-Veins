package com.moltenveins;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerSettings {

    private static final Map<UUID, MoltenVeinsConfig> BY_PLAYER = new ConcurrentHashMap<>();

    private PlayerSettings() {
    }

    public static void accept(UUID playerId, String json) {
        if (playerId == null || json == null || json.isEmpty()) {
            return;
        }
        MoltenVeinsConfig incoming = MoltenVeinsConfig.fromJson(json);
        if (incoming == null) {
            return;
        }
        incoming.clampTo(MoltenVeinsConfig.get());
        BY_PLAYER.put(playerId, incoming);
    }

    public static MoltenVeinsConfig forPlayer(UUID playerId) {
        if (playerId == null) {
            return MoltenVeinsConfig.get();
        }
        MoltenVeinsConfig config = BY_PLAYER.get(playerId);
        return config != null ? config : MoltenVeinsConfig.get();
    }

    public static void remove(UUID playerId) {
        BY_PLAYER.remove(playerId);
    }
}
