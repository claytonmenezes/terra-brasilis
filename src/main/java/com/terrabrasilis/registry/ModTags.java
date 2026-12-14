package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {}

    public static final class Blocks {
        public static final TagKey<Block> MACHETE_CUTTABLE = TagKey.create(Registries.BLOCK, TerraBrasilis.id("machete_cuttable"));
        public static final TagKey<Block> ORES_NIOBIUM = common("ores/niobium");
        public static final TagKey<Block> C_STORAGE_BLOCKS = common("storage_blocks");
        public static final TagKey<Block> ORES_IN_GROUND_STONE = common("ores_in_ground/stone");
        public static final TagKey<Block> ORES_IN_GROUND_DEEPSLATE = common("ores_in_ground/deepslate");
        public static final TagKey<Block> STORAGE_BLOCKS_RAW_NIOBIUM = common("storage_blocks/raw_niobium");
        public static final TagKey<Block> STORAGE_BLOCKS_NIOBIUM = common("storage_blocks/niobium");
        public static final TagKey<Block> STORAGE_BLOCKS_NIOBIUM_STEEL = common("storage_blocks/niobium_steel");
        public static final TagKey<Block> ORES_TOPAZ = common("ores/topaz");
        public static final TagKey<Block> STORAGE_BLOCKS_TOPAZ = common("storage_blocks/topaz");
        public static final TagKey<Block> ORES_ALEXANDRITE = common("ores/alexandrite");
        public static final TagKey<Block> STORAGE_BLOCKS_ALEXANDRITE = common("storage_blocks/alexandrite");
        public static final TagKey<Block> ORES_OPAL = common("ores/opal");
        public static final TagKey<Block> STORAGE_BLOCKS_OPAL = common("storage_blocks/opal");
        public static final TagKey<Block> STORAGE_BLOCKS_TOURMALINE = common("storage_blocks/tourmaline");

        private Blocks() {}

        private static TagKey<Block> common(String path) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", path));
        }
    }

    public static final class Items {
        public static final TagKey<Item> UPGRADEABLE_NIOBIUM_STEEL = TagKey.create(Registries.ITEM, TerraBrasilis.id("upgradeable/niobium_steel"));
        public static final TagKey<Item> NIOBIUM_STEEL_REPAIR = TagKey.create(Registries.ITEM, TerraBrasilis.id("niobium_steel_repair"));
        public static final TagKey<Item> CURIOS_HEAD = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "head"));
        public static final TagKey<Item> C_ORES = common("ores");
        public static final TagKey<Item> C_STORAGE_BLOCKS = common("storage_blocks");
        public static final TagKey<Item> ORES_NIOBIUM = common("ores/niobium");
        public static final TagKey<Item> RAW_MATERIALS_NIOBIUM = common("raw_materials/niobium");
        public static final TagKey<Item> INGOTS_NIOBIUM = common("ingots/niobium");
        public static final TagKey<Item> INGOTS_NIOBIUM_STEEL = common("ingots/niobium_steel");
        public static final TagKey<Item> STORAGE_BLOCKS_RAW_NIOBIUM = common("storage_blocks/raw_niobium");
        public static final TagKey<Item> STORAGE_BLOCKS_NIOBIUM = common("storage_blocks/niobium");
        public static final TagKey<Item> STORAGE_BLOCKS_NIOBIUM_STEEL = common("storage_blocks/niobium_steel");
        public static final TagKey<Item> GEMS_TOPAZ = common("gems/topaz");
        public static final TagKey<Item> ORES_TOPAZ = common("ores/topaz");
        public static final TagKey<Item> STORAGE_BLOCKS_TOPAZ = common("storage_blocks/topaz");
        public static final TagKey<Item> GEMS_ALEXANDRITE = common("gems/alexandrite");
        public static final TagKey<Item> ORES_ALEXANDRITE = common("ores/alexandrite");
        public static final TagKey<Item> STORAGE_BLOCKS_ALEXANDRITE = common("storage_blocks/alexandrite");
        public static final TagKey<Item> GEMS_OPAL = common("gems/opal");
        public static final TagKey<Item> ORES_OPAL = common("ores/opal");
        public static final TagKey<Item> STORAGE_BLOCKS_OPAL = common("storage_blocks/opal");
        public static final TagKey<Item> GEMS_TOURMALINE = common("gems/tourmaline");
        public static final TagKey<Item> STORAGE_BLOCKS_TOURMALINE = common("storage_blocks/tourmaline");

        /** Folhas que servem para torcer o Fumo de Corda. */
        public static final TagKey<Item> TOBACCO_LEAVES = TagKey.create(Registries.ITEM, TerraBrasilis.id("tobacco_leaves"));

        private Items() {}

        private static TagKey<Item> common(String path) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
        }
    }

    public static final class Entities {
        /** Criaturas de fogo: a arma de água causa +50% de dano nelas. */
        public static final TagKey<EntityType<?>> FIRE_CREATURES = TagKey.create(Registries.ENTITY_TYPE, TerraBrasilis.id("fire_creatures"));
        /** Chefes do folclore: imunes a prender (enraizar vira Lentidão I). */
        public static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, TerraBrasilis.id("bosses"));
        /** Criaturas da água: a mata as vence (+50% de dano das armas da mata). */
        public static final TagKey<EntityType<?>> WATER_CREATURES = TagKey.create(Registries.ENTITY_TYPE, TerraBrasilis.id("water_creatures"));

        /** Criaturas da mata: o ar as vence (+50% de dano das armas do ar). */
        public static final TagKey<EntityType<?>> MATA_CREATURES = TagKey.create(Registries.ENTITY_TYPE, TerraBrasilis.id("mata_creatures"));
        /** Criaturas do ar: o fogo as vence (+50% de dano das armas de fogo). */
        public static final TagKey<EntityType<?>> AIR_CREATURES = TagKey.create(Registries.ENTITY_TYPE, TerraBrasilis.id("air_creatures"));

        private Entities() {}
    }

    public static final class Biomes {
        /** O Pântano da Cuca (é onde o covil dela gera). */
        public static final TagKey<Biome> IS_CUCA_SWAMP = TagKey.create(Registries.BIOME, TerraBrasilis.id("is_cuca_swamp"));

        private Biomes() {}
    }

    public static final class Structures {
        /** O covil da Cuca (é o que a Bússola da Cuca procura). */
        public static final TagKey<net.minecraft.world.level.levelgen.structure.Structure> CUCA_LAIR =
                TagKey.create(Registries.STRUCTURE, TerraBrasilis.id("cuca_lair"));

        private Structures() {}
    }
}
