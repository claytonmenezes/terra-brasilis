package com.terrabrasilis.elemento;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Infusão elemental na mesa de ferraria: molde (ex.: Olho do Boitatá) + peça sem elemento + gema (ex.: Topázio)
 * → a mesma peça com a marca de elemento. Mantém encantamentos, desgaste e nome personalizado.
 */
public class ElementInfusionRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<ElementInfusionRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
            Ingredient.CODEC.fieldOf("template").forGetter(r -> r.template),
            Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
            Ingredient.CODEC.fieldOf("addition").forGetter(r -> r.addition),
            Element.CODEC.fieldOf("element").forGetter(r -> r.element)
    ).apply(i, ElementInfusionRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ElementInfusionRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.template,
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.base,
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
            Element.STREAM_CODEC, r -> r.element,
            ElementInfusionRecipe::new);

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final Element element;

    public ElementInfusionRecipe(Recipe.CommonInfo info, Ingredient template, Ingredient base, Ingredient addition, Element element) {
        super(info);
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.element = element;
    }

    public Element element() {
        return element;
    }

    /** Só aceita peça ainda sem elemento. */
    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return super.matches(input, level) && Elements.get(input.base()) == null;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack out = input.base().copyWithCount(1);
        out.set(ModDataComponents.ELEMENT.get(), element);
        if (!out.has(DataComponents.CUSTOM_NAME)) {
            Identifier id = BuiltInRegistries.ITEM.getKey(out.getItem());
            out.set(DataComponents.ITEM_NAME, Component.translatable(
                    "item." + id.getNamespace() + "." + id.getPath() + "." + element.getSerializedName()));
        }
        return out;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(template);
    }

    @Override
    public Ingredient baseIngredient() {
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(Optional.of(template), Optional.of(base), Optional.of(addition)));
    }

    @Override
    public RecipeSerializer<ElementInfusionRecipe> getSerializer() {
        return ModRecipes.ELEMENT_INFUSION.get();
    }
}
