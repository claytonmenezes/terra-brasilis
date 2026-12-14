package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBiomes;
import com.terrabrasilis.registry.ModTags;
import com.terrabrasilis.worldgen.CucaSwampRegion;
import com.terrabrasilis.worldgen.CucaSwampSpawner;
import com.terrabrasilis.worldgen.TwistedTreeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BiomeTags;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/** Pântano da Cuca: o bioma existe, está nas tags certas e a região do TerraBlender foi registrada. */
final class CucaBiomeTests {
    private CucaBiomeTests() {}

    static void register() {
        ModGameTests.test("cuca_swamp_is_registered", h -> {
            var biomes = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
            var swamp = biomes.get(ModBiomes.CUCA_SWAMP).orElse(null);
            h.assertTrue(swamp != null, "o bioma terrabrasilis:cuca_swamp existe");
            h.assertTrue(swamp.is(ModTags.Biomes.IS_CUCA_SWAMP), "está na tag do pântano da Cuca");
            h.assertTrue(swamp.is(BiomeTags.IS_OVERWORLD), "conta como bioma do Mundo Superior");
            h.succeed();
        });
        ModGameTests.test("cuca_swamp_region_is_registered", h -> {
            boolean found = Regions.get(RegionType.OVERWORLD).stream().anyMatch(r -> r instanceof CucaSwampRegion);
            h.assertTrue(found, "a região do Pântano da Cuca está registrada no TerraBlender");
            h.succeed();
        });
        ModGameTests.test("twisted_tree_generates", h -> {
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(8, 1, 8))) h.setBlock(p, Blocks.MUD);
            BlockPos base = h.absolutePos(new BlockPos(4, 2, 4));
            // a arena de teste tem um teto de barreira a 8 blocos: abrir, senão a árvore (que confere o espaço) recusa
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 8, 0), new BlockPos(7, 8, 7))) h.setBlock(p, Blocks.AIR);
            h.assertTrue(TwistedTreeFeature.placeTree(h.getLevel(), base, RandomSource.create(7)), "nasce na lama");
            int logs = 0, leaves = 0, top = 0;
            for (BlockPos p : BlockPos.betweenClosed(base.offset(-8, 0, -8), base.offset(8, 20, 8))) {
                var state = h.getLevel().getBlockState(p);
                if (state.is(Blocks.DARK_OAK_LOG)) {
                    logs++;
                    top = Math.max(top, p.getY() - base.getY());
                }
                if (state.is(Blocks.DARK_OAK_LEAVES)) leaves++;
            }
            h.assertTrue(top >= TwistedTreeFeature.MIN_HEIGHT - 2, "tronco alto (topo em +" + top + ")");
            h.assertTrue(logs >= TwistedTreeFeature.MIN_HEIGHT && leaves >= 12, "tronco e copa: " + logs + " troncos, " + leaves + " folhas");
            h.assertTrue(h.getLevel().getBlockState(base).is(Blocks.DARK_OAK_LOG), "o tronco começa na base");
            h.assertFalse(TwistedTreeFeature.placeTree(h.getLevel(), h.absolutePos(new BlockPos(1, 2, 1)).above(30), RandomSource.create(7)),
                    "sem chão firme embaixo: não nasce");
            h.succeed();
        });
        ModGameTests.test("twisted_tree_refuses_bad_spots", h -> {
            BlockPos base = h.absolutePos(new BlockPos(4, 2, 4));
            h.setBlock(new BlockPos(4, 1, 4), Blocks.DARK_OAK_LOG);
            h.assertFalse(TwistedTreeFeature.placeTree(h.getLevel(), base, RandomSource.create(7)), "não nasce em cima de outra árvore");
            h.setBlock(new BlockPos(4, 1, 4), Blocks.MUD);
            h.assertFalse(TwistedTreeFeature.placeTree(h.getLevel(), base, RandomSource.create(7)), "teto baixo (a barreira da arena): não nasce");
            h.succeed();
        });
        ModGameTests.test("cuca_swamp_day_spawner", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, net.minecraft.world.level.GameType.SURVIVAL, new BlockPos(4, 2, 4));
            h.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
            RandomSource rng = RandomSource.create(3);
            h.assertTrue(CucaSwampSpawner.trySpawn(p, false, true, rng, true) == null, "fora do pântano: nada");
            h.assertTrue(CucaSwampSpawner.trySpawn(p, true, false, rng, true) == null, "de noite: nada (o spawn normal cuida)");
            Mob mob = CucaSwampSpawner.trySpawn(p, true, true, rng, true);
            h.assertTrue(mob != null, "de dia no pântano: surge um monstro");
            h.assertTrue(CucaSwampSpawner.dayMonsters().contains(mob.getType()), "é um dos que aguentam o sol");
            double dist = Math.sqrt(mob.distanceToSqr(p));
            h.assertTrue(dist >= CucaSwampSpawner.MIN_DIST - 2 && dist <= CucaSwampSpawner.MAX_DIST + 12, "longe do jogador: " + dist);
            mob.discard();
            h.succeed();
        });
    }
}
