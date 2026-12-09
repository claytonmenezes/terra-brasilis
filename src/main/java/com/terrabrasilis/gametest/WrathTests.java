package com.terrabrasilis.gametest;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.boitata.ForestWrath;
import net.minecraft.gametest.framework.GameTestHelper;
import com.terrabrasilis.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

final class WrathTests {
    private WrathTests() {}

    static void register() {
        ModGameTests.test("wrath_log_in_forest", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            ForestWrath.onLogBroken(p, h.absolutePos(new BlockPos(1, 1, 1)), true);
            h.assertValueEqual(ForestWrath.get(p), 1, "tronco na floresta soma 1");
            ForestWrath.onLogBroken(p, h.absolutePos(new BlockPos(1, 1, 1)), false);
            h.assertValueEqual(ForestWrath.get(p), 1, "tronco fora da floresta não soma");
            h.succeed();
        });
        ModGameTests.test("wrath_fire_near_log", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(5, 1, 5));
            h.setBlock(new BlockPos(1, 1, 1), Blocks.OAK_LOG);
            ForestWrath.onFirePlaced(p, h.absolutePos(new BlockPos(1, 1, 2)), true);
            h.assertValueEqual(ForestWrath.get(p), ForestWrath.FIRE, "fogo ao lado de tronco soma 15");
            ForestWrath.onFirePlaced(p, h.absolutePos(new BlockPos(5, 1, 1)), true);
            h.assertValueEqual(ForestWrath.get(p), ForestWrath.FIRE, "fogo longe de tronco/folha não soma");
            h.succeed();
        });
        ModGameTests.test("wrath_decays", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            ForestWrath.add(p, 5);
            long now = h.getLevel().getGameTime();
            ForestWrath.tickDecay(p, now);
            ForestWrath.tickDecay(p, now + ForestWrath.DECAY_INTERVAL);
            h.assertValueEqual(ForestWrath.get(p), 4, "cai 1 por minuto");
            ForestWrath.tickDecay(p, now + 10 * ForestWrath.DECAY_INTERVAL);
            h.assertValueEqual(ForestWrath.get(p), 0, "nunca abaixo de 0");
            h.succeed();
        });
        ModGameTests.test("wrath_ignores_creative", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.CREATIVE, new BlockPos(2, 1, 2));
            ForestWrath.onLogBroken(p, h.absolutePos(new BlockPos(1, 1, 1)), true);
            h.assertValueEqual(ForestWrath.get(p), 0, "criativo não irrita a mata");
            h.succeed();
        });
        ModGameTests.test("wrath_summons_at_night", h -> {
            ServerPlayer p = angry(h, 61);
            BoitataEntity b = ForestWrath.trySummon(p, true, true);
            h.assertTrue(b != null, "à noite, na floresta, com ira > 60 o Boitatá surge");
            double dist = Math.sqrt(Math.pow(b.getX() - p.getX(), 2) + Math.pow(b.getZ() - p.getZ(), 2));
            // sorteio de 20–30 blocos, arredondado para o bloco e centrado (+0,5): até ~0,71 de diferença
            h.assertTrue(dist >= 19.25 && dist <= 30.75, "surge a 20–30 blocos, surgiu a " + dist);
            h.assertTrue(b.getTarget() == p, "mira no jogador");
            h.assertValueEqual(ForestWrath.get(p), 0, "a ira zera");
            h.assertValueEqual(p.getData(ModAttachments.WRATH_CALM_UNTIL), h.getLevel().getGameTime() + ForestWrath.CALM_TICKS, "2 dias de calma");
            b.discard();
            h.succeed();
        });
        ModGameTests.test("wrath_no_summon_by_day", h -> {
            h.assertTrue(ForestWrath.trySummon(angry(h, 61), true, false) == null, "de dia não surge");
            h.succeed();
        });
        ModGameTests.test("wrath_no_summon_outside_forest", h -> {
            h.assertTrue(ForestWrath.trySummon(angry(h, 61), false, true) == null, "fora da floresta não surge");
            h.succeed();
        });
        ModGameTests.test("wrath_no_summon_below_threshold", h -> {
            h.assertTrue(ForestWrath.trySummon(angry(h, 60), true, true) == null, "com ira 60 não surge");
            h.succeed();
        });
        ModGameTests.test("wrath_no_summon_during_calm", h -> {
            ServerPlayer p = angry(h, 61);
            p.setData(ModAttachments.WRATH_CALM_UNTIL, h.getLevel().getGameTime() + 1000);
            h.assertTrue(ForestWrath.trySummon(p, true, true) == null, "durante a calma não surge");
            h.succeed();
        });
        ModGameTests.test("wrath_calm_blocks_gain", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setData(ModAttachments.WRATH_CALM_UNTIL, h.getLevel().getGameTime() + 1000);
            ForestWrath.onLogBroken(p, h.absolutePos(new BlockPos(1, 1, 1)), true);
            h.assertValueEqual(ForestWrath.get(p), 0, "durante a calma a ira não sobe");
            h.succeed();
        });
    }

    private static ServerPlayer angry(GameTestHelper h, int wrath) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(3, 1, 3));
        p.setData(ModAttachments.FOREST_WRATH, wrath);
        return p;
    }
}
