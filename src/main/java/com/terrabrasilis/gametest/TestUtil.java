package com.terrabrasilis.gametest;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.Connection;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

final class TestUtil {
    private TestUtil() {}

    /** Jogador falso de servidor no modo dado, posicionado no centro do bloco relativo {@code rel}. */
    static ServerPlayer player(GameTestHelper h, GameType mode, BlockPos rel) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayer(mode);
        Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(rel));
        p.setPos(pos.x, pos.y, pos.z);
        return p;
    }

    /**
     * Jogador falso com uma conexão de mentira (canal embutido do Netty): pode levar dano e receber efeitos, que mandam
     * pacotes ao cliente. Não entra na lista de jogadores (o placeNewPlayer quebra com o Curios).
     */
    static ServerPlayer connectedPlayer(GameTestHelper h, GameType mode, BlockPos rel) {
        ServerPlayer p = player(h, mode, rel);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        p.connection = new ServerGamePacketListenerImpl(h.getLevel().getServer(), connection, p,
                CommonListenerCookie.createInitial(p.getGameProfile(), false));
        p.connection.markClientLoaded();
        return p;
    }
}
