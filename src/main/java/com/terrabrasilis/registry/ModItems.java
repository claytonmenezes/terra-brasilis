package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.niobio.NiobiumMaterials;
import java.util.List;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.equipment.ArmorType;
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

    // Equipamento de Aço de Nióbio. Modificadores por tipo = os do ferro vanilla.
    public static final DeferredItem<Item> NIOBIUM_STEEL_SWORD = ITEMS.registerItem("niobium_steel_sword",
            Item::new, p -> p.sword(NiobiumMaterials.TOOL, 3.0f, -2.4f));
    public static final DeferredItem<Item> NIOBIUM_STEEL_SHOVEL = ITEMS.registerItem("niobium_steel_shovel",
            Item::new, p -> p.shovel(NiobiumMaterials.TOOL, 1.5f, -3.0f));
    public static final DeferredItem<Item> NIOBIUM_STEEL_PICKAXE = ITEMS.registerItem("niobium_steel_pickaxe",
            Item::new, p -> p.pickaxe(NiobiumMaterials.TOOL, 1.0f, -2.8f));
    public static final DeferredItem<Item> NIOBIUM_STEEL_AXE = ITEMS.registerItem("niobium_steel_axe",
            Item::new, p -> p.axe(NiobiumMaterials.TOOL, 6.0f, -3.1f));
    public static final DeferredItem<Item> NIOBIUM_STEEL_HOE = ITEMS.registerItem("niobium_steel_hoe",
            Item::new, p -> p.hoe(NiobiumMaterials.TOOL, -2.0f, -1.0f));
    public static final DeferredItem<Item> NIOBIUM_STEEL_HELMET = ITEMS.registerItem("niobium_steel_helmet",
            Item::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.HELMET));
    public static final DeferredItem<Item> NIOBIUM_STEEL_CHESTPLATE = ITEMS.registerItem("niobium_steel_chestplate",
            Item::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.CHESTPLATE));
    public static final DeferredItem<Item> NIOBIUM_STEEL_LEGGINGS = ITEMS.registerItem("niobium_steel_leggings",
            Item::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.LEGGINGS));
    public static final DeferredItem<Item> NIOBIUM_STEEL_BOOTS = ITEMS.registerItem("niobium_steel_boots",
            Item::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.BOOTS));

    public static final List<DeferredItem<Item>> NIOBIUM_STEEL_TOOLS = List.of(
            NIOBIUM_STEEL_SWORD, NIOBIUM_STEEL_SHOVEL, NIOBIUM_STEEL_PICKAXE, NIOBIUM_STEEL_AXE, NIOBIUM_STEEL_HOE);
    public static final List<DeferredItem<Item>> NIOBIUM_STEEL_ARMOR = List.of(
            NIOBIUM_STEEL_HELMET, NIOBIUM_STEEL_CHESTPLATE, NIOBIUM_STEEL_LEGGINGS, NIOBIUM_STEEL_BOOTS);
    /** Todos os itens da árvore de upgrade do Aço de Nióbio (ferramentas + armadura + facão). */
    public static final List<DeferredItem<? extends Item>> NIOBIUM_STEEL_EQUIPMENT = List.of(
            NIOBIUM_STEEL_SWORD, NIOBIUM_STEEL_SHOVEL, NIOBIUM_STEEL_PICKAXE, NIOBIUM_STEEL_AXE, NIOBIUM_STEEL_HOE,
            NIOBIUM_STEEL_HELMET, NIOBIUM_STEEL_CHESTPLATE, NIOBIUM_STEEL_LEGGINGS, NIOBIUM_STEEL_BOOTS);

    private ModItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
