package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/** Biomas do mod. As definições são JSON em {@code data/terrabrasilis/worldgen/biome}. */
public final class ModBiomes {
    /** Pântano da Cuca: entra no Mundo Superior pela região do TerraBlender ({@code worldgen.CucaSwampRegion}). */
    public static final ResourceKey<Biome> CUCA_SWAMP = ResourceKey.create(Registries.BIOME, TerraBrasilis.id("cuca_swamp"));

    private ModBiomes() {}
}
