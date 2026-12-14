package com.terrabrasilis.registry;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.topazio.TopazCrystalFeature;
import com.terrabrasilis.topazio.TopazGeodeFeature;
import com.terrabrasilis.turmalina.TourmalineRiverbedFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Tipos de feature do mod (os objetos de feature ficam no registro de dados, em ModWorldGen). */
public final class ModFeatures {
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TopazCrystalFeature>> TOPAZ_CRYSTALS =
            TYPES.register("topaz_crystals", () -> TopazCrystalFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TopazGeodeFeature>> TOPAZ_GEODE =
            TYPES.register("topaz_geode", () -> TopazGeodeFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TourmalineRiverbedFeature>> TOURMALINE_RIVERBED =
            TYPES.register("tourmaline_riverbed", () -> TourmalineRiverbedFeature.CODEC);

    private ModFeatures() {}

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<com.terrabrasilis.curupira.HollowTreeFeature>> HOLLOW_TREE =
            TYPES.register("curupira_hollow_tree", () -> com.terrabrasilis.curupira.HollowTreeFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<com.terrabrasilis.worldgen.TwistedTreeFeature>> TWISTED_TREE =
            TYPES.register("twisted_tree", () -> com.terrabrasilis.worldgen.TwistedTreeFeature.CODEC);

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
}
