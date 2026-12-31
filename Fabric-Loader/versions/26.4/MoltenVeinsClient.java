package com.moltenveins;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MoltenVeinsClient implements ClientModInitializer {

    private static KeyMapping veinMineKey;
    private static KeyMapping configKey;
    private static KeyMapping cycleModeKey;
    private static KeyMapping scrollModifierKey;

    private static boolean lastSentPressed = false;
    private static int lastSentMode = -1;

    @Override
    public void onInitializeClient() {
        MoltenVeins.LOGGER.info("Molten Veins client loaded");

        MoltenVeinsConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("moltenveins", "main")
        );

        veinMineKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.moltenveins.veinmine",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_LALT,
            category
        ));

        configKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.moltenveins.config",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_Z,
            category
        ));

        cycleModeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.moltenveins.cyclemode",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_V,
            category
        ));

        scrollModifierKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.moltenveins.scrollmodifier",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            category
        ));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            lastSentPressed = false;
            lastSentMode = -1;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            lastSentPressed = false;
            lastSentMode = -1;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (configKey.consumeClick() && client.gui.screen() == null) {
                client.gui.setScreen(new MoltenVeinsConfigScreen(null));
            }

            while (cycleModeKey.consumeClick()) {
                cycleMode(1);
            }

            if (client.player == null || client.getConnection() == null) return;
            if (!ClientPlayNetworking.canSend(VeinMineKeyPayload.TYPE)) return;

            boolean isPressed = veinMineKey.isDown();
            int modeOrdinal = MoltenVeinsConfig.get().miningMode;

            boolean firstSend = lastSentMode < 0;
            boolean sendConfig = MoltenVeinsConfig.consumeDirtyForSync() || firstSend;

            if (isPressed != lastSentPressed || modeOrdinal != lastSentMode || sendConfig) {
                lastSentPressed = isPressed;
                lastSentMode = modeOrdinal;
                try {
                    ClientPlayNetworking.send(new VeinMineKeyPayload(
                        isPressed, modeOrdinal, sendConfig ? MoltenVeinsConfig.toJson() : ""));
                } catch (Exception e) {
                    if (sendConfig) {
                        MoltenVeinsConfig.markDirtyForSync();
                    }
                    lastSentMode = -1;
                }
            }
        });
    }

    public static boolean isVeinMineKeyPressed() {
        return veinMineKey != null && veinMineKey.isDown();
    }

    public static boolean isActivationKeyHeld() {
        return veinMineKey != null && veinMineKey.isDown();
    }

    public static boolean isScrollCycleActive() {
        if (scrollModifierKey == null) {
            return false;
        }
        if (!MoltenVeinsConfig.get().scrollCycleEnabled) {
            return false;
        }
        return scrollModifierKey.isDown();
    }

    public static void cycleMode(int dir) {
        MoltenVeinsConfig config = MoltenVeinsConfig.get();
        MiningMode current = MiningMode.byOrdinal(config.miningMode);
        MiningMode next = dir >= 0 ? current.next() : current.prev();
        config.miningMode = next.ordinal();
        MoltenVeinsConfig.save();
        showModeMessage(next);
    }

    private static void showModeMessage(MiningMode mode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendOverlayMessage(Component.literal("Mining Mode: " + mode.displayName));
        }
    }
}
