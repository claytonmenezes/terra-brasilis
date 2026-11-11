package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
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
    }

    static void placedFeatures(BootstrapContext<PlacedFeature> ctx) {
        var ore = ctx.lookup(Registries.FEATURE).getOrThrow(NIOBIUM_ORE_FEATURE);
        ctx.register(NIOBIUM_ORE_PLACED, new PlacedFeature(ore, orePlacement(GLOBAL_VEINS_PER_CHUNK,
                HeightRangePlacement.triangle(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(32)))));
        ctx.register(NIOBIUM_ORE_SAVANNA_PLACED, new PlacedFeature(ore, orePlacement(SAVANNA_VEINS_PER_CHUNK,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(64)))));
    }

    static void biomeModifiers(BootstrapContext<BiomeModifier> ctx) {
        var biomes = ctx.lookup(Registries.BIOME);
        var placed = ctx.lookup(Registries.PLACED_FEATURE);
        ctx.register(ADD_NIOBIUM_ORE, addOre(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), HolderSet.direct(placed.getOrThrow(NIOBIUM_ORE_PLACED))));
        ctx.register(ADD_NIOBIUM_ORE_SAVANNA, addOre(biomes.getOrThrow(BiomeTags.IS_SAVANNA), HolderSet.direct(placed.getOrThrow(NIOBIUM_ORE_SAVANNA_PLACED))));
        // Saci: savanas, planícies e florestas, sozinho, raro.
        HolderSet<Biome> saciBiomes = new OrHolderSet<>(List.of(
                biomes.getOrThrow(BiomeTags.IS_SAVANNA), biomes.getOrThrow(BiomeTags.IS_FOREST),
                HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS))));
        ctx.register(SPAWN_SACI, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(saciBiomes,
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.SACI.get(), ConstantInt.of(1)), SACI_SPAWN_WEIGHT)));
    }

    private static BiomeModifier addOre(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features) {
        return new BiomeModifiers.AddFeaturesBiomeModifier(biomes, features, GenerationStep.Decoration.UNDERGROUND_ORES);
    }

    private static List<PlacementModifier> orePlacement(int count, PlacementModifier height) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), height, BiomeFilter.biome());
    }
}
