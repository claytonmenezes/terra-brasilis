package com.terrabrasilis.network;

import com.terrabrasilis.TerraBrasilis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: "quero dar o dash". Sem dados; o servidor valida tudo. */
public record DashPayload() implements CustomPacketPayload {
    public static final DashPayload INSTANCE = new DashPayload();
    public static final Type<DashPayload> TYPE = new Type<>(TerraBrasilis.id("dash"));
    public static final StreamCodec<ByteBuf, DashPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<DashPayload> type() {
        return TYPE;
    }
}
