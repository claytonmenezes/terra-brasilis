package com.terrabrasilis.turmalina;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Turmalina no fundo do rio. A origem é o primeiro bloco de água acima do leito (heightmap OCEAN_FLOOR_WG):
 * uma mancha de 3–6 blocos do leito vira Cascalho com Turmalina e nascem 1–3 cristais submersos sobre ela.
 */
public class TourmalineRiverbedFeature implements Feature {
    public static final MapCodec<TourmalineRiverbedFeature> CODEC = MapCodec.unit(TourmalineRiverbedFeature::new);
    /** Chance de cada bloco do leito, dentro do raio, virar cascalho com turmalina. */
    public static final float GRAVEL_CHANCE = 0.6f;

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (!level.getFluidState(origin).is(FluidTags.WATER) || !isBed(level.getBlockState(origin.below()))) return false;
        int target = 3 + random.nextInt(4); // 3–6
        int radius = random.nextInt(2) + 1; // 1–2
        List<BlockPos> patch = new ArrayList<>();
        BlockPos floor = origin.below();
        patch.add(floor.immutable());
        for (int tries = 0; tries < 24 && patch.size() < target; tries++) {
            BlockPos p = floor.offset(random.nextIntBetweenInclusive(-radius, radius), 0, random.nextIntBetweenInclusive(-radius, radius));
            if (!patch.contains(p) && random.nextFloat() < GRAVEL_CHANCE && isBed(level.getBlockState(p))
                    && level.getFluidState(p.above()).is(FluidTags.WATER)) {
                patch.add(p.immutable());
            }
        }
        patch.forEach(p -> level.setBlock(p, ModBlocks.TOURMALINE_GRAVEL.get().defaultBlockState(), 2));

        int clusters = 1 + random.nextInt(3); // 1–3
        BlockState cluster = ModBlocks.TOURMALINE_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.UP).setValue(BlockStateProperties.WATERLOGGED, true);
        List<BlockPos> spots = new ArrayList<>(patch);
        for (int i = 0; i < clusters && !spots.isEmpty(); i++) {
            BlockPos above = spots.remove(random.nextInt(spots.size())).above();
            if (level.getBlockState(above).is(Blocks.WATER)) level.setBlock(above, cluster, 2);
        }
        return true;
    }

    private static boolean isBed(BlockState state) {
        return state.is(Blocks.GRAVEL) || state.is(Blocks.SAND) || state.is(Blocks.DIRT) || state.is(Blocks.CLAY);
    }

    @Override
    public MapCodec<TourmalineRiverbedFeature> codec() {
        return CODEC;
    }
}
