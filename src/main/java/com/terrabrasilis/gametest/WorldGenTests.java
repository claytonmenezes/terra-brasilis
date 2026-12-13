package com.terrabrasilis.gametest;

import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import com.terrabrasilis.datagen.ModWorldGen;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

final class WorldGenTests {
    private WorldGenTests() {}

    static void register() {
        ModGameTests.test("worldgen_registered", h -> {
            var access = h.getLevel().registryAccess();
            var placed = access.lookupOrThrow(Registries.PLACED_FEATURE);
            h.assertTrue(placed.get(ModWorldGen.NIOBIUM_ORE_PLACED).isPresent(), "placed feature global ausente");
            h.assertTrue(placed.get(ModWorldGen.NIOBIUM_ORE_SAVANNA_PLACED).isPresent(), "placed feature da savana ausente");
            var modifiers = access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
            h.assertTrue(modifiers.get(ModWorldGen.ADD_NIOBIUM_ORE).isPresent(), "biome modifier global ausente");
            h.assertTrue(modifiers.get(ModWorldGen.ADD_NIOBIUM_ORE_SAVANNA).isPresent(), "biome modifier da savana ausente");
            h.assertTrue(placed.get(ModWorldGen.OPAL_ORE_PLACED).isPresent(), "placed feature da opala ausente");
            h.assertTrue(modifiers.get(ModWorldGen.ADD_OPAL_ORE).isPresent(), "biome modifier da opala ausente");
            h.succeed();
        });
        ModGameTests.test("topaz_only_in_mountains", h -> {
            var access = h.getLevel().registryAccess();
            var placed = access.lookupOrThrow(Registries.PLACED_FEATURE);
            h.assertTrue(placed.get(ModWorldGen.TOPAZ_CRYSTALS_PLACED).isPresent(), "placed dos cristais ausente");
            h.assertTrue(placed.get(ModWorldGen.TOPAZ_GEODE_PLACED).isPresent(), "placed da drusa ausente");
            var modifier = access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS).getOrThrow(ModWorldGen.ADD_TOPAZ).value();
            var biomes = access.lookupOrThrow(Registries.BIOME);
            var add = (BiomeModifiers.AddFeaturesBiomeModifier) modifier;
            h.assertTrue(add.biomes().contains(biomes.getOrThrow(Biomes.STONY_PEAKS)), "topázio nos picos rochosos");
            h.assertTrue(add.biomes().contains(biomes.getOrThrow(Biomes.WINDSWEPT_HILLS)), "topázio nas colinas açoitadas");
            h.assertFalse(add.biomes().contains(biomes.getOrThrow(Biomes.PLAINS)), "sem topázio na planície");
            h.succeed();
        });
        ModGameTests.test("tourmaline_only_in_rivers", h -> {
            var access = h.getLevel().registryAccess();
            h.assertTrue(access.lookupOrThrow(Registries.PLACED_FEATURE).get(ModWorldGen.TOURMALINE_RIVERBED_PLACED).isPresent(),
                    "placed da turmalina ausente");
            var add = (BiomeModifiers.AddFeaturesBiomeModifier) access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                    .getOrThrow(ModWorldGen.ADD_TOURMALINE).value();
            var biomes = access.lookupOrThrow(Registries.BIOME);
            h.assertTrue(add.biomes().contains(biomes.getOrThrow(Biomes.RIVER)), "turmalina nos rios");
            h.assertFalse(add.biomes().contains(biomes.getOrThrow(Biomes.PLAINS)), "sem turmalina na planície");
            h.succeed();
        });
    }
}
