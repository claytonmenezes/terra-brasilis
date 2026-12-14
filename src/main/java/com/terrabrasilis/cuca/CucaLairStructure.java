package com.terrabrasilis.cuca;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.registry.ModStructures;
import com.terrabrasilis.registry.ModTags;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

/**
 * O covil da Cuca: casebre na superfície do pântano dela e o salão {@link CucaLair#DEPTH} blocos abaixo.
 *
 * <p>Os pântanos dela são pequenos e estreitos, e a grade aleatória comum deixava metade deles sem covil. Por isso a
 * grade é fina (um candidato a cada poucos chunks) e esta classe escolhe: de todos os candidatos que caem dentro do
 * pântano, só fica o de menor sorteio num raio de {@link #EXCLUSION_CHUNKS} chunks. Resultado: todo pântano que
 * contém um candidato tem pelo menos um covil, e dois covis nunca ficam a menos desse raio um do outro.</p>
 */
public class CucaLairStructure extends Structure {
    public static final MapCodec<CucaLairStructure> CODEC = simpleCodec(CucaLairStructure::new);
    /** Raio (em chunks) dentro do qual só um candidato vira covil. */
    public static final int EXCLUSION_CHUNKS = 24;
    /** Altura em que o bioma do candidato é lido (a mesma que o jogo usa para validar a estrutura). */
    private static final int BIOME_Y = 64;

    public CucaLairStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        if (!inSwamp(context.biomeResolver(), chunk)) return Optional.empty();
        var set = context.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET).get(ModStructures.CUCA_LAIRS_KEY).orElse(null);
        if (set != null && set.value().placement() instanceof RandomSpreadStructurePlacement spread
                && !isChosen(context.biomeResolver(), spread, context.seed(), chunk)) {
            return Optional.empty();
        }
        int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
        return Optional.of(new GenerationStub(new BlockPos(x, BIOME_Y, z), builder -> {
            // o casebre fica sobre o poço (ao sul do salão): é a superfície de lá que decide a altura
            int surface = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                    context.heightAccessor(), context.randomState());
            builder.addPiece(new CucaLairPiece(new BlockPos(x, surface - CucaLair.DEPTH, z - CucaLair.SHAFT_Z)));
        }));
    }

    public static boolean inSwamp(BiomeResolver biomes, ChunkPos chunk) {
        return biomes.getNoiseBiome(QuartPos.fromBlock(chunk.getMiddleBlockX()), QuartPos.fromBlock(BIOME_Y),
                QuartPos.fromBlock(chunk.getMiddleBlockZ())).is(ModTags.Biomes.IS_CUCA_SWAMP);
    }

    /** O sorteio de um candidato: quem tem o menor, entre os vizinhos dentro do pântano, fica com o covil. */
    static long mark(long seed, ChunkPos chunk) {
        return Mth.getSeed(chunk.x(), 77120914, chunk.z()) ^ seed;
    }

    static boolean beats(long seed, ChunkPos a, ChunkPos b) {
        long ma = mark(seed, a), mb = mark(seed, b);
        return ma != mb ? ma < mb : ChunkPos.pack(a.x(), a.z()) < ChunkPos.pack(b.x(), b.z());
    }

    /** Este candidato vence todos os outros candidatos do pântano a até {@link #EXCLUSION_CHUNKS} chunks? */
    public static boolean isChosen(BiomeResolver biomes, RandomSpreadStructurePlacement spread, long seed, ChunkPos chunk) {
        int cells = EXCLUSION_CHUNKS / spread.spacing() + 1;
        for (int dx = -cells; dx <= cells; dx++) {
            for (int dz = -cells; dz <= cells; dz++) {
                ChunkPos other = spread.getPotentialStructureChunk(seed, chunk.x() + dx * spread.spacing(), chunk.z() + dz * spread.spacing());
                if (other.equals(chunk)) continue;
                if (Math.max(Math.abs(other.x() - chunk.x()), Math.abs(other.z() - chunk.z())) > EXCLUSION_CHUNKS) continue;
                if (beats(seed, other, chunk) && inSwamp(biomes, other)) return false;
            }
        }
        return true;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CUCA_LAIR.get();
    }
}
