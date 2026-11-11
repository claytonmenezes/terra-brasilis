package com.terrabrasilis.topazio;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Drusa de Topázio: bolsão oco 3×2×3 escavado dentro de rocha maciça (volume 5×4×5 todo de pedra),
 * com parte das paredes em Rocha com Topázio e o interior forrado de cristais.
 */
public class TopazGeodeFeature implements Feature {
    public static final MapCodec<TopazGeodeFeature> CODEC = MapCodec.unit(TopazGeodeFeature::new);
    public static final float WALL_ORE_CHANCE = 0.3f;
    public static final float CLUSTER_CHANCE = 0.5f;

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        // casca 5×4×5 (x/z −2..2, y −1..2) toda de pedra: o bolsão fica escondido
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 2, 2))) {
            if (!TopazCrystalFeature.isStone(level, p)) return false;
        }
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-1, 0, -1), origin.offset(1, 1, 1))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 2, 2))) {
            if (!level.getBlockState(p).isAir() && random.nextFloat() < WALL_ORE_CHANCE) {
                level.setBlock(p, ModBlocks.TOPAZ_ORE.get().defaultBlockState(), 2);
            }
        }
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-1, 0, -1), origin.offset(1, 1, 1))) {
            if (random.nextFloat() >= CLUSTER_CHANCE) continue;
            for (Direction d : Direction.values()) {
                BlockState support = level.getBlockState(p.relative(d));
                if (!support.isAir() && !support.is(ModBlocks.TOPAZ_CLUSTER.get())) {
                    TopazCrystalFeature.placeCluster(level, p.immutable(), d.getOpposite());
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public MapCodec<TopazGeodeFeature> codec() {
        return CODEC;
    }
}
