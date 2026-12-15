package com.terrabrasilis.registry;

import net.minecraft.world.level.material.PushReaction;

import com.terrabrasilis.curupira.CurupiraFootprintBlock;
import com.terrabrasilis.curupira.CurupiraRootBlock;
import com.terrabrasilis.elemento.LavaCrustBlock;
import com.terrabrasilis.topazio.TopazClusterBlock;
import com.terrabrasilis.turmalina.TourmalineClusterBlock;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.ColoredFallingBlock;

import com.terrabrasilis.TerraBrasilis;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TerraBrasilis.MOD_ID);

    public static final DeferredBlock<Block> NIOBIUM_ORE = BLOCKS.registerSimpleBlock("niobium_ore",
            p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final DeferredBlock<Block> DEEPSLATE_NIOBIUM_ORE = BLOCKS.registerSimpleBlock("deepslate_niobium_ore",
            p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(4.5f, 3.0f).sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> RAW_NIOBIUM_BLOCK = BLOCKS.registerSimpleBlock("raw_niobium_block",
            metal(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> NIOBIUM_BLOCK = BLOCKS.registerSimpleBlock("niobium_block",
            metal(MapColor.METAL));
    public static final DeferredBlock<Block> NIOBIUM_STEEL_BLOCK = BLOCKS.registerSimpleBlock("niobium_steel_block",
            metal(MapColor.COLOR_BLUE));

    /** Rocha com Topázio: veio na pedra das montanhas; exige picareta de ferro. */
    public static final DeferredBlock<Block> TOPAZ_ORE = BLOCKS.registerSimpleBlock("topaz_ore",
            p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    /** Cristal de Topázio: brota da rocha, brilha (luz 4). */
    public static final DeferredBlock<TopazClusterBlock> TOPAZ_CLUSTER = BLOCKS.registerBlock("topaz_cluster", TopazClusterBlock::new,
            p -> p.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER)
                    .strength(1.5f).lightLevel(s -> 4).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> TOPAZ_BLOCK = BLOCKS.registerSimpleBlock("topaz_block",
            p -> p.mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.AMETHYST));

    /** Cristal de Turmalina: brota no fundo dos rios, pode ficar submerso, brilha (luz 4). */
    public static final DeferredBlock<TourmalineClusterBlock> TOURMALINE_CLUSTER = BLOCKS.registerBlock("tourmaline_cluster",
            TourmalineClusterBlock::new, p -> p.mapColor(MapColor.COLOR_CYAN).forceSolidOn().noOcclusion()
                    .sound(SoundType.AMETHYST_CLUSTER).strength(1.5f).lightLevel(s -> 4).pushReaction(PushReaction.POPPED));
    /** Cascalho com Turmalina: cai como cascalho; dropa uma turmalina. */
    public static final DeferredBlock<ColoredFallingBlock> TOURMALINE_GRAVEL = BLOCKS.registerBlock("tourmaline_gravel",
            p -> new ColoredFallingBlock(new ColorRGBA(-8356741), p), p -> p.mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.SNARE).strength(0.6f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> TOURMALINE_BLOCK = BLOCKS.registerSimpleBlock("tourmaline_block",
            p -> p.mapColor(MapColor.COLOR_CYAN).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.AMETHYST));

    /** Alexandrita: minério raro das cavernas verdejantes (picareta de ferro). */
    public static final DeferredBlock<Block> ALEXANDRITE_ORE = BLOCKS.registerSimpleBlock("alexandrite_ore",
            p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final DeferredBlock<Block> DEEPSLATE_ALEXANDRITE_ORE = BLOCKS.registerSimpleBlock("deepslate_alexandrite_ore",
            p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(4.5f, 3.0f).sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> ALEXANDRITE_BLOCK = BLOCKS.registerSimpleBlock("alexandrite_block",
            p -> p.mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.AMETHYST));

    /** Opala: minério dos biomas secos (savanas e badlands); picareta de ferro. */
    public static final DeferredBlock<Block> OPAL_ORE = BLOCKS.registerSimpleBlock("opal_ore",
            p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final DeferredBlock<Block> DEEPSLATE_OPAL_ORE = BLOCKS.registerSimpleBlock("deepslate_opal_ore",
            p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops().strength(4.5f, 3.0f).sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> OPAL_BLOCK = BLOCKS.registerSimpleBlock("opal_block",
            p -> p.mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.AMETHYST));

    /** Forja dos Quatro: funde as quatro versões elementais de uma peça na peça suprema. */
    public static final DeferredBlock<com.terrabrasilis.suprema.FourForgeBlock> FOUR_FORGE = BLOCKS.registerBlock("four_forge",
            com.terrabrasilis.suprema.FourForgeBlock::new,
            p -> p.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0f, 1200.0f).sound(SoundType.NETHERITE_BLOCK));

    /** Pegada do Curupira: aponta para longe da árvore dele; sem colisão, quebra na hora, não dropa. */
    public static final DeferredBlock<CurupiraFootprintBlock> CURUPIRA_FOOTPRINT = BLOCKS.registerBlock("curupira_footprint",
            CurupiraFootprintBlock::new, p -> p.mapColor(MapColor.DIRT).noCollision().instabreak().sound(SoundType.ROOTED_DIRT)
                    .noLootTable().pushReaction(PushReaction.POPPED).replaceable());
    /** Raiz do Curupira: chão do oco da Árvore Oca; inquebrável em sobrevivência. */
    public static final DeferredBlock<CurupiraRootBlock> CURUPIRA_ROOT = BLOCKS.registerBlock("curupira_root",
            CurupiraRootBlock::new, p -> p.mapColor(MapColor.WOOD).strength(-1.0f, 3600000.0f).sound(SoundType.ROOTS)
                    .noLootTable().isValidSpawn((s, l, pos, t) -> false));

    /** Caldeirão da Cuca: centro do covil e dono do estado da luta; inquebrável, sem item, sem drop. */
    public static final DeferredBlock<com.terrabrasilis.cuca.CucaCauldronBlock> CUCA_CAULDRON = BLOCKS.registerBlock("cuca_cauldron",
            com.terrabrasilis.cuca.CucaCauldronBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1.0f, 3600000.0f)
                    .sound(SoundType.NETHERITE_BLOCK).noLootTable().noOcclusion().lightLevel(s -> 7).isValidSpawn((s, l, pos, t) -> false));

    /** Cabeça da Cuca: o troféu de quem a venceu. */
    public static final DeferredBlock<com.terrabrasilis.cuca.CucaHeadBlock> CUCA_HEAD = BLOCKS.registerBlock("cuca_head",
            com.terrabrasilis.cuca.CucaHeadBlock::new, p -> p.mapColor(MapColor.COLOR_GREEN).strength(1.0f, 1200.0f).noOcclusion()
                    .sound(SoundType.BONE_BLOCK));

    /** Crosta de Lava: a lava parada esfriada pelas botas de água; racha e volta a ser lava. Sem item, sem drop. */
    public static final DeferredBlock<LavaCrustBlock> LAVA_CRUST = BLOCKS.registerBlock("lava_crust", LavaCrustBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.BASALT).lightLevel(s -> 3)
                    .noLootTable().pushReaction(PushReaction.IMMOVEABLE).isValidSpawn((s, l, pos, t) -> false));

    private ModBlocks() {}

    private static UnaryOperator<BlockBehaviour.Properties> metal(MapColor color) {
        return p -> p.mapColor(color).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(SoundType.METAL);
    }

    public static List<DeferredBlock<Block>> all() {
        return List.of(NIOBIUM_ORE, DEEPSLATE_NIOBIUM_ORE, RAW_NIOBIUM_BLOCK, NIOBIUM_BLOCK, NIOBIUM_STEEL_BLOCK);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
