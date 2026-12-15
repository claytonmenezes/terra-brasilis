package com.terrabrasilis.cuca;

import com.terrabrasilis.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * A peça única do covil no mundo: guarda a origem (centro do salão, na camada do chão) e desenha a planta de
 * {@link CucaLair}, chunk a chunk (cada chamada só escreve dentro do recorte que recebe).
 */
public class CucaLairPiece extends StructurePiece {
    private final BlockPos origin;

    public CucaLairPiece(BlockPos origin) {
        super(ModStructures.CUCA_LAIR_PIECE.get(), 0, boxAround(origin));
        this.origin = origin;
    }

    public CucaLairPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.CUCA_LAIR_PIECE.get(), tag);
        this.origin = new BlockPos(tag.getIntOr("ox", 0), tag.getIntOr("oy", 0), tag.getIntOr("oz", 0));
    }

    /** Tudo o que a planta ocupa: o bloco do salão, o poço ao sul e o casebre com o telhado. */
    public static BoundingBox boxAround(BlockPos origin) {
        return new BoundingBox(origin.getX() - CucaLair.SHELL, origin.getY() - 8, origin.getZ() - CucaLair.SHELL,
                origin.getX() + CucaLair.SHELL, origin.getY() + CucaLair.DEPTH + 10, origin.getZ() + CucaLair.SHAFT_Z + 6);
    }

    public BlockPos origin() {
        return origin;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("ox", origin.getX());
        tag.putInt("oy", origin.getY());
        tag.putInt("oz", origin.getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBox, ChunkPos chunkPos, BlockPos referencePos) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        CucaLair.build((x, y, z, state) -> {
            pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
            if (chunkBox.isInside(pos)) level.setBlock(pos, state, 2);
        });
    }
}
