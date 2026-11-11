package com.terrabrasilis.registry;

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
