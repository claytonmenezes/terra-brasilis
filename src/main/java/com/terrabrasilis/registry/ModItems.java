package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TerraBrasilis.MOD_ID);

    public static final DeferredItem<Item> RAW_NIOBIUM = ITEMS.registerSimpleItem("raw_niobium");
    public static final DeferredItem<Item> NIOBIUM_INGOT = ITEMS.registerSimpleItem("niobium_ingot");
    public static final DeferredItem<Item> NIOBIUM_STEEL_INGOT = ITEMS.registerSimpleItem("niobium_steel_ingot");

    public static final DeferredItem<BlockItem> NIOBIUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.NIOBIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NIOBIUM_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_NIOBIUM_ORE);
    public static final DeferredItem<BlockItem> RAW_NIOBIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.RAW_NIOBIUM_BLOCK);
    public static final DeferredItem<BlockItem> NIOBIUM_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.NIOBIUM_BLOCK);
    public static final DeferredItem<BlockItem> NIOBIUM_STEEL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.NIOBIUM_STEEL_BLOCK);

    private ModItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
