package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBiomes;
import com.terrabrasilis.registry.ModTags;
import com.terrabrasilis.worldgen.CucaSwampRegion;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/** Pântano da Cuca: o bioma existe, está nas tags certas e a região do TerraBlender foi registrada. */
final class CucaBiomeTests {
    private CucaBiomeTests() {}

    static void register() {
        ModGameTests.test("cuca_swamp_is_registered", h -> {
            var biomes = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
            var swamp = biomes.get(ModBiomes.CUCA_SWAMP).orElse(null);
            h.assertTrue(swamp != null, "o bioma terrabrasilis:cuca_swamp existe");
            h.assertTrue(swamp.is(ModTags.Biomes.IS_CUCA_SWAMP), "está na tag do pântano da Cuca");
            h.assertTrue(swamp.is(BiomeTags.IS_OVERWORLD), "conta como bioma do Mundo Superior");
            h.succeed();
        });
        ModGameTests.test("cuca_swamp_region_is_registered", h -> {
            boolean found = Regions.get(RegionType.OVERWORLD).stream().anyMatch(r -> r instanceof CucaSwampRegion);
            h.assertTrue(found, "a região do Pântano da Cuca está registrada no TerraBlender");
            h.succeed();
        });
    }
}
