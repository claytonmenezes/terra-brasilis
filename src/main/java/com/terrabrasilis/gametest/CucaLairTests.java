package com.terrabrasilis.gametest;

import com.terrabrasilis.cuca.CucaCauldronBlockEntity;
import com.terrabrasilis.cuca.CucaLair;
import com.terrabrasilis.cuca.CucaLairStructure;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModStructures;
import com.terrabrasilis.registry.ModTags;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** O covil da Cuca: a planta do salão, a escada até o casebre e o registro da estrutura. */
final class CucaLairTests {
    /** Onde o centro do salão (camada do chão) fica dentro da arena grande de teste. */
    static final BlockPos ORIGIN = new BlockPos(24, 3, 24);

    private CucaLairTests() {}

    /** Constrói só o salão na arena grande e devolve a origem em coordenadas do mundo. */
    static BlockPos placeArena(GameTestHelper h) {
        BlockPos origin = h.absolutePos(ORIGIN);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        CucaLair.buildArena((x, y, z, state) -> h.getLevel().setBlock(pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z), state, 2));
        return origin;
    }

    /** A planta inteira (salão, poço e casebre) num mapa em memória, em coordenadas locais. */
    static Map<BlockPos, BlockState> plan() {
        Map<BlockPos, BlockState> map = new HashMap<>();
        CucaLair.build((x, y, z, state) -> map.put(new BlockPos(x, y, z), state));
        return map;
    }

    private static boolean passable(BlockState state) {
        return state.isAir() || state.getBlock() instanceof SlabBlock || state.is(Blocks.COBWEB) || state.is(Blocks.SOUL_LANTERN);
    }

    /** Trechos sólidos de uma célula, em meios-blocos: [de, até). */
    private static boolean solidAt(Map<BlockPos, BlockState> map, int x, int z, int half) {
        BlockState state = map.get(new BlockPos(x, Math.floorDiv(half, 2), z));
        if (state == null) return true; // fora da planta é terreno
        if (state.isAir() || state.is(Blocks.COBWEB)) return false;
        if (state.getBlock() instanceof SlabBlock) {
            SlabType type = state.getValue(SlabBlock.TYPE);
            return type == SlabType.DOUBLE || (type == SlabType.BOTTOM) == (Math.floorMod(half, 2) == 0);
        }
        return true;
    }

    private static boolean canStand(Map<BlockPos, BlockState> map, int x, int z, int feet) {
        if (!solidAt(map, x, z, feet - 1)) return false;
        for (int i = 0; i < 4; i++) {
            if (solidAt(map, x, z, feet + i)) return false;
        }
        return true;
    }

    static void register() {
        ModGameTests.bigTest("lair_has_arena", 100, h -> {
            BlockPos origin = placeArena(h);
            var level = h.getLevel();
            h.assertTrue(level.getBlockState(origin.above()).is(ModBlocks.CUCA_CAULDRON.get()), "o caldeirão fica no centro");
            h.assertTrue(level.getBlockEntity(origin.above()) instanceof CucaCauldronBlockEntity be
                    && be.arena().contains(Vec3.atCenterOf(origin.offset(CucaLair.ARENA_RADIUS - 1, 2, 0)))
                    && !be.arena().contains(Vec3.atCenterOf(origin.offset(0, 2, CucaLair.SHAFT_Z))), "o caldeirão sabe onde é o salão");
            h.assertTrue(level.getBlockState(origin.offset(5, CucaLair.ARENA_HEIGHT, 5)).isAir()
                    && !level.getBlockState(origin.offset(5, CucaLair.ARENA_HEIGHT + 1, 5)).isAir(), "teto a " + CucaLair.ARENA_HEIGHT + " blocos");
            h.assertTrue(!level.getBlockState(origin.offset(CucaLair.ARENA_RADIUS + 2, 2, 0)).isAir(), "parede além do raio");
            Vec3 eye = Vec3.atCenterOf(origin.above(2));
            for (int i = 0; i < 4; i++) {
                BlockPos pillar = CucaLair.pillarCenter(i);
                for (int y = 1; y <= CucaLair.ARENA_HEIGHT; y++) {
                    h.assertTrue(!level.getBlockState(origin.offset(pillar.getX(), y, pillar.getZ())).isAir(), "pilar " + i + " maciço em y " + y);
                }
                // quem fica atrás do pilar não é visto do centro
                Vec3 behind = Vec3.atCenterOf(origin.offset(Integer.signum(pillar.getX()) * (CucaLair.PILLAR_DISTANCE + 4), 2,
                        Integer.signum(pillar.getZ()) * (CucaLair.PILLAR_DISTANCE + 4)));
                var hit = level.clip(new ClipContext(eye, behind, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
                h.assertTrue(hit.getType() == HitResult.Type.BLOCK, "o pilar " + i + " tapa a visão do centro");
                BlockPos niche = CucaLair.nicheCenter(i);
                h.assertTrue(level.getBlockState(origin.offset(niche)).isAir(), "nicho " + i + " é vão livre");
                h.assertTrue(level.getBlockState(origin.offset(niche.getX(), CucaLair.NICHE_HEIGHT, niche.getZ())).isAir()
                        && !level.getBlockState(origin.offset(niche.getX(), CucaLair.NICHE_HEIGHT + 1, niche.getZ())).isAir(), "nicho " + i + " tem teto baixo");
                // do centro se anda até o nicho sem sair do salão
                Vec3 inNiche = Vec3.atCenterOf(origin.offset(niche.getX() - Integer.signum(niche.getX()), 2, niche.getZ() - Integer.signum(niche.getZ())));
                var open = level.clip(new ClipContext(inNiche, eye.add(Integer.signum(niche.getX()) * 3, 0, Integer.signum(niche.getZ()) * 3),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
                h.assertTrue(open.getType() == HitResult.Type.MISS, "o nicho " + i + " abre para o salão");
            }
            h.assertTrue(level.getBlockState(origin.offset(0, 2, CucaLair.ENTRANCE_Z)).isAir(), "a entrada é um vão ao sul");
            h.succeed();
        });
        ModGameTests.test("lair_plan_is_closed_with_stairs", h -> {
            Map<BlockPos, BlockState> map = plan();
            // 1) do salão só se chega ao lado de fora pelo casebre
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            queue.add(new BlockPos(0, 2, 3));
            seen.add(queue.peek());
            int lowestLeak = Integer.MAX_VALUE;
            boolean reachedHut = false;
            while (!queue.isEmpty()) {
                BlockPos p = queue.poll();
                if (p.getY() > CucaLair.DEPTH + 1) reachedHut = true;
                for (Direction d : Direction.values()) {
                    BlockPos n = p.relative(d);
                    BlockState state = map.get(n);
                    if (state == null) {
                        lowestLeak = Math.min(lowestLeak, p.getY());
                    } else if (passable(state) && seen.add(n)) {
                        queue.add(n);
                    }
                }
            }
            h.assertTrue(reachedHut, "o ar do salão chega ao casebre pela escada");
            h.assertTrue(lowestLeak > CucaLair.DEPTH, "nenhuma abertura abaixo do piso do casebre (a mais baixa: y " + lowestLeak + ")");
            // 2) dá para subir andando: degraus de meio bloco, dois blocos de vão
            Set<Long> walked = new HashSet<>();
            ArrayDeque<int[]> steps = new ArrayDeque<>();
            steps.add(new int[] {0, 3, 2});
            int highest = 0;
            while (!steps.isEmpty()) {
                int[] s = steps.poll();
                highest = Math.max(highest, s[2]);
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    int x = s[0] + d.getStepX(), z = s[1] + d.getStepZ();
                    for (int feet = s[2] + 1; feet >= s[2] - 6; feet--) {
                        if (!canStand(map, x, z, feet)) continue;
                        if (walked.add(BlockPos.asLong(x, feet, z))) steps.add(new int[] {x, z, feet});
                        break;
                    }
                }
            }
            h.assertTrue(highest >= (CucaLair.DEPTH + 2) * 2, "andando se chega ao piso do casebre (chegou a " + highest / 2.0 + ")");
            h.succeed();
        });
        ModGameTests.test("lair_choice_is_one_per_swamp", h -> {
            var biomes = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
            var swamp = biomes.getOrThrow(com.terrabrasilis.registry.ModBiomes.CUCA_SWAMP);
            var plains = biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
            // um pântano estreito (96 × 320 blocos) e outro grande (900 × 900) bem longe um do outro
            net.minecraft.world.level.biome.BiomeResolver world = (qx, qy, qz) -> {
                int x = qx << 2, z = qz << 2;
                boolean thin = x >= 0 && x < 96 && z >= 0 && z < 320;
                boolean big = x >= 4000 && x < 4900 && z >= 0 && z < 900;
                return thin || big ? swamp : plains;
            };
            var spread = new net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement(4, 2,
                    net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType.LINEAR, 77120914);
            for (long seed : new long[] {1L, 20261128L, -99L}) {
                java.util.List<net.minecraft.world.level.ChunkPos> thin = new java.util.ArrayList<>(), big = new java.util.ArrayList<>();
                for (int cx = -8; cx < 320; cx++) {
                    for (int cz = -8; cz < 64; cz++) {
                        var chunk = new net.minecraft.world.level.ChunkPos(cx, cz);
                        if (!spread.getPotentialStructureChunk(seed, cx, cz).equals(chunk)) continue;
                        if (!CucaLairStructure.inSwamp(world, chunk) || !CucaLairStructure.isChosen(world, spread, seed, chunk)) continue;
                        (cx < 100 ? thin : big).add(chunk);
                    }
                }
                h.assertTrue(thin.size() == 1, "pântano estreito: um covil só (semente " + seed + ": " + thin.size() + ")");
                h.assertTrue(!big.isEmpty() && big.size() <= 9, "pântano grande: pelo menos um, sem encher (semente " + seed + ": " + big.size() + ")");
                for (var a : big) {
                    for (var b : big) {
                        h.assertTrue(a.equals(b) || Math.max(Math.abs(a.x() - b.x()), Math.abs(a.z() - b.z())) > CucaLairStructure.EXCLUSION_CHUNKS,
                                "dois covis nunca ficam colados");
                    }
                }
            }
            h.succeed();
        });
        ModGameTests.test("lair_structure_is_registered", h -> {
            var structures = h.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
            var lair = structures.get(ModStructures.CUCA_LAIR_KEY).orElse(null);
            h.assertTrue(lair != null, "a estrutura terrabrasilis:cuca_lair existe");
            h.assertTrue(lair.is(ModTags.Structures.CUCA_LAIR), "está na tag que a bússola procura");
            h.assertTrue(lair.value().biomes().stream().anyMatch(b -> b.is(com.terrabrasilis.registry.ModBiomes.CUCA_SWAMP)), "só nasce no Pântano da Cuca");
            h.succeed();
        });
    }
}
