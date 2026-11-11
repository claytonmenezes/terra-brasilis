package com.terrabrasilis.registry;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.ElementInfusionRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TerraBrasilis.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElementInfusionRecipe>> ELEMENT_INFUSION =
            SERIALIZERS.register("element_infusion",
                    () -> new RecipeSerializer<>(ElementInfusionRecipe.MAP_CODEC, ElementInfusionRecipe.STREAM_CODEC));

    private ModRecipes() {}

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }
}
