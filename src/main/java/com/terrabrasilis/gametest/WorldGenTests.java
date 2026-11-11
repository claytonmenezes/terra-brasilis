package com.terrabrasilis.gametest;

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
            h.succeed();
        });
    }
}
