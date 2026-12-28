package com.example.catmunch.network;

import com.example.catmunch.CatMunchMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StartMunchPayload(int entityId, int durationTicks, int feederId) implements CustomPacketPayload {
    public static final Type<StartMunchPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CatMunchMod.MOD_ID, "start_munch")
    );

    public static final StreamCodec<ByteBuf, StartMunchPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StartMunchPayload::entityId,
            ByteBufCodecs.VAR_INT, StartMunchPayload::durationTicks,
            ByteBufCodecs.VAR_INT, StartMunchPayload::feederId,
            StartMunchPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
