package com.moltenveins;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record VeinMineKeyPayload(boolean pressed, int mode, String configJson) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MoltenVeins.MOD_ID, "veinmine_key");
    public static final Type<VeinMineKeyPayload> TYPE = new Type<>(ID);

    private static final int MAX_CONFIG_JSON = 8192;

    public static VeinMineKeyPayload keyOnly(boolean pressed, int mode) {
        return new VeinMineKeyPayload(pressed, mode, "");
    }

    public static final StreamCodec<FriendlyByteBuf, VeinMineKeyPayload> CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeBoolean(payload.pressed);
            buf.writeVarInt(payload.mode);
            buf.writeUtf(payload.configJson == null ? "" : payload.configJson, MAX_CONFIG_JSON);
        },
        buf -> new VeinMineKeyPayload(buf.readBoolean(), buf.readVarInt(), buf.readUtf(MAX_CONFIG_JSON))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
