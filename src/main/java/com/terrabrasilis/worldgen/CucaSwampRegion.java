package com.terrabrasilis.worldgen;

import com.mojang.datafixers.util.Pair;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModBiomes;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.core.registries.Registries;
import terrablender.api.MaterialRuleManager;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/**
 * Região do TerraBlender que põe o Pântano da Cuca no Mundo Superior: é o mapa de biomas do vanilla com o pântano comum
 * trocado pelo dela. O peso da região (contra o 10 da região do vanilla) decide de quantos pântanos do mundo ela toma
 * conta, e portanto a raridade do bioma.
 */
public final class CucaSwampRegion extends Region {
    /** Medido na Tarefa 1 do plano da fatia 9 (meta: um Pântano da Cuca a cada 3–5 mil blocos). */
    public static final int WEIGHT = 2;

    private CucaSwampRegion() {
        super(TerraBrasilis.id("cuca_swamp"), RegionType.OVERWORLD, WEIGHT);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addModifiedVanillaOverworldBiomes(mapper, builder -> builder.replaceBiome(Biomes.SWAMP, ModBiomes.CUCA_SWAMP));
    }

    /** Chamar no setup comum, dentro de {@code enqueueWork}. */
    public static void register() {
        Regions.register(new CucaSwampRegion());
        // lama e poças: regra de superfície em data/terrabrasilis/worldgen/material_rule/cuca_swamp_surface.json
        MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, TerraBrasilis.MOD_ID,
                ResourceKey.create(Registries.MATERIAL_RULE, TerraBrasilis.id("cuca_swamp_surface")));
    }
}
