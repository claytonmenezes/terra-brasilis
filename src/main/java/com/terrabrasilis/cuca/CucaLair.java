package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

/**
 * A planta do covil da Cuca, em coordenadas locais: a origem é o centro do salão, na camada do chão (Y 0); o caldeirão
 * fica em (0, 1, 0). O salão é redondo, com quatro pilares (que tapam a visão) e quatro nichos nos cantos, um por
 * elemento. Um corredor ao sul leva à escada em caracol, que sobe até o casebre na superfície ({@link #DEPTH} acima).
 * A mesma planta serve à estrutura do mundo ({@link CucaLairPiece}) e aos testes.
 */
public final class CucaLair {
    /** Raio interno do salão. */
    public static final int ARENA_RADIUS = 17;
    /** Altura livre do salão (do chão ao teto). */
    public static final int ARENA_HEIGHT = 10;
    /** Meio lado do bloco maciço em que o salão é escavado. */
    public static final int SHELL = 22;
    /** Distância do centro ao meio de cada pilar (3×3). */
    public static final int PILLAR_DISTANCE = 9;
    /** Centro de cada nicho (5×5, {@link #NICHE_HEIGHT} de altura), nas diagonais. */
    public static final int NICHE_CENTER = 13;
    public static final int NICHE_HEIGHT = 4;
    /** Quantos blocos a superfície fica acima do chão do salão. */
    public static final int DEPTH = 24;
    /** Z do centro do poço da escada. */
    public static final int SHAFT_Z = 25;
    /** O vão da entrada (3 de largura, 3 de altura): é o que a luta tranca. */
    public static final int ENTRANCE_Z = ARENA_RADIUS + 1;

    /** Onde os blocos vão: o mundo (com corte por chunk), a arena de teste ou um mapa em memória. */
    @FunctionalInterface
    public interface Placer {
        void set(int x, int y, int z, BlockState state);
    }

    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    private CucaLair() {}

    /** Os quatro elementos, na ordem das fases, e o canto de cada nicho: fogo NE, água SE, mata SO, ar NO. */
    public static BlockPos nicheCenter(int index) {
        int sx = index == 0 || index == 1 ? 1 : -1;
        int sz = index == 1 || index == 2 ? 1 : -1;
        return new BlockPos(sx * NICHE_CENTER, 1, sz * NICHE_CENTER);
    }

    /** Centro (no chão) de cada pilar: norte, leste, sul, oeste. */
    public static BlockPos pillarCenter(int index) {
        Direction d = Direction.from2DDataValue((index + 2) & 3);
        return new BlockPos(d.getStepX() * PILLAR_DISTANCE, 1, d.getStepZ() * PILLAR_DISTANCE);
    }

    public static boolean insideArena(double x, double z) {
        return x * x + z * z <= (ARENA_RADIUS + 0.5) * (ARENA_RADIUS + 0.5);
    }

    /** O volume do salão (com os nichos) em volta de um caldeirão, para a luta saber quem está dentro. */
    public static AABB arenaBox(BlockPos cauldron) {
        return new AABB(cauldron.getX() - ARENA_RADIUS - 1, cauldron.getY() - 1, cauldron.getZ() - ARENA_RADIUS - 1,
                cauldron.getX() + ARENA_RADIUS + 2, cauldron.getY() + ARENA_HEIGHT, cauldron.getZ() + ARENA_RADIUS + 2);
    }

    public static void build(Placer out) {
        buildArena(out);
        buildShaft(out);
        buildHut(out);
    }

    /** O bloco maciço, o salão escavado, pilares, nichos, luzes, o caldeirão e o começo do corredor. */
    public static void buildArena(Placer out) {
        for (int x = -SHELL; x <= SHELL; x++) {
            for (int z = -SHELL; z <= SHELL; z++) {
                for (int y = -2; y <= ARENA_HEIGHT + 3; y++) out.set(x, y, z, wall(x, y, z));
            }
        }
        for (int x = -ARENA_RADIUS; x <= ARENA_RADIUS; x++) {
            for (int z = -ARENA_RADIUS; z <= ARENA_RADIUS; z++) {
                if (!insideArena(x, z)) continue;
                out.set(x, 0, z, floor(x, z));
                for (int y = 1; y <= ARENA_HEIGHT; y++) out.set(x, y, z, AIR);
                // sapo-luz no teto, numa grade, para o salão não ficar no breu
                if (Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0) out.set(x, ARENA_HEIGHT + 1, z, Blocks.VERDANT_FROGLIGHT.defaultBlockState());
            }
        }
        for (int i = 0; i < 4; i++) {
            BlockPos n = nicheCenter(i);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    out.set(n.getX() + dx, 0, n.getZ() + dz, nicheFloor(i));
                    for (int y = 1; y <= NICHE_HEIGHT; y++) out.set(n.getX() + dx, y, n.getZ() + dz, AIR);
                }
            }
            out.set(n.getX() + Integer.signum(n.getX()) * 2, 2, n.getZ() + Integer.signum(n.getZ()) * 2, nicheLight(i));
            BlockPos p = pillarCenter(i);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int y = 1; y <= ARENA_HEIGHT; y++) {
                        boolean core = dx == 0 && dz == 0;
                        out.set(p.getX() + dx, y, p.getZ() + dz, core ? Blocks.DARK_OAK_LOG.defaultBlockState()
                                : y == 5 && (dx == 0 || dz == 0) ? Blocks.OCHRE_FROGLIGHT.defaultBlockState()
                                : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                    }
                }
            }
        }
        // estrado do caldeirão
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) out.set(dx, 0, dz, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        }
        out.set(0, 1, 0, ModBlocks.CUCA_CAULDRON.get().defaultBlockState());
        // entrada: corredor de 3×3 do salão até a borda do bloco maciço
        for (int z = ARENA_RADIUS; z <= SHELL; z++) {
            for (int x = -1; x <= 1; x++) {
                out.set(x, 0, z, Blocks.MUD_BRICKS.defaultBlockState());
                for (int y = 1; y <= 3; y++) out.set(x, y, z, AIR);
            }
        }
    }

    /** Poço 5×5 com escada em caracol de lajes, do corredor até o piso do casebre. */
    public static void buildShaft(Placer out) {
        int top = DEPTH + 1;
        for (int x = -2; x <= 2; x++) {
            for (int z = SHAFT_Z - 2; z <= SHAFT_Z + 2; z++) {
                boolean rim = Math.abs(x) == 2 || Math.abs(z - SHAFT_Z) == 2;
                boolean core = x == 0 && z == SHAFT_Z;
                for (int y = -1; y <= top; y++) {
                    out.set(x, y, z, y <= 0 || rim ? Blocks.MUD_BRICKS.defaultBlockState()
                            : core ? Blocks.DARK_OAK_LOG.defaultBlockState() : AIR);
                }
            }
        }
        // porta do poço para o corredor (lado norte)
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) out.set(x, y, SHAFT_Z - 2, AIR);
        }
        // caracol: 8 casas em volta do miolo, meio bloco por casa; começa ao lado da porta
        int[][] ring = {{-1, -1}, {-1, 0}, {-1, 1}, {0, 1}, {1, 1}, {1, 0}, {1, -1}, {0, -1}};
        for (int step = 1; step <= top * 2; step++) {
            int[] c = ring[step % 8];
            int y = 1 + (step - 1) / 2;
            if (y > top) break;
            out.set(c[0], y, SHAFT_Z + c[1], Blocks.DARK_OAK_SLAB.defaultBlockState()
                    .setValue(SlabBlock.TYPE, step % 2 == 1 ? SlabType.BOTTOM : SlabType.TOP));
        }
    }

    /** Casebre torto sobre palafitas, em cima do poço: piso um bloco acima da superfície, paredes, telhado e luz. */
    public static void buildHut(Placer out) {
        int floorY = DEPTH + 1;
        BlockState planks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();
        for (int x = -4; x <= 4; x++) {
            for (int z = SHAFT_Z - 4; z <= SHAFT_Z + 4; z++) {
                int dz = z - SHAFT_Z;
                boolean edge = Math.abs(x) == 4 || Math.abs(dz) == 4;
                boolean corner = Math.abs(x) == 4 && Math.abs(dz) == 4;
                boolean well = Math.abs(x) <= 1 && Math.abs(dz) <= 1;
                if (!well) out.set(x, floorY, z, planks);
                if (corner) {
                    for (int y = floorY - 8; y <= floorY + 4; y++) out.set(x, y, z, log); // palafita e esteio
                } else if (edge) {
                    boolean door = dz == -4 && x == 3;
                    boolean window = (x == 0 || dz == 0) && !door;
                    for (int y = floorY + 1; y <= floorY + 4; y++) {
                        boolean open = (door && y <= floorY + 2) || (window && y == floorY + 2);
                        out.set(x, y, z, open ? AIR : y == floorY + 4 ? log.setValue(RotatedPillarBlock.AXIS, Math.abs(x) == 4 ? Direction.Axis.Z : Direction.Axis.X)
                                : (x + z + y) % 5 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : planks);
                    }
                } else {
                    for (int y = floorY + 1; y <= floorY + 4; y++) out.set(x, y, z, AIR);
                }
            }
        }
        // telhado torto: quatro camadas que encolhem e escorregam para leste
        for (int layer = 0; layer < 4; layer++) {
            int half = 5 - layer, shift = layer / 2;
            for (int x = -half + shift; x <= half + shift; x++) {
                for (int z = SHAFT_Z - half; z <= SHAFT_Z + half; z++) {
                    out.set(x, floorY + 5 + layer, z, layer == 3 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
                }
            }
        }
        out.set(-3, floorY + 1, SHAFT_Z + 3, Blocks.CAULDRON.defaultBlockState());
        out.set(3, floorY + 1, SHAFT_Z + 3, Blocks.SOUL_LANTERN.defaultBlockState());
        out.set(-3, floorY + 3, SHAFT_Z - 3, Blocks.COBWEB.defaultBlockState());
        // degrau da porta
        out.set(3, floorY, SHAFT_Z - 5, Blocks.DARK_OAK_SLAB.defaultBlockState());
    }

    private static BlockState wall(int x, int y, int z) {
        int h = Math.floorMod(x * 31 + y * 17 + z * 13 + x * z, 11);
        return h == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                : h <= 2 ? Blocks.MUD_BRICKS.defaultBlockState()
                : h == 3 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
    }

    private static BlockState floor(int x, int z) {
        int ring = (int) Math.round(Math.sqrt(x * x + z * z));
        return ring == ARENA_RADIUS || ring == 6 ? Blocks.MUD_BRICKS.defaultBlockState() : Blocks.PACKED_MUD.defaultBlockState();
    }

    private static BlockState nicheFloor(int element) {
        return Blocks.DYED_TERRACOTTA.pick(switch (element) {
            case 0 -> DyeColor.ORANGE;
            case 1 -> DyeColor.BLUE;
            case 2 -> DyeColor.GREEN;
            default -> DyeColor.WHITE;
        }).defaultBlockState();
    }

    private static BlockState nicheLight(int element) {
        return (switch (element) {
            case 0 -> Blocks.SHROOMLIGHT;
            case 1 -> Blocks.SEA_LANTERN;
            case 2 -> Blocks.VERDANT_FROGLIGHT;
            default -> Blocks.PEARLESCENT_FROGLIGHT;
        }).defaultBlockState();
    }
}
