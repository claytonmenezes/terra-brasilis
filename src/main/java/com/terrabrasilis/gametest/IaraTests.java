package com.terrabrasilis.gametest;

import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.iara.IaraState;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

final class IaraTests {
    private IaraTests() {}

    static void register() {
        ModGameTests.test("iara_attributes", 120, h -> {
            dusk(h);
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(1, 1, 1), new BlockPos(3, 3, 3))) h.setBlock(p, Blocks.WATER);
            IaraEntity wet = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            IaraEntity dry = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(6, 1, 6));
            h.assertValueEqual(wet.getMaxHealth(), 120f, "vida da Iara");
            h.assertValueEqual(wet.getAttributeValue(Attributes.ATTACK_DAMAGE), 4.0, "arranhão da Iara");
            h.runAfterDelay(100, () -> {
                h.assertFalse(wet.isRemoved() || dry.isRemoved(), "a Iara continua no mundo (horário do teste)");
                h.assertValueEqual(wet.getHealth(), 120f, "não se afoga na água");
                h.assertValueEqual(dry.getHealth(), 120f, "não sufoca fora d'água");
                h.succeed();
            });
        });
        ModGameTests.test("iara_drops_comb", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1000f);
            h.runAfterDelay(2, () -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.IARA_COMB.get()), 1, "Iara derrotada dropa 1 pente");
                h.succeed();
            });
        });
        ModGameTests.test("iara_leaves_at_midnight", 80, h -> {
            IaraEntity stays = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(1, 1, 1));
            IaraEntity goes = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(5, 1, 5));
            stays.checkMidnight(13000);
            goes.checkMidnight(18001);
            h.assertTrue(goes.getState() == IaraState.LEAVING, "à meia-noite mergulha e vai embora");
            h.assertTrue(stays.getState() != IaraState.LEAVING, "ao entardecer fica");
            h.succeedWhen(() -> {
                h.assertTrue(goes.isRemoved(), "sumiu");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.IARA_COMB.get()), 0, "sem pente quando vai embora");
            });
        });
        ModGameTests.test("iara_hurt_on_rock_fights", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            iara.setState(IaraState.SEATED);
            h.assertTrue(iara.isSinging(), "sentada na pedra, canta");
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 2f);
            h.assertTrue(iara.getState() == IaraState.FIGHTING, "ferida na pedra, vai lutar");
            h.assertFalse(iara.isSinging(), "lutando, não canta");
            h.succeed();
        });
        ModGameTests.test("iara_state_saved", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            BlockPos home = h.absolutePos(new BlockPos(5, 1, 5));
            iara.setHome(home);
            iara.setState(IaraState.RETURNING);
            IaraEntity copy = reload(h, iara);
            h.assertValueEqual(copy.getState(), IaraState.RETURNING, "estado salvo");
            h.assertValueEqual(copy.getHome(), home, "pedra salva");
            iara.setState(IaraState.GRABBING);
            h.assertValueEqual(reload(h, iara).getState(), IaraState.RETURNING, "agarrão não é salvo: volta para a pedra");
            h.succeed();
        });
    }

    /** Põe o relógio do mundo no entardecer (a Iara vai embora fora do horário). */
    static void dusk(GameTestHelper h) {
        var clock = h.getLevel().registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        new TestEnvironmentDefinition.ClockTime(clock, IaraEntity.DUSK + 1000).setup(h.getLevel());
    }

    static IaraEntity reload(GameTestHelper h, IaraEntity iara) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        iara.saveWithoutId(out);
        IaraEntity copy = new IaraEntity(ModEntities.IARA.get(), h.getLevel());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
        return copy;
    }
}
