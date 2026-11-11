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
            addItem(ModItems.NIOBIUM_ORE, "Minério de Nióbio");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Minério de Nióbio de Ardósia");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Bloco de Nióbio Bruto");
            addItem(ModItems.NIOBIUM_BLOCK, "Bloco de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Bloco de Aço de Nióbio");
            addItem(ModItems.RAW_NIOBIUM, "Nióbio Bruto");
            addItem(ModItems.NIOBIUM_INGOT, "Lingote de Nióbio");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Lingote de Aço de Nióbio");
        }
    }

    public static final class EnUs extends LanguageProvider {
        public EnUs(PackOutput output) {
            super(output, TerraBrasilis.MOD_ID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.terrabrasilis.main", "Terra Brasilis");
            addItem(ModItems.NIOBIUM_ORE, "Niobium Ore");
            addItem(ModItems.DEEPSLATE_NIOBIUM_ORE, "Deepslate Niobium Ore");
            addItem(ModItems.RAW_NIOBIUM_BLOCK, "Block of Raw Niobium");
            addItem(ModItems.NIOBIUM_BLOCK, "Block of Niobium");
            addItem(ModItems.NIOBIUM_STEEL_BLOCK, "Block of Niobium Steel");
            addItem(ModItems.RAW_NIOBIUM, "Raw Niobium");
            addItem(ModItems.NIOBIUM_INGOT, "Niobium Ingot");
            addItem(ModItems.NIOBIUM_STEEL_INGOT, "Niobium Steel Ingot");
        }
    }
}
