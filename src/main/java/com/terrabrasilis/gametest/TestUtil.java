package com.terrabrasilis.gametest;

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
}
