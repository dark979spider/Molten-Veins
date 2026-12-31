package com.moltenveins;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class MoltenVeinsClient {

    private static final KeyMapping.Category CATEGORY =
        new KeyMapping.Category(ResourceLocation.fromNamespaceAndPath(MoltenVeins.MOD_ID, "main"));

    private static KeyMapping veinMineKey;
    private static KeyMapping configKey;
    private static KeyMapping cycleModeKey;
    private static KeyMapping scrollModifierKey;

    private static boolean lastSentPressed = false;
    private static int lastSentMode = -1;

    private MoltenVeinsClient() {
    }

    public static void init(IEventBus modEventBus) {
        MoltenVeins.LOGGER.info("Molten Veins client loaded");

        MoltenVeinsConfig.load();

        modEventBus.addListener(MoltenVeinsClient::onRegisterKeyMappings);

        NeoForge.EVENT_BUS.addListener(MoltenVeinsClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(MoltenVeinsClient::onLoggingOut); NeoForge.EVENT_BUS.addListener(MoltenVeinsClient::onLoggingIn);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        veinMineKey = new KeyMapping(
            "key.moltenveins.veinmine",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            CATEGORY
        );

        configKey = new KeyMapping(
            "key.moltenveins.config",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            CATEGORY
        );

        cycleModeKey = new KeyMapping(
            "key.moltenveins.cyclemode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            CATEGORY
        );

        scrollModifierKey = new KeyMapping(
            "key.moltenveins.scrollmodifier",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
        );

        event.register(veinMineKey);
        event.register(configKey);
        event.register(cycleModeKey);
        event.register(scrollModifierKey);
    }

    private static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        lastSentPressed = false;
        lastSentMode = -1;
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        lastSentPressed = false;
        lastSentMode = -1;
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();

        if (configKey != null && configKey.consumeClick() && client.screen == null) {
            client.setScreen(new MoltenVeinsConfigScreen(null));
        }

        if (cycleModeKey != null) {
            while (cycleModeKey.consumeClick()) {
                cycleMode(1);
            }
        }

        if (client.player == null || client.getConnection() == null) return;
        if (!client.getConnection().hasChannel(VeinMineKeyPayload.TYPE)) return;

        boolean isPressed = veinMineKey != null && veinMineKey.isDown();
        int modeOrdinal = MoltenVeinsConfig.get().miningMode;

        boolean firstSend = lastSentMode < 0;
        boolean sendConfig = MoltenVeinsConfig.consumeDirtyForSync() || firstSend;

        if (isPressed != lastSentPressed || modeOrdinal != lastSentMode || sendConfig) {
            lastSentPressed = isPressed;
            lastSentMode = modeOrdinal;
            try {
                ClientPacketDistributor.sendToServer(new VeinMineKeyPayload(
                    isPressed, modeOrdinal, sendConfig ? MoltenVeinsConfig.toJson() : ""));
            } catch (Exception e) {
                if (sendConfig) {
                    MoltenVeinsConfig.markDirtyForSync();
                }
                lastSentMode = -1;
            }
        }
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
            mc.player.displayClientMessage(
                Component.literal("Mining Mode: " + mode.displayName), true);
        }
    }
}
