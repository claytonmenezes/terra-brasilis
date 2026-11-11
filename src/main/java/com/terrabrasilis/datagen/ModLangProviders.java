package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Traduções. pt_br é o idioma principal; en_us mantém as mesmas chaves. */
public final class ModLangProviders {
    private ModLangProviders() {}

    public static final class PtBr extends LanguageProvider {
        public PtBr(PackOutput output) {
            super(output, TerraBrasilis.MOD_ID, "pt_br");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.terrabrasilis.main", "Terra Brasilis");
            add("key.category.terrabrasilis.main", "Terra Brasilis");
            add("key.terrabrasilis.dash", "Dash do redemoinho (Gorro do Saci)");
            addItem(ModItems.NIOBIUM_ORE, "Minério de Nióbio");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Minério de Nióbio de Ardósia");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Bloco de Nióbio Bruto");
            addItem(ModItems.NIOBIUM_BLOCK, "Bloco de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Bloco de Aço de Nióbio");
            addItem(ModItems.TOPAZ, "Topázio");
            addItem(ModItems.TOPAZ_ORE, "Rocha com Topázio");
            addItem(ModItems.TOPAZ_CLUSTER, "Cristal de Topázio");
            addItem(ModItems.TOPAZ_BLOCK, "Bloco de Topázio");
            addItem(ModItems.BOITATA_EYE, "Olho do Boitatá");
            add("element.terrabrasilis.fire", "Ígneo");
            add("message.terrabrasilis.forest_wrath", "A mata está furiosa…");
            add("entity.terrabrasilis.boitata", "Boitatá");
            addItem(ModItems.BOITATA_SPAWN_EGG, "Ovo Gerador de Boitatá");
            add("item.terrabrasilis.niobium_steel_sword.fire", "Espada de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_pickaxe.fire", "Picareta de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_axe.fire", "Machado de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_shovel.fire", "Pá de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_hoe.fire", "Enxada de Aço de Nióbio Ígnea");
            add("item.terrabrasilis.niobium_steel_machete.fire", "Facão de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_helmet.fire", "Capacete de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_chestplate.fire", "Peitoral de Aço de Nióbio Ígneo");
            add("item.terrabrasilis.niobium_steel_leggings.fire", "Calças de Aço de Nióbio Ígneas");
            add("item.terrabrasilis.niobium_steel_boots.fire", "Botas de Aço de Nióbio Ígneas");
            addItem(ModItems.RAW_NIOBIUM, "Nióbio Bruto");
            addItem(ModItems.NIOBIUM_INGOT, "Lingote de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Lingote de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_SWORD, "Espada de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_SHOVEL, "Pá de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_PICKAXE, "Picareta de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_AXE, "Machado de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_HOE, "Enxada de Aço de Nióbio");
            addItem(ModItems.SACI_SPAWN_EGG, "Ovo Gerador de Saci");
            addItem(ModItems.SACI_HAT, "Gorro do Saci");
            addItem(ModItems.SIEVE, "Peneira");
            addEntityType(com.terrabrasilis.registry.ModEntities.SIEVE, "Peneira");
            addEntityType(com.terrabrasilis.registry.ModEntities.SACI, "Saci");
            add("subtitles.terrabrasilis.saci.whistle", "Saci assobia");
            add("subtitles.terrabrasilis.saci.laugh", "Saci ri");
            add("subtitles.terrabrasilis.saci.vanish", "Saci some num redemoinho");
            addItem(ModItems.NIOBIUM_STEEL_MACHETE, "Facão de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_HELMET, "Capacete de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_CHESTPLATE, "Peitoral de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_LEGGINGS, "Calças de Aço de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_BOOTS, "Botas de Aço de Nióbio");
        }
    }

    public static final class EnUs extends LanguageProvider {
        public EnUs(PackOutput output) {
            super(output, TerraBrasilis.MOD_ID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.terrabrasilis.main", "Terra Brasilis");
            add("key.category.terrabrasilis.main", "Terra Brasilis");
            add("key.terrabrasilis.dash", "Whirlwind Dash (Saci's Cap)");
            addItem(ModItems.NIOBIUM_ORE, "Niobium Ore");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Deepslate Niobium Ore");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Block of Raw Niobium");
            addItem(ModItems.NIOBIUM_BLOCK, "Block of Niobium");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Block of Niobium Steel");
            addItem(ModItems.TOPAZ, "Topaz");
            addItem(ModItems.TOPAZ_ORE, "Topaz Ore");
            addItem(ModItems.TOPAZ_CLUSTER, "Topaz Cluster");
            addItem(ModItems.TOPAZ_BLOCK, "Block of Topaz");
            addItem(ModItems.BOITATA_EYE, "Boitatá Eye");
            add("element.terrabrasilis.fire", "Fiery");
            add("message.terrabrasilis.forest_wrath", "The forest is furious…");
            add("entity.terrabrasilis.boitata", "Boitatá");
            addItem(ModItems.BOITATA_SPAWN_EGG, "Boitatá Spawn Egg");
            add("item.terrabrasilis.niobium_steel_sword.fire", "Fiery Niobium Steel Sword");
            add("item.terrabrasilis.niobium_steel_pickaxe.fire", "Fiery Niobium Steel Pickaxe");
            add("item.terrabrasilis.niobium_steel_axe.fire", "Fiery Niobium Steel Axe");
            add("item.terrabrasilis.niobium_steel_shovel.fire", "Fiery Niobium Steel Shovel");
            add("item.terrabrasilis.niobium_steel_hoe.fire", "Fiery Niobium Steel Hoe");
            add("item.terrabrasilis.niobium_steel_machete.fire", "Fiery Niobium Steel Machete");
            add("item.terrabrasilis.niobium_steel_helmet.fire", "Fiery Niobium Steel Helmet");
            add("item.terrabrasilis.niobium_steel_chestplate.fire", "Fiery Niobium Steel Chestplate");
            add("item.terrabrasilis.niobium_steel_leggings.fire", "Fiery Niobium Steel Leggings");
            add("item.terrabrasilis.niobium_steel_boots.fire", "Fiery Niobium Steel Boots");
            addItem(ModItems.RAW_NIOBIUM, "Raw Niobium");
            addItem(ModItems.NIOBIUM_INGOT, "Niobium Ingot");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Niobium Steel Ingot");
            addItem(ModItems.NIOBIUM_STEEL_SWORD, "Niobium Steel Sword");
            addItem(ModItems.NIOBIUM_STEEL_SHOVEL, "Niobium Steel Shovel");
            addItem(ModItems.NIOBIUM_STEEL_PICKAXE, "Niobium Steel Pickaxe");
            addItem(ModItems.NIOBIUM_STEEL_AXE, "Niobium Steel Axe");
            addItem(ModItems.NIOBIUM_STEEL_HOE, "Niobium Steel Hoe");
            addItem(ModItems.SACI_SPAWN_EGG, "Saci Spawn Egg");
            addItem(ModItems.SACI_HAT, "Saci's Cap");
            addItem(ModItems.SIEVE, "Sieve");
            addEntityType(com.terrabrasilis.registry.ModEntities.SIEVE, "Sieve");
            addEntityType(com.terrabrasilis.registry.ModEntities.SACI, "Saci");
            add("subtitles.terrabrasilis.saci.whistle", "Saci whistles");
            add("subtitles.terrabrasilis.saci.laugh", "Saci laughs");
            add("subtitles.terrabrasilis.saci.vanish", "Saci vanishes in a whirlwind");
            addItem(ModItems.NIOBIUM_STEEL_MACHETE, "Niobium Steel Machete");
            addItem(ModItems.NIOBIUM_STEEL_HELMET, "Niobium Steel Helmet");
            addItem(ModItems.NIOBIUM_STEEL_CHESTPLATE, "Niobium Steel Chestplate");
            addItem(ModItems.NIOBIUM_STEEL_LEGGINGS, "Niobium Steel Leggings");
            addItem(ModItems.NIOBIUM_STEEL_BOOTS, "Niobium Steel Boots");
        }
    }
}
