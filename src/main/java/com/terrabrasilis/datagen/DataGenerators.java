package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.data.loot.LootTableProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class DataGenerators {
    private DataGenerators() {}

    /** Entradas de registro de datapack: loot tables, receitas, worldgen. */
    @SubscribeEvent
    static void onGatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.gatherFor(TerraBrasilis.MOD_ID)
                .lootTable(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK))
                .recipe(ModRecipeProvider::new)
                .add(Registries.FEATURE, ModWorldGen::features)
                .add(Registries.PLACED_FEATURE, ModWorldGen::placedFeatures)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldGen::biomeModifiers);
    }

    /** Assets e tags. */
    @SubscribeEvent
    static void onGatherData(GatherDataEvent.Client event) {
        event.createProvider(ModModelProvider::new);
        event.createProvider(ModEquipmentAssetProvider::new);
        event.createProvider(ModBlockTagsProvider::new);
        event.createProvider(ModItemTagsProvider::new);
        event.createProvider(ModEntityTagsProvider::new);
        event.createProvider(ModLangProviders.PtBr::new);
        event.createProvider(ModLangProviders.EnUs::new);
        event.createProvider(ModLootModifierProvider::new);
    }
}
