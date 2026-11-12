package com.terrabrasilis.topazio;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Cristais de Topázio na rocha: procura pedra encostada no ar (paredão, parede/teto de caverna) perto da origem,
 * troca 2–5 blocos por Rocha com Topázio e faz cristais nascerem nas faces do veio voltadas para o ar.
 */
public class TopazCrystalFeature implements Feature {
    public static final MapCodec<TopazCrystalFeature> CODEC = MapCodec.unit(TopazCrystalFeature::new);
    /** Raio da busca por rocha exposta em volta da origem. */
    public static final int SEARCH_RADIUS = 2;
    /** Chance de um cristal em cada face exposta do veio (mínimo de 1 cristal). */
    public static final float CLUSTER_CHANCE = 0.6f;

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        BlockPos start = null;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            if (isStone(level, p) && hasAirNeighbor(level, p)) {
                start = p.immutable();
                break;
            }
        }
        if (start == null) return false;

        List<BlockPos> vein = new ArrayList<>(List.of(start));
        int size = 2 + random.nextInt(4); // 2–5
        for (int tries = 0; vein.size() < size && tries < 20; tries++) {
            BlockPos next = vein.get(random.nextInt(vein.size())).relative(Direction.getRandom(random));
            if (!vein.contains(next) && isStone(level, next)) vein.add(next);
        }
        vein.forEach(p -> level.setBlock(p, ModBlocks.TOPAZ_ORE.get().defaultBlockState(), 2));

        List<BlockPos> spots = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        for (BlockPos p : vein) {
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (level.getBlockState(n).isAir() && !spots.contains(n)) {
                    spots.add(n);
                    facings.add(d);
                }
            }
        }
        boolean placedAny = false;
        for (int i = 0; i < spots.size(); i++) {
            if (random.nextFloat() < CLUSTER_CHANCE) {
                placeCluster(level, spots.get(i), facings.get(i));
                placedAny = true;
            }
        }
        if (!placedAny && !spots.isEmpty()) placeCluster(level, spots.get(0), facings.get(0));
        return true;
    }

    static void placeCluster(WorldGenLevel level, BlockPos pos, Direction facing) {
        level.setBlock(pos, ModBlocks.TOPAZ_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, facing), 2);
    }

    static boolean isStone(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.BASE_STONE_OVERWORLD);
    }

    private static boolean hasAirNeighbor(WorldGenLevel level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (level.getBlockState(pos.relative(d)).isAir()) return true;
        }
        return false;
    }

    @Override
    public MapCodec<TopazCrystalFeature> codec() {
        return CODEC;
    }
}
