package com.terrabrasilis.gametest;

import com.terrabrasilis.saci.DashLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class DashTests {
    private DashTests() {}

    static void register() {
        ModGameTests.test("dash_requires_hat", h -> {
            ServerPlayer p = facingEast(h, false);
            h.assertFalse(DashLogic.tryDash(p), "sem gorro não deveria dar dash");
            h.assertTrue(p.getDeltaMovement().lengthSqr() < 1e-6, "velocidade inalterada");
            h.succeed();
        });
        ModGameTests.test("dash_applies_impulse", h -> {
            ServerPlayer p = facingEast(h, true);
            h.assertTrue(DashLogic.tryDash(p), "com gorro deveria dar dash");
            Vec3 v = p.getDeltaMovement();
            h.assertTrue(Math.abs(v.x - DashLogic.DASH_SPEED) < 1e-3, "impulso em X deveria ser " + DashLogic.DASH_SPEED + ", é " + v.x);
            h.assertTrue(Math.abs(v.z) < 1e-3, "sem impulso em Z, é " + v.z);
            // o cliente controla o movimento do jogador: a velocidade nova tem de ser enviada a ele
            h.assertTrue(p.syncVelocity, "dash deveria marcar syncVelocity (pacote de velocidade para o próprio jogador)");
            h.succeed();
        });
        ModGameTests.test("dash_respects_cooldown", DashLogic.COOLDOWN_TICKS + 40, h -> {
            ServerPlayer p = facingEast(h, true);
            h.assertTrue(DashLogic.tryDash(p), "primeiro dash");
            h.assertFalse(DashLogic.tryDash(p), "segundo dash dentro da recarga");
            h.runAfterDelay(DashLogic.COOLDOWN_TICKS + 1, () -> {
                p.setDeltaMovement(Vec3.ZERO);
                h.assertTrue(DashLogic.tryDash(p), "dash após a recarga");
                h.succeed();
            });
        });
        ModGameTests.test("dash_blocked_inside_block", h -> {
            h.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
            h.setBlock(new BlockPos(4, 2, 4), Blocks.STONE);
            ServerPlayer p = facingEast(h, true);
            h.assertFalse(DashLogic.tryDash(p), "dentro de bloco sólido não deveria dar dash");
            h.succeed();
        });
    }

    /** Jogador de sobrevivência em (4,1,4) olhando para +X, com ou sem gorro. */
    private static ServerPlayer facingEast(GameTestHelper h, boolean hat) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
        if (hat) HatTests.equipHat(h, p);
        p.setYRot(-90f);
        p.setXRot(0f);
        p.setDeltaMovement(Vec3.ZERO);
        return p;
    }
}
