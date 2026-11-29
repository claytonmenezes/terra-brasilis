package com.terrabrasilis.curupira;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Árvore Oca do Curupira. A base é um anel 4×4 de tronco com um oco 2×2 (3 de altura) e uma abertura 1×2 no lado
 * norte; a Raiz do Curupira fica no chão do oco; um tronco 2×2 sobe até a copa. As trilhas de pegadas não saem
 * daqui (o worldgen só escreve até ±16 blocos do chunk): a Raiz as desenha quando o chunk dela fica ativo
 * ({@link #placeTrails}).
 */
public class HollowTreeFeature implements Feature {
    public static final MapCodec<HollowTreeFeature> CODEC = MapCodec.unit(HollowTreeFeature::new);
    private static final int HOLLOW_HEIGHT = 3;

    /** Uma pegada planejada: onde fica e para onde aponta (para longe da árvore). */
    public record Footprint(BlockPos pos, Direction facing) {}

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        boolean jungle = level.getBiome(origin).is(BiomeTags.IS_JUNGLE) && !level.getBiome(origin).is(Biomes.DARK_FOREST);
        return placeTree(level, origin, random, jungle);
    }

    /** {@code base} = primeiro bloco de ar acima do chão; o canto noroeste da base 4×4. */
    public static boolean placeTree(WorldGenLevel level, BlockPos base, RandomSource random, boolean jungle) {
        for (int dx = 0; dx < 4; dx++) {
            for (int dz = 0; dz < 4; dz++) {
                if (!level.getBlockState(base.offset(dx, -1, dz)).is(BlockTags.SUBSTRATE_OVERWORLD)) return false;
            }
        }
        BlockState log = (jungle ? Blocks.JUNGLE_LOG : Blocks.DARK_OAK_LOG).defaultBlockState();
        BlockState leaves = (jungle ? Blocks.JUNGLE_LEAVES : Blocks.DARK_OAK_LEAVES).defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);
        int height = 8 + random.nextInt(5); // 8–12
        // base oca
        for (int y = 0; y < HOLLOW_HEIGHT + 1; y++) {
            for (int dx = 0; dx < 4; dx++) {
                for (int dz = 0; dz < 4; dz++) {
                    boolean inside = dx >= 1 && dx <= 2 && dz >= 1 && dz <= 2;
                    boolean opening = dz == 0 && dx == 1 && y < 2;
                    BlockPos p = base.offset(dx, y, dz);
                    if (y < HOLLOW_HEIGHT && (inside || opening)) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    else if (y < HOLLOW_HEIGHT || inside) level.setBlock(p, log, 2);
                    else level.setBlock(p, log, 2); // teto do oco
                }
            }
        }
        level.setBlock(base.offset(1, -1, 1), ModBlocks.CURUPIRA_ROOT.get().defaultBlockState(), 2);
        // tronco 2×2 até a copa
        for (int y = HOLLOW_HEIGHT + 1; y < height; y++) {
            for (int dx = 1; dx <= 2; dx++) {
                for (int dz = 1; dz <= 2; dz++) level.setBlock(base.offset(dx, y, dz), log, 2);
            }
        }
        // copa: esfera achatada de raio 4 em volta do topo
        BlockPos top = base.offset(1, height, 1);
        for (BlockPos p : BlockPos.betweenClosed(top.offset(-4, -3, -4), top.offset(5, 2, 5))) {
            double cx = p.getX() - (top.getX() + 0.5), cy = (p.getY() - top.getY()) * 1.6, cz = p.getZ() - (top.getZ() + 0.5);
            if (cx * cx + cy * cy + cz * cz <= 4.5 * 4.5 && level.getBlockState(p).canBeReplaced()) {
                level.setBlock(p, leaves, 2);
            }
        }
        return true;
    }

    /** Planeja 3–5 trilhas que saem da árvore: pegada a cada 2–3 blocos até 20–40 blocos, apontando para fora. */
    public static List<List<Footprint>> planTrails(BlockPos root, RandomSource random) {
        int count = 3 + random.nextInt(3);
        double start = random.nextDouble() * Math.PI * 2;
        List<List<Footprint>> trails = new ArrayList<>();
        for (int t = 0; t < count; t++) {
            double angle = start + t * (Math.PI * 2 / count) + (random.nextDouble() - 0.5) * 0.6;
            int length = 20 + random.nextInt(21);
            List<Footprint> trail = new ArrayList<>();
            // caminhada: começa a 5 blocos da árvore e anda 2–3 blocos por pegada, desviando pouco do rumo
            double x = root.getX() + 0.5 + Math.cos(angle) * 5, z = root.getZ() + 0.5 + Math.sin(angle) * 5;
            double heading = angle;
            while (Math.hypot(x - root.getX() - 0.5, z - root.getZ() - 0.5) <= length) {
                BlockPos pos = new BlockPos((int) Math.floor(x), root.getY(), (int) Math.floor(z));
                int dx = pos.getX() - root.getX(), dz = pos.getZ() - root.getZ();
                if (dx != 0 || dz != 0) trail.add(new Footprint(pos, Direction.getApproximateNearest(dx, 0, dz)));
                heading = Math.max(angle - 0.35, Math.min(angle + 0.35, heading + (random.nextDouble() - 0.5) * 0.3));
                double step = 2 + random.nextDouble();
                x += Math.cos(heading) * step;
                z += Math.sin(heading) * step;
            }
            if (trail.isEmpty() || Math.sqrt(trail.get(trail.size() - 1).pos().distSqr(root.atY(trail.get(trail.size() - 1).pos().getY()))) < 20) {
                t--; // trilha curta demais pelo arredondamento: sorteia de novo
                continue;
            }
            trails.add(trail);
        }
        return trails;
    }

    /** Desenha as trilhas no mundo (só onde o chunk está carregado): pegada no chão, sobre bloco firme. */
    public static int placeTrails(ServerLevel level, BlockPos root, RandomSource random) {
        int placed = 0;
        for (List<Footprint> trail : planTrails(root, random)) {
            for (Footprint f : trail) {
                if (!level.isLoaded(f.pos())) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, f.pos().getX(), f.pos().getZ());
                BlockPos at = new BlockPos(f.pos().getX(), y, f.pos().getZ());
                BlockState state = ModBlocks.CURUPIRA_FOOTPRINT.get().defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, f.facing());
                if (level.getBlockState(at).canBeReplaced() && level.getFluidState(at).isEmpty() && state.canSurvive(level, at)) {
                    level.setBlock(at, state, 2);
                    placed++;
                }
            }
        }
        return placed;
    }

    @Override
    public MapCodec<HollowTreeFeature> codec() {
        return CODEC;
    }
}
