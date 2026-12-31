package com.moltenveins;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoltenVeins implements ModInitializer {
    public static final String MOD_ID = "moltenveins";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Molten Veins loaded");
        
        MoltenVeinsConfig.load();
        
        PayloadTypeRegistry.playC2S().register(VeinMineKeyPayload.TYPE, VeinMineKeyPayload.CODEC);
        
        ServerPlayNetworking.registerGlobalReceiver(VeinMineKeyPayload.TYPE, (payload, context) -> {
            VeinMineKeyTracker.setState(context.player().getUUID(), payload.pressed(), MiningMode.byOrdinal(payload.mode()), payload.configJson());
        });
        
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            VeinMineKeyTracker.removePlayer(handler.getPlayer().getUUID());
        });
        
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClientSide() && !player.isCreative()) {
                VeinMiner.handleVeinMine(world, player, pos, state);
            }
            return true;
        });
    }
}
