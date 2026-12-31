package com.moltenveins;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(MoltenVeins.MOD_ID)
public class MoltenVeins {
    public static final String MOD_ID = "moltenveins";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MoltenVeins(IEventBus modEventBus, Dist dist) {
        LOGGER.info("Molten Veins loaded");

        MoltenVeinsConfig.load();

        modEventBus.addListener(this::registerPayloads);

        NeoForge.EVENT_BUS.addListener(MoltenVeins::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(MoltenVeins::onPlayerLoggedOut);

        if (dist == Dist.CLIENT) {
            MoltenVeinsClient.init(modEventBus);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(VeinMineKeyPayload.TYPE, VeinMineKeyPayload.CODEC, MoltenVeins::handleKeyPayload);
    }

    private static void handleKeyPayload(VeinMineKeyPayload payload, IPayloadContext context) {
        VeinMineKeyTracker.setState(context.player().getUUID(), payload.pressed(), MiningMode.byOrdinal(payload.mode()), payload.configJson());
    }

    private static void onBlockBreak(BreakBlockEvent event) {
        if (event.isCanceled()) {
            return;
        }
        Level world = (Level) event.getLevel();
        Player player = event.getPlayer();
        if (!world.isClientSide() && !player.isCreative()) {
            VeinMiner.handleVeinMine(world, player, event.getPos(), event.getState());
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        VeinMineKeyTracker.removePlayer(event.getEntity().getUUID());
    }
}
