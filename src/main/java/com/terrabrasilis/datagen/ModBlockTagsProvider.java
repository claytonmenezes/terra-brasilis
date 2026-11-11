package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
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
        tag(BlockTags.BEACON_BASE_BLOCKS).add(key(ModBlocks.NIOBIUM_STEEL_BLOCK));
    }

    private static <T> net.minecraft.resources.ResourceKey<T> key(net.minecraft.core.Holder<T> holder) {
        return holder.unwrapKey().orElseThrow();
    }
}
