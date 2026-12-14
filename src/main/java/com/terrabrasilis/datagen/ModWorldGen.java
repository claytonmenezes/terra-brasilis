package com.terrabrasilis.datagen;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.topazio.TopazCrystalFeature;
import com.terrabrasilis.topazio.TopazGeodeFeature;
import com.terrabrasilis.turmalina.TourmalineRiverbedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.core.HolderSet;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.registries.holdersets.OrHolderSet;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Geração do minério de nióbio: global no subsolo + bônus na savana (o "Cerrado"). */
public final class ModWorldGen {
    // Valores iniciais; ajustados jogando (Task 16).
    static final int VEIN_SIZE = 7;
    static final int GLOBAL_VEINS_PER_CHUNK = 9; // medido: ~37 blocos/chunk, ~metade do ferro abaixo de Y 32
    static final int SAVANNA_VEINS_PER_CHUNK = 6; // bônus: savana ~1,5x e veios acima de Y 32

    public static final ResourceKey<Feature> NIOBIUM_ORE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("niobium_ore"));
    public static final ResourceKey<PlacedFeature> NIOBIUM_ORE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("niobium_ore"));
    public static final ResourceKey<PlacedFeature> NIOBIUM_ORE_SAVANNA_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("niobium_ore_savanna"));
    public static final ResourceKey<Feature> TOPAZ_CRYSTALS_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("topaz_crystals"));
    public static final ResourceKey<Feature> TOPAZ_GEODE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("topaz_geode"));
    public static final ResourceKey<PlacedFeature> TOPAZ_CRYSTALS_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("topaz_crystals"));
    public static final ResourceKey<PlacedFeature> TOPAZ_GEODE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("topaz_geode"));
    public static final ResourceKey<BiomeModifier> ADD_TOPAZ = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_topaz"));
    public static final ResourceKey<Feature> TOURMALINE_RIVERBED_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("tourmaline_riverbed"));
    public static final ResourceKey<PlacedFeature> TOURMALINE_RIVERBED_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("tourmaline_riverbed"));
    public static final ResourceKey<BiomeModifier> ADD_TOURMALINE = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_tourmaline"));
    /** Turmalina: em média 1 mancha a cada N chunks de rio (medido e ajustado na Task 15). */
    static final int TOURMALINE_RARITY = 3;
    /** Tentativas de cristais por chunk de montanha (medido e ajustado na Task 15). */
    static final int TOPAZ_CRYSTAL_TRIES_PER_CHUNK = 8;
    /** Tentativas de drusa: 1 a cada N chunks de montanha (nem toda tentativa acha pedra maciça; medido ~1 drusa a cada 8–10 chunks). */
    static final int TOPAZ_GEODE_RARITY = 5;
    /** Profundidade máxima (abaixo da superfície) das tentativas de cristais. */
    static final int TOPAZ_CRYSTAL_MAX_DEPTH = 6;
    /** Faixa de profundidade da drusa abaixo da superfície. */
    static final int TOPAZ_GEODE_MIN_DEPTH = 8;
    static final int TOPAZ_GEODE_MAX_DEPTH = 24;
    public static final ResourceKey<Feature> ALEXANDRITE_ORE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("alexandrite_ore"));
    public static final ResourceKey<PlacedFeature> ALEXANDRITE_ORE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("alexandrite_ore"));
    public static final ResourceKey<BiomeModifier> ADD_ALEXANDRITE = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_alexandrite"));
    /** Veios de alexandrita por chunk de caverna verdejante (medido e ajustado na Task 15). */
    static final int ALEXANDRITE_VEINS_PER_CHUNK = 10;
    static final int ALEXANDRITE_VEIN_SIZE = 3;
    public static final ResourceKey<Feature> OPAL_ORE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("opal_ore"));
    public static final ResourceKey<PlacedFeature> OPAL_ORE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("opal_ore"));
    public static final ResourceKey<BiomeModifier> ADD_OPAL_ORE = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_opal_ore"));
    /** Veios de opala por chunk de savana/badlands (meta ~1 veio a cada 2 chunks; ajustado na Task 16). */
    static final int OPAL_VEINS_PER_CHUNK = 2;
    static final int OPAL_VEIN_SIZE = 3;
    /** Biomas secos onde a opala nasce. */
    static final List<ResourceKey<Biome>> OPAL_BIOMES = List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA,
            Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS);
    public static final ResourceKey<Feature> HOLLOW_TREE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("curupira_hollow_tree"));
    public static final ResourceKey<PlacedFeature> HOLLOW_TREE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("curupira_hollow_tree"));
    public static final ResourceKey<BiomeModifier> ADD_HOLLOW_TREE = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_curupira_hollow_tree"));
    /** Árvore Oca: 1 a cada N chunks de selva/floresta escura (meta ~1 a cada 40×40 chunks; medido na Task 15). */
    static final int HOLLOW_TREE_RARITY = 1600;
    /** Árvore retorcida do Pântano da Cuca (a lista de features do bioma, em JSON, aponta para a colocada). */
    public static final ResourceKey<Feature> TWISTED_TREE_FEATURE = ResourceKey.create(Registries.FEATURE, TerraBrasilis.id("twisted_tree"));
    public static final ResourceKey<PlacedFeature> TWISTED_TREES_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, TerraBrasilis.id("twisted_trees"));
    static final int TWISTED_TREES_PER_CHUNK = 5;
    public static final ResourceKey<BiomeModifier> ADD_NIOBIUM_ORE = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_niobium_ore"));
    public static final ResourceKey<BiomeModifier> ADD_NIOBIUM_ORE_SAVANNA = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("add_niobium_ore_savanna"));

    public static final ResourceKey<BiomeModifier> SPAWN_SACI = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TerraBrasilis.id("spawn_saci"));
    static final int SACI_SPAWN_WEIGHT = 8; // com 2 o jogador não encontrava nenhum explorando

    private ModWorldGen() {}

    static void features(BootstrapContext<Feature> ctx) {
        ctx.register(NIOBIUM_ORE_FEATURE, new OreFeature(List.of(
                BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.NIOBIUM_ORE.get().defaultBlockState()),
                BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_NIOBIUM_ORE.get().defaultBlockState())),
                VEIN_SIZE));
        ctx.register(ALEXANDRITE_ORE_FEATURE, new OreFeature(List.of(
                BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.ALEXANDRITE_ORE.get().defaultBlockState()),
                BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_ALEXANDRITE_ORE.get().defaultBlockState())),
                ALEXANDRITE_VEIN_SIZE));
        ctx.register(OPAL_ORE_FEATURE, new OreFeature(List.of(
                BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.OPAL_ORE.get().defaultBlockState()),
                BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_OPAL_ORE.get().defaultBlockState())),
                OPAL_VEIN_SIZE));
        ctx.register(HOLLOW_TREE_FEATURE, new com.terrabrasilis.curupira.HollowTreeFeature());
        ctx.register(TWISTED_TREE_FEATURE, new com.terrabrasilis.worldgen.TwistedTreeFeature());
        ctx.register(TOPAZ_CRYSTALS_FEATURE, new TopazCrystalFeature());
        ctx.register(TOPAZ_GEODE_FEATURE, new TopazGeodeFeature());
        ctx.register(TOURMALINE_RIVERBED_FEATURE, new TourmalineRiverbedFeature());
    }

    static void placedFeatures(BootstrapContext<PlacedFeature> ctx) {
        var ore = ctx.lookup(Registries.FEATURE).getOrThrow(NIOBIUM_ORE_FEATURE);
        ctx.register(NIOBIUM_ORE_PLACED, new PlacedFeature(ore, orePlacement(GLOBAL_VEINS_PER_CHUNK,
                HeightRangePlacement.triangle(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(32)))));
        ctx.register(NIOBIUM_ORE_SAVANNA_PLACED, new PlacedFeature(ore, orePlacement(SAVANNA_VEINS_PER_CHUNK,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(64)))));
        // alexandrita: cavernas verdejantes ficam entre o fundo e o meio do mundo; o BiomeFilter faz o resto
        var alexandrite = ctx.lookup(Registries.FEATURE).getOrThrow(ALEXANDRITE_ORE_FEATURE);
        ctx.register(ALEXANDRITE_ORE_PLACED, new PlacedFeature(alexandrite, orePlacement(ALEXANDRITE_VEINS_PER_CHUNK,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-56), VerticalAnchor.absolute(64)))));
        var opal = ctx.lookup(Registries.FEATURE).getOrThrow(OPAL_ORE_FEATURE);
        ctx.register(OPAL_ORE_PLACED, new PlacedFeature(opal, orePlacement(OPAL_VEINS_PER_CHUNK,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(96)))));
        var hollowTree = ctx.lookup(Registries.FEATURE).getOrThrow(HOLLOW_TREE_FEATURE);
        ctx.register(HOLLOW_TREE_PLACED, new PlacedFeature(hollowTree, List.of(RarityFilter.onAverageOnceEvery(HOLLOW_TREE_RARITY),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome())));
        // OCEAN_FLOOR_WG: a árvore nasce também no fundo da água rasa (a própria feature recusa água funda)
        ctx.register(TWISTED_TREES_PLACED, new PlacedFeature(ctx.lookup(Registries.FEATURE).getOrThrow(TWISTED_TREE_FEATURE),
                List.of(CountPlacement.of(TWISTED_TREES_PER_CHUNK), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        var crystals = ctx.lookup(Registries.FEATURE).getOrThrow(TOPAZ_CRYSTALS_FEATURE);
        // Biomas de montanha são 3D e só existem do Y 64 para cima: as tentativas partem da superfície da serra
        // (paredões e encostas de pedra) e descem um pouco (bocas de caverna) em vez de sortear Y 0–200 no escuro.
        ctx.register(TOPAZ_CRYSTALS_PLACED, new PlacedFeature(crystals, List.of(CountPlacement.of(TOPAZ_CRYSTAL_TRIES_PER_CHUNK),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                OffsetPlacement.vertical(UniformInt.of(-TOPAZ_CRYSTAL_MAX_DEPTH, 0)), BiomeFilter.biome())));
        var geode = ctx.lookup(Registries.FEATURE).getOrThrow(TOPAZ_GEODE_FEATURE);
        // drusa escondida dentro da serra, alguns blocos abaixo da superfície
        ctx.register(TOPAZ_GEODE_PLACED, new PlacedFeature(geode, List.of(RarityFilter.onAverageOnceEvery(TOPAZ_GEODE_RARITY),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                OffsetPlacement.of(0, -TOPAZ_GEODE_MIN_DEPTH, 0), // o deslocamento aleatório aceita no máximo ±16
                OffsetPlacement.vertical(UniformInt.of(TOPAZ_GEODE_MIN_DEPTH - TOPAZ_GEODE_MAX_DEPTH, 0)), BiomeFilter.biome())));
        var riverbed = ctx.lookup(Registries.FEATURE).getOrThrow(TOURMALINE_RIVERBED_FEATURE);
        // fundo do rio: o heightmap OCEAN_FLOOR_WG dá o primeiro bloco acima do leito (dentro da água)
        ctx.register(TOURMALINE_RIVERBED_PLACED, new PlacedFeature(riverbed, List.of(RarityFilter.onAverageOnceEvery(TOURMALINE_RARITY),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
    }

    static void biomeModifiers(BootstrapContext<BiomeModifier> ctx) {
        var biomes = ctx.lookup(Registries.BIOME);
        var placed = ctx.lookup(Registries.PLACED_FEATURE);
        ctx.register(ADD_ALEXANDRITE, addOre(HolderSet.direct(biomes.getOrThrow(Biomes.LUSH_CAVES)),
                HolderSet.direct(placed.getOrThrow(ALEXANDRITE_ORE_PLACED))));
        ctx.register(ADD_OPAL_ORE, addOre(HolderSet.direct(OPAL_BIOMES.stream().map(biomes::getOrThrow).toList()),
                HolderSet.direct(placed.getOrThrow(OPAL_ORE_PLACED))));
        // Árvore Oca do Curupira: selvas e floresta escura
        ctx.register(ADD_HOLLOW_TREE, new BiomeModifiers.AddFeaturesBiomeModifier(HolderSet.direct(
                biomes.getOrThrow(Biomes.JUNGLE), biomes.getOrThrow(Biomes.SPARSE_JUNGLE), biomes.getOrThrow(Biomes.BAMBOO_JUNGLE),
                biomes.getOrThrow(Biomes.DARK_FOREST)), HolderSet.direct(placed.getOrThrow(HOLLOW_TREE_PLACED)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        ctx.register(ADD_NIOBIUM_ORE, addOre(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(placed.getOrThrow(NIOBIUM_ORE_PLACED))));
        ctx.register(ADD_NIOBIUM_ORE_SAVANNA, addOre(biomes.getOrThrow(BiomeTags.IS_SAVANNA), HolderSet.direct(placed.getOrThrow(NIOBIUM_ORE_SAVANNA_PLACED))));
        // Topázio: só nas montanhas (serras de Minas)
        HolderSet<Biome> mountains = new OrHolderSet<>(List.of(biomes.getOrThrow(BiomeTags.IS_MOUNTAIN),
                HolderSet.direct(biomes.getOrThrow(Biomes.WINDSWEPT_HILLS), biomes.getOrThrow(Biomes.WINDSWEPT_GRAVELLY_HILLS),
                        biomes.getOrThrow(Biomes.WINDSWEPT_FOREST))));
        ctx.register(ADD_TOPAZ, new BiomeModifiers.AddFeaturesBiomeModifier(mountains,
                HolderSet.direct(placed.getOrThrow(TOPAZ_CRYSTALS_PLACED), placed.getOrThrow(TOPAZ_GEODE_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_DECORATION));
        // Turmalina: fundo dos rios (garimpo da Paraíba)
        ctx.register(ADD_TOURMALINE, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_RIVER),
                HolderSet.direct(placed.getOrThrow(TOURMALINE_RIVERBED_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));
        // Saci: savanas, planícies e florestas, sozinho, raro.
        HolderSet<Biome> saciBiomes = new OrHolderSet<>(List.of(
                biomes.getOrThrow(BiomeTags.IS_SAVANNA), biomes.getOrThrow(BiomeTags.IS_FOREST),
                HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS))));
        ctx.register(SPAWN_SACI, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(saciBiomes,
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.SACI.get(), ConstantInt.of(1)), SACI_SPAWN_WEIGHT)));
    }

    /** A opala só gera nestes biomas (savanas e badlands). */
    public static boolean isOpalBiome(Holder<Biome> biome) {
        return OPAL_BIOMES.stream().anyMatch(biome::is);
    }

    private static BiomeModifier addOre(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features) {
        return new BiomeModifiers.AddFeaturesBiomeModifier(biomes, features, GenerationStep.Decoration.UNDERGROUND_ORES);
    }

    private static List<PlacementModifier> orePlacement(int count, PlacementModifier height) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), height, BiomeFilter.biome());
    }
}
