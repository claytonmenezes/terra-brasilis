package com.terrabrasilis.registry;

import net.minecraft.world.food.FoodProperties;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.niobio.NiobiumArmorItem;
import com.terrabrasilis.suprema.SupremeArmorItem;
import com.terrabrasilis.niobio.NiobiumMaterials;
import com.terrabrasilis.saci.SaciBottleItem;
import com.terrabrasilis.saci.SaciHatItem;
import com.terrabrasilis.saci.SieveItem;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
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
    public static final DeferredItem<Item> TOPAZ = ITEMS.registerSimpleItem("topaz");
    public static final DeferredItem<BlockItem> TOPAZ_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.TOPAZ_ORE);
    public static final DeferredItem<BlockItem> TOPAZ_CLUSTER = ITEMS.registerSimpleBlockItem(ModBlocks.TOPAZ_CLUSTER);
    public static final DeferredItem<BlockItem> TOPAZ_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TOPAZ_BLOCK);
    public static final DeferredItem<Item> TOURMALINE = ITEMS.registerSimpleItem("tourmaline");
    public static final DeferredItem<BlockItem> TOURMALINE_CLUSTER = ITEMS.registerSimpleBlockItem(ModBlocks.TOURMALINE_CLUSTER);
    public static final DeferredItem<BlockItem> TOURMALINE_GRAVEL = ITEMS.registerSimpleBlockItem(ModBlocks.TOURMALINE_GRAVEL);
    public static final DeferredItem<BlockItem> TOURMALINE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TOURMALINE_BLOCK);
    public static final DeferredItem<Item> ALEXANDRITE = ITEMS.registerSimpleItem("alexandrite");
    public static final DeferredItem<BlockItem> ALEXANDRITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.ALEXANDRITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ALEXANDRITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_ALEXANDRITE_ORE);
    public static final DeferredItem<BlockItem> ALEXANDRITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.ALEXANDRITE_BLOCK);
    public static final DeferredItem<Item> OPAL = ITEMS.registerSimpleItem("opal");
    public static final DeferredItem<BlockItem> OPAL_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.OPAL_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_OPAL_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_OPAL_ORE);
    public static final DeferredItem<BlockItem> OPAL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.OPAL_BLOCK);
    public static final DeferredItem<BlockItem> FOUR_FORGE = ITEMS.registerSimpleBlockItem(ModBlocks.FOUR_FORGE);
    /** Olho do Boitatá: molde da infusão de fogo na mesa de ferraria. */
    public static final DeferredItem<Item> BOITATA_EYE = ITEMS.registerItem("boitata_eye", Item::new,
            p -> p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    /** Cesta de Oferenda: presente da mata para o Curupira (não empilha); também dá pra comer (12 de fome). */
    public static final DeferredItem<Item> OFFERING_BASKET = ITEMS.registerSimpleItem("offering_basket", p -> p.stacksTo(1)
            .food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.6f).build()));
    /** Fumo de Corda: a oferenda que a Matinta Pereira cobra (folhas torcidas sobre uma linha). */
    public static final DeferredItem<Item> ROPE_TOBACCO = ITEMS.registerSimpleItem("rope_tobacco", p -> p.stacksTo(16));
    /** Semente do Curupira: molde da infusão da mata na mesa de ferraria. */
    public static final DeferredItem<Item> CURUPIRA_SEED = ITEMS.registerItem("curupira_seed", Item::new,
            p -> p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    /** Pena da Matinta: molde da infusão do ar na mesa de ferraria. */
    public static final DeferredItem<Item> MATINTA_FEATHER = ITEMS.registerItem("matinta_feather", Item::new,
            p -> p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    /** Pente da Iara: molde da infusão de água na mesa de ferraria. */
    public static final DeferredItem<Item> IARA_COMB = ITEMS.registerItem("iara_comb", Item::new,
            p -> p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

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
    public static final DeferredItem<NiobiumArmorItem> NIOBIUM_STEEL_HELMET = ITEMS.registerItem("niobium_steel_helmet",
            NiobiumArmorItem::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.HELMET));
    public static final DeferredItem<NiobiumArmorItem> NIOBIUM_STEEL_CHESTPLATE = ITEMS.registerItem("niobium_steel_chestplate",
            NiobiumArmorItem::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.CHESTPLATE));
    public static final DeferredItem<NiobiumArmorItem> NIOBIUM_STEEL_LEGGINGS = ITEMS.registerItem("niobium_steel_leggings",
            NiobiumArmorItem::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.LEGGINGS));
    public static final DeferredItem<NiobiumArmorItem> NIOBIUM_STEEL_BOOTS = ITEMS.registerItem("niobium_steel_boots",
            NiobiumArmorItem::new, p -> p.humanoidArmor(NiobiumMaterials.ARMOR, ArmorType.BOOTS));

    /** Bússola da Cuca: bússola + Coração dos Quatro na mesa de ferraria; aponta para o covil e acorda a Cuca. */
    public static final DeferredItem<com.terrabrasilis.cuca.CucaCompassItem> CUCA_COMPASS = ITEMS.registerItem("cuca_compass",
            com.terrabrasilis.cuca.CucaCompassItem::new, p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    /** Escama da Cuca: 6 a 8 por vitória; ingrediente das recompensas supremas. Não queima. */
    public static final DeferredItem<Item> CUCA_SCALE = ITEMS.registerItem("cuca_scale", Item::new,
            p -> p.rarity(Rarity.EPIC).fireResistant());
    /** Cabeça da Cuca: o troféu. */
    public static final DeferredItem<BlockItem> CUCA_HEAD = ITEMS.registerSimpleBlockItem(ModBlocks.CUCA_HEAD,
            p -> p.rarity(Rarity.EPIC).fireResistant());

    /** Coração dos Quatro: o catalisador da fusão; um por peça suprema. */
    public static final DeferredItem<Item> HEART_OF_THE_FOUR = ITEMS.registerItem("heart_of_the_four", Item::new,
            p -> p.stacksTo(16).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final DeferredItem<SupremeArmorItem> SUPREME_HELMET = ITEMS.registerItem("supreme_helmet",
            SupremeArmorItem::new, p -> supreme(p, ArmorType.HELMET));
    public static final DeferredItem<SupremeArmorItem> SUPREME_CHESTPLATE = ITEMS.registerItem("supreme_chestplate",
            SupremeArmorItem::new, p -> supreme(p, ArmorType.CHESTPLATE));
    public static final DeferredItem<SupremeArmorItem> SUPREME_LEGGINGS = ITEMS.registerItem("supreme_leggings",
            SupremeArmorItem::new, p -> supreme(p, ArmorType.LEGGINGS));
    public static final DeferredItem<SupremeArmorItem> SUPREME_BOOTS = ITEMS.registerItem("supreme_boots",
            SupremeArmorItem::new, p -> supreme(p, ArmorType.BOOTS));
    /** As quatro peças supremas, na ordem elmo, peitoral, calças, botas (a mesma de NIOBIUM_STEEL_ARMOR). */
    public static final List<DeferredItem<SupremeArmorItem>> SUPREME_ARMOR = List.of(
            SUPREME_HELMET, SUPREME_CHESTPLATE, SUPREME_LEGGINGS, SUPREME_BOOTS);

    /** Não quebra (sem barra de desgaste), não queima e é épica. */
    private static Item.Properties supreme(Item.Properties p, ArmorType type) {
        return p.humanoidArmor(NiobiumMaterials.SUPREME_ARMOR, type).fireResistant().rarity(Rarity.EPIC)
                .component(DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE);
    }

    /** Facão: dano 5.5 (2.5 do tier + 2.0), velocidade 2.0; corta vegetação instantaneamente (inclusive teia). */
    public static final DeferredItem<Item> NIOBIUM_STEEL_MACHETE = ITEMS.registerItem("niobium_steel_machete",
            Item::new, p -> p.tool(NiobiumMaterials.TOOL, ModTags.Blocks.MACHETE_CUTTABLE, 2.0f, -2.0f, 0.0f)
                    .component(DataComponents.TOOL, new Tool(List.of(
                            Tool.Rule.deniesDrops(blocks().getOrThrow(BlockTags.INCORRECT_FOR_IRON_TOOL)),
                            Tool.Rule.minesAndDrops(blocks().getOrThrow(ModTags.Blocks.MACHETE_CUTTABLE), 120.0f)),
                            1.0f, 1, true)));

    public static final List<DeferredItem<Item>> NIOBIUM_STEEL_TOOLS = List.of(
            NIOBIUM_STEEL_SWORD, NIOBIUM_STEEL_SHOVEL, NIOBIUM_STEEL_PICKAXE, NIOBIUM_STEEL_AXE, NIOBIUM_STEEL_HOE,
            NIOBIUM_STEEL_MACHETE);
    public static final List<DeferredItem<NiobiumArmorItem>> NIOBIUM_STEEL_ARMOR = List.of(
            NIOBIUM_STEEL_HELMET, NIOBIUM_STEEL_CHESTPLATE, NIOBIUM_STEEL_LEGGINGS, NIOBIUM_STEEL_BOOTS);
    /** Todos os itens da árvore de upgrade do Aço de Nióbio (ferramentas + armadura + facão). */
    public static final List<DeferredItem<? extends Item>> NIOBIUM_STEEL_EQUIPMENT = List.of(
            NIOBIUM_STEEL_SWORD, NIOBIUM_STEEL_SHOVEL, NIOBIUM_STEEL_PICKAXE, NIOBIUM_STEEL_AXE, NIOBIUM_STEEL_HOE,
            NIOBIUM_STEEL_HELMET, NIOBIUM_STEEL_CHESTPLATE, NIOBIUM_STEEL_LEGGINGS, NIOBIUM_STEEL_BOOTS,
            NIOBIUM_STEEL_MACHETE);

    /** Gorro do Saci: recompensa por pegar o Saci. Acessório Curios de cabeça (tag curios:head). */
    public static final DeferredItem<SaciHatItem> SACI_HAT = ITEMS.registerItem("saci_hat", SaciHatItem::new,
            p -> p.stacksTo(1).equippable(EquipmentSlot.HEAD)); // também vai no slot de capacete

    /** Peneira: arremessada no Saci, captura-o. */
    public static final DeferredItem<SieveItem> SIEVE = ITEMS.registerItem("sieve", SieveItem::new, p -> p.stacksTo(16));

    /** Saci na Garrafa: guarda o Saci servo para viajar; usar num bloco o solta. */
    public static final DeferredItem<SaciBottleItem> SACI_BOTTLE = ITEMS.registerItem("saci_bottle", SaciBottleItem::new,
            p -> p.stacksTo(1));

    public static final DeferredItem<SpawnEggItem> SACI_SPAWN_EGG = ITEMS.registerItem("saci_spawn_egg",
            SpawnEggItem::new, p -> p.spawnEgg(ModEntities.SACI.get()));

    public static final DeferredItem<SpawnEggItem> BOITATA_SPAWN_EGG = ITEMS.registerItem("boitata_spawn_egg",
            SpawnEggItem::new, p -> p.spawnEgg(ModEntities.BOITATA.get()));
    public static final DeferredItem<SpawnEggItem> IARA_SPAWN_EGG = ITEMS.registerItem("iara_spawn_egg",
            SpawnEggItem::new, p -> p.spawnEgg(ModEntities.IARA.get()));
    public static final DeferredItem<SpawnEggItem> CURUPIRA_SPAWN_EGG = ITEMS.registerItem("curupira_spawn_egg",
            SpawnEggItem::new, p -> p.spawnEgg(ModEntities.CURUPIRA.get()));
    public static final DeferredItem<SpawnEggItem> MATINTA_SPAWN_EGG = ITEMS.registerItem("matinta_spawn_egg",
            SpawnEggItem::new, p -> p.spawnEgg(ModEntities.MATINTA.get()));

    private ModItems() {}

    private static HolderGetter<Block> blocks() {
        return BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
