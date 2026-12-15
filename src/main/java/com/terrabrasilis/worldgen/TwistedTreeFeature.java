package com.terrabrasilis.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Árvore retorcida do Pântano da Cuca: tronco de carvalho escuro que sobe torto (muda de coluna a cada poucos blocos),
 * raízes expostas na base, copa rala em dois ou três tufos e musgo pendurado. Nasce em terra, lama ou água rasa.
 */
public class TwistedTreeFeature implements Feature {
    public static final MapCodec<TwistedTreeFeature> CODEC = MapCodec.unit(TwistedTreeFeature::new);
    public static final int MIN_HEIGHT = 9;
    public static final int MAX_HEIGHT = 14;
    /** Água mais funda que isto na base: não nasce. */
    public static final int MAX_WATER_DEPTH = 3;

    private static final BlockState LOG = Blocks.DARK_OAK_LOG.defaultBlockState();
    private static final BlockState LEAVES = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        return placeTree(level, origin, random);
    }

    @Override
    public MapCodec<TwistedTreeFeature> codec() {
        return CODEC;
    }

    /** {@code base} = primeiro bloco acima do chão firme (pode estar dentro de água rasa). */
    public static boolean placeTree(WorldGenLevel level, BlockPos base, RandomSource random) {
        BlockState floor = level.getBlockState(base.below());
        if (!floor.isFaceSturdy(level, base.below(), Direction.UP) || floor.is(BlockTags.LOGS) || floor.is(BlockTags.LEAVES)) return false;
        int depth = 0;
        while (level.getFluidState(base.above(depth)).is(FluidTags.WATER)) {
            if (++depth > MAX_WATER_DEPTH) return false;
        }
        int height = MIN_HEIGHT + random.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);
        for (int y = depth; y <= height + 2; y++) {
            if (!replaceable(level, base.above(y))) return false;
        }

        // tronco torto: sobe e, a cada 2–3 blocos, passa para a coluna vizinha numa direção que vai virando
        Direction drift = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos.MutableBlockPos cursor = base.mutable();
        int untilShift = 3 + random.nextInt(2);
        for (int y = 0; y < height; y++) {
            setLog(level, cursor, Direction.Axis.Y);
            if (--untilShift == 0 && y < height - 2) {
                if (random.nextInt(3) == 0) drift = random.nextBoolean() ? drift.getClockWise() : drift.getCounterClockWise();
                cursor.move(drift);
                setLog(level, cursor, drift.getAxis());
                untilShift = 2 + random.nextInt(2);
            }
            cursor.move(Direction.UP);
        }
        BlockPos top = cursor.immutable();

        roots(level, base, random);
        blob(level, top, 2, random);
        // dois ou três galhos saindo do alto, cada um com o seu tufo
        int branches = 2 + random.nextInt(2);
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int i = 0; i < branches; i++) {
            BlockPos.MutableBlockPos b = top.below(2 + random.nextInt(3)).mutable();
            int length = 2 + random.nextInt(3);
            for (int s = 0; s < length; s++) {
                b.move(dir);
                if (s % 2 == 1) b.move(Direction.UP);
                setLog(level, b, dir.getAxis());
            }
            blob(level, b.above(), 2, random);
            dir = dir.getClockWise();
        }
        return true;
    }

    /** Raízes expostas: em cada lado da base, uma escadinha de raiz de mangue descendo do tronco até o chão. */
    private static void roots(WorldGenLevel level, BlockPos base, RandomSource random) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int reach = 1 + random.nextInt(2);
            for (int step = 1; step <= reach; step++) {
                BlockPos.MutableBlockPos p = base.relative(d, step).above(Math.max(0, 2 - step)).mutable();
                while (p.getY() >= base.getY() - 2 && replaceable(level, p)) {
                    boolean wet = level.getFluidState(p).is(FluidTags.WATER);
                    level.setBlock(p, Blocks.MANGROVE_ROOTS.defaultBlockState().setValue(MangroveRootsBlock.WATERLOGGED, wet), 2);
                    p.move(Direction.DOWN);
                }
            }
        }
    }

    /** Tufo de folhas achatado, com musgo pendurado embaixo de algumas folhas da borda. */
    private static void blob(WorldGenLevel level, BlockPos center, int radius, RandomSource random) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            int dx = p.getX() - center.getX(), dy = p.getY() - center.getY(), dz = p.getZ() - center.getZ();
            int d2 = dx * dx + dz * dz + dy * dy * 3;
            if (d2 > radius * radius + 1 || (d2 >= radius * radius && random.nextInt(3) == 0)) continue;
            if (!level.getBlockState(p).isAir()) continue;
            level.setBlock(p, LEAVES, 2);
            if (dy == -1 && random.nextInt(4) == 0) moss(level, p.below(), 1 + random.nextInt(4));
        }
    }

    private static void moss(WorldGenLevel level, BlockPos start, int length) {
        BlockPos.MutableBlockPos p = start.mutable();
        for (int i = 0; i < length && level.getBlockState(p).isAir(); i++) {
            boolean tip = i == length - 1 || !level.getBlockState(p.below()).isAir();
            level.setBlock(p, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, tip), 2);
            p.move(Direction.DOWN);
        }
    }

    private static void setLog(WorldGenLevel level, BlockPos pos, Direction.Axis axis) {
        if (replaceable(level, pos)) level.setBlock(pos, LOG.setValue(RotatedPillarBlock.AXIS, axis), 2);
    }

    private static boolean replaceable(WorldGenLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || level.getFluidState(pos).is(FluidTags.WATER);
    }
}
