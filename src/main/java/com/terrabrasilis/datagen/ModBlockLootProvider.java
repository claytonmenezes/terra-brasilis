package com.terrabrasilis.datagen;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import java.util.Set;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    protected void generate() {
        add(ModBlocks.NIOBIUM_ORE.get(), b -> createOreDrop(b, ModItems.RAW_NIOBIUM.get()));
        add(ModBlocks.DEEPSLATE_NIOBIUM_ORE.get(), b -> createOreDrop(b, ModItems.RAW_NIOBIUM.get()));
        dropSelf(ModBlocks.RAW_NIOBIUM_BLOCK.get());
        dropSelf(ModBlocks.NIOBIUM_BLOCK.get());
        dropSelf(ModBlocks.NIOBIUM_STEEL_BLOCK.get());
        add(ModBlocks.TOPAZ_ORE.get(), b -> createOreDrop(b, ModItems.TOPAZ.get()));
        dropSelf(ModBlocks.TOPAZ_BLOCK.get());
        // cristal: Toque Suave → o cristal; picareta → 2 a 4 (+ Fortuna); outra coisa → 1
        HolderGetter<Enchantment> enchantments = output.lookup(Registries.ENCHANTMENT);
        HolderGetter<Item> items = output.lookup(Registries.ITEM);
        add(ModBlocks.TOPAZ_CLUSTER.get(), b -> createSilkTouchDispatchTable(b,
                LootItem.lootTableItem(ModItems.TOPAZ.get())
                        .apply(SetItemCountFunction.setCount(Holder.direct(
                                new UniformGenerator(ContextIntProviders.exactly(2), ContextIntProviders.exactly(4)))))
                        .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))
                        .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, ItemTags.CLUSTER_MAX_HARVESTABLES)))
                        .otherwise(applyExplosionDecay(b, LootItem.lootTableItem(ModItems.TOPAZ.get())))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList();
    }
}
