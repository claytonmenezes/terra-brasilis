package com.terrabrasilis.network;

import com.terrabrasilis.TerraBrasilis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: "quero dar o pulo duplo" (set completo do ar). Sem dados; o servidor valida tudo. */
public record DoubleJumpPayload() implements CustomPacketPayload {
    public static final DoubleJumpPayload INSTANCE = new DoubleJumpPayload();
    public static final Type<DoubleJumpPayload> TYPE = new Type<>(TerraBrasilis.id("double_jump"));
    public static final StreamCodec<ByteBuf, DoubleJumpPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<DoubleJumpPayload> type() {
        return TYPE;
    }
}
