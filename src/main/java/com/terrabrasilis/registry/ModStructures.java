package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.cuca.CucaLairPiece;
import com.terrabrasilis.cuca.CucaLairStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Estruturas do mod. A definição e a distribuição são JSON em {@code data/terrabrasilis/worldgen/structure(_set)}. */
public final class ModStructures {
    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, TerraBrasilis.MOD_ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<CucaLairStructure>> CUCA_LAIR =
            TYPES.register("cuca_lair", () -> () -> CucaLairStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> CUCA_LAIR_PIECE =
            PIECES.register("cuca_lair", () -> CucaLairPiece::new);

    /** A estrutura no registro de dados (para localizar o covil). */
    public static final ResourceKey<Structure> CUCA_LAIR_KEY = ResourceKey.create(Registries.STRUCTURE, TerraBrasilis.id("cuca_lair"));

    /** A distribuição dos covis (grade fina; quem escolhe é {@link CucaLairStructure}). */
    public static final ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> CUCA_LAIRS_KEY =
            ResourceKey.create(Registries.STRUCTURE_SET, TerraBrasilis.id("cuca_lairs"));

    private ModStructures() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        PIECES.register(modBus);
    }
}
