package com.terrabrasilis.registry;

import com.mojang.serialization.MapCodec;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.AutoSmeltModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AutoSmeltModifier>> AUTO_SMELT =
            MODIFIERS.register("auto_smelt", () -> AutoSmeltModifier.CODEC);

    private ModLootModifiers() {}

    public static void register(IEventBus modBus) {
        MODIFIERS.register(modBus);
    }
}
