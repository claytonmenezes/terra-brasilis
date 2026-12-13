package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        ModBlocks.all().forEach(b -> {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(b));
            tag(BlockTags.NEEDS_IRON_TOOL).add(key(b));
        });
        tag(ModTags.Blocks.ORES_NIOBIUM).add(key(ModBlocks.NIOBIUM_ORE), key(ModBlocks.DEEPSLATE_NIOBIUM_ORE));
        tag(BlockTags.ORES).addTag(ModTags.Blocks.ORES_NIOBIUM);
        tag(ModTags.Blocks.ORES_IN_GROUND_STONE).add(key(ModBlocks.NIOBIUM_ORE));
        tag(ModTags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(key(ModBlocks.DEEPSLATE_NIOBIUM_ORE));
        tag(ModTags.Blocks.STORAGE_BLOCKS_RAW_NIOBIUM).add(key(ModBlocks.RAW_NIOBIUM_BLOCK));
        tag(ModTags.Blocks.STORAGE_BLOCKS_NIOBIUM).add(key(ModBlocks.NIOBIUM_BLOCK));
        tag(ModTags.Blocks.STORAGE_BLOCKS_NIOBIUM_STEEL).add(key(ModBlocks.NIOBIUM_STEEL_BLOCK));
        tag(ModTags.Blocks.C_STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_RAW_NIOBIUM)
                .addTag(ModTags.Blocks.STORAGE_BLOCKS_NIOBIUM).addTag(ModTags.Blocks.STORAGE_BLOCKS_NIOBIUM_STEEL);
        tag(ModTags.Blocks.MACHETE_CUTTABLE).addTag(BlockTags.LEAVES).addTag(BlockTags.REPLACEABLE_BY_TREES)
                .add(key(Blocks.VINE), key(Blocks.COBWEB), key(Blocks.SHORT_GRASS), key(Blocks.TALL_GRASS),
                        key(Blocks.FERN), key(Blocks.LARGE_FERN), key(Blocks.BUSH), key(Blocks.SHORT_DRY_GRASS),
                        key(Blocks.TALL_DRY_GRASS), key(Blocks.CAVE_VINES), key(Blocks.CAVE_VINES_PLANT),
                        key(Blocks.WEEPING_VINES), key(Blocks.WEEPING_VINES_PLANT), key(Blocks.TWISTING_VINES),
                        key(Blocks.TWISTING_VINES_PLANT), key(Blocks.GLOW_LICHEN));
        tag(BlockTags.BEACON_BASE_BLOCKS).add(key(ModBlocks.NIOBIUM_STEEL_BLOCK));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(ModBlocks.TOPAZ_ORE), key(ModBlocks.TOPAZ_CLUSTER), key(ModBlocks.TOPAZ_BLOCK));
        tag(BlockTags.NEEDS_IRON_TOOL).add(key(ModBlocks.TOPAZ_ORE), key(ModBlocks.TOPAZ_BLOCK));
        tag(ModTags.Blocks.ORES_TOPAZ).add(key(ModBlocks.TOPAZ_ORE));
        tag(BlockTags.ORES).addTag(ModTags.Blocks.ORES_TOPAZ);
        tag(ModTags.Blocks.ORES_IN_GROUND_STONE).add(key(ModBlocks.TOPAZ_ORE));
        tag(ModTags.Blocks.STORAGE_BLOCKS_TOPAZ).add(key(ModBlocks.TOPAZ_BLOCK));
        tag(ModTags.Blocks.C_STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_TOPAZ);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(ModBlocks.ALEXANDRITE_ORE), key(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE), key(ModBlocks.ALEXANDRITE_BLOCK));
        tag(BlockTags.NEEDS_IRON_TOOL).add(key(ModBlocks.ALEXANDRITE_ORE), key(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE), key(ModBlocks.ALEXANDRITE_BLOCK));
        tag(ModTags.Blocks.ORES_ALEXANDRITE).add(key(ModBlocks.ALEXANDRITE_ORE), key(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE));
        tag(BlockTags.ORES).addTag(ModTags.Blocks.ORES_ALEXANDRITE);
        tag(ModTags.Blocks.ORES_IN_GROUND_STONE).add(key(ModBlocks.ALEXANDRITE_ORE));
        tag(ModTags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(key(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE));
        tag(ModTags.Blocks.STORAGE_BLOCKS_ALEXANDRITE).add(key(ModBlocks.ALEXANDRITE_BLOCK));
        tag(ModTags.Blocks.C_STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_ALEXANDRITE);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(ModBlocks.OPAL_ORE), key(ModBlocks.DEEPSLATE_OPAL_ORE), key(ModBlocks.OPAL_BLOCK));
        tag(BlockTags.NEEDS_IRON_TOOL).add(key(ModBlocks.OPAL_ORE), key(ModBlocks.DEEPSLATE_OPAL_ORE), key(ModBlocks.OPAL_BLOCK));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(ModBlocks.FOUR_FORGE));
        tag(BlockTags.NEEDS_IRON_TOOL).add(key(ModBlocks.FOUR_FORGE));
        tag(ModTags.Blocks.ORES_OPAL).add(key(ModBlocks.OPAL_ORE), key(ModBlocks.DEEPSLATE_OPAL_ORE));
        tag(BlockTags.ORES).addTag(ModTags.Blocks.ORES_OPAL);
        tag(ModTags.Blocks.ORES_IN_GROUND_STONE).add(key(ModBlocks.OPAL_ORE));
        tag(ModTags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(key(ModBlocks.DEEPSLATE_OPAL_ORE));
        tag(ModTags.Blocks.STORAGE_BLOCKS_OPAL).add(key(ModBlocks.OPAL_BLOCK));
        tag(ModTags.Blocks.C_STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_OPAL);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key(ModBlocks.TOURMALINE_CLUSTER), key(ModBlocks.TOURMALINE_BLOCK));
        tag(BlockTags.NEEDS_IRON_TOOL).add(key(ModBlocks.TOURMALINE_BLOCK));
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(key(ModBlocks.TOURMALINE_GRAVEL));
        tag(ModTags.Blocks.STORAGE_BLOCKS_TOURMALINE).add(key(ModBlocks.TOURMALINE_BLOCK));
        tag(ModTags.Blocks.C_STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_TOURMALINE);
    }

    private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> key(net.minecraft.world.level.block.Block block) {
        return key(block.builtInRegistryHolder());
    }

    private static <T> net.minecraft.resources.ResourceKey<T> key(net.minecraft.core.Holder<T> holder) {
        return holder.unwrapKey().orElseThrow();
    }
}
