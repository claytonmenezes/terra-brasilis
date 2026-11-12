package com.terrabrasilis.network;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.saci.SaciCommand;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: ordem ao Saci. {@code targetId} é o ID da entidade-alvo (-1 = sem alvo); o servidor valida tudo. */
public record SaciCommandPayload(SaciCommand command, int targetId) implements CustomPacketPayload {
    public static final Type<SaciCommandPayload> TYPE = new Type<>(TerraBrasilis.id("saci_command"));
    public static final StreamCodec<ByteBuf, SaciCommandPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(i -> SaciCommand.values()[Math.floorMod(i, SaciCommand.values().length)], SaciCommand::ordinal),
            SaciCommandPayload::command,
            ByteBufCodecs.VAR_INT, SaciCommandPayload::targetId,
            SaciCommandPayload::new);

    @Override
    public Type<SaciCommandPayload> type() {
        return TYPE;
    }
}
