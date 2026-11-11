package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        ModBlocks.all().forEach(b -> blocks.createTrivialCube(b.get()));
        items.generateFlatItem(ModItems.RAW_NIOBIUM.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.NIOBIUM_INGOT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.NIOBIUM_STEEL_INGOT.get(), ModelTemplates.FLAT_ITEM);
        ModItems.NIOBIUM_STEEL_TOOLS.forEach(i -> items.generateFlatItem(i.get(), ModelTemplates.FLAT_HANDHELD_ITEM));
        items.generateFlatItem(ModItems.SACI_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.SACI_HAT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.SIEVE.get(), ModelTemplates.FLAT_ITEM);
        ModItems.NIOBIUM_STEEL_ARMOR.forEach(i -> items.generateFlatItem(i.get(), ModelTemplates.FLAT_ITEM));
    }
}
