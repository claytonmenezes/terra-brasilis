package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Items.NIOBIUM_STEEL_REPAIR).add(key(ModItems.NIOBIUM_STEEL_INGOT));
        tag(ModTags.Items.ORES_NIOBIUM).add(key(ModItems.NIOBIUM_ORE), key(ModItems.DEEPSLATE_NIOBIUM_ORE));
        tag(ModTags.Items.C_ORES).addTag(ModTags.Items.ORES_NIOBIUM);
        tag(ModTags.Items.RAW_MATERIALS_NIOBIUM).add(key(ModItems.RAW_NIOBIUM));
        tag(Tags.Items.RAW_MATERIALS).addTag(ModTags.Items.RAW_MATERIALS_NIOBIUM);
        tag(ModTags.Items.INGOTS_NIOBIUM).add(key(ModItems.NIOBIUM_INGOT));
        tag(ModTags.Items.INGOTS_NIOBIUM_STEEL).add(key(ModItems.NIOBIUM_STEEL_INGOT));
        tag(Tags.Items.INGOTS).addTag(ModTags.Items.INGOTS_NIOBIUM).addTag(ModTags.Items.INGOTS_NIOBIUM_STEEL);
        tag(ModTags.Items.STORAGE_BLOCKS_RAW_NIOBIUM).add(key(ModItems.RAW_NIOBIUM_BLOCK));
        tag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM).add(key(ModItems.NIOBIUM_BLOCK));
        tag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM_STEEL).add(key(ModItems.NIOBIUM_STEEL_BLOCK));
        tag(ModTags.Items.C_STORAGE_BLOCKS).addTag(ModTags.Items.STORAGE_BLOCKS_RAW_NIOBIUM)
                .addTag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM).addTag(ModTags.Items.STORAGE_BLOCKS_NIOBIUM_STEEL);
    }

    private static <T> net.minecraft.resources.ResourceKey<T> key(net.minecraft.core.Holder<T> holder) {
        return holder.unwrapKey().orElseThrow();
    }
}
