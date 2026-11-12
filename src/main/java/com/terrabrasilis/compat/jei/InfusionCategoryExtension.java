package com.terrabrasilis.compat.jei;

import com.terrabrasilis.elemento.ElementInfusionRecipe;
import java.util.List;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

/** Mostra a Infusão elemental na aba da mesa de ferraria: molde + peça + gema → a mesma peça com elemento. */
class InfusionCategoryExtension implements ISmithingCategoryExtension<ElementInfusionRecipe> {
    @Override
    public <T extends IIngredientAcceptor<T>> void setTemplate(ElementInfusionRecipe recipe, T acceptor) {
        recipe.templateIngredient().ifPresent(acceptor::add);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setBase(ElementInfusionRecipe recipe, T acceptor) {
        acceptor.add(recipe.baseIngredient());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setAddition(ElementInfusionRecipe recipe, T acceptor) {
        recipe.additionIngredient().ifPresent(acceptor::add);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setOutput(ElementInfusionRecipe recipe, T acceptor) {
        acceptor.addItemStacks(outputs(recipe));
    }

    /** O resultado acompanha a peça que está aparecendo no slot da base (as peças vão alternando). */
    @Override
    public void onDisplayedIngredientsUpdate(ElementInfusionRecipe recipe, IRecipeSlotDrawable template, IRecipeSlotDrawable base,
                                             IRecipeSlotDrawable addition, IRecipeSlotDrawable output, IFocusGroup focuses) {
        base.getDisplayedItemStack().ifPresent(stack -> {
            output.clearDisplayOverrides();
            output.createDisplayOverrides().add(infused(recipe, stack));
        });
    }

    private static List<ItemStack> outputs(ElementInfusionRecipe recipe) {
        return recipe.baseIngredient().items().map(item -> infused(recipe, new ItemStack(item))).toList();
    }

    private static ItemStack infused(ElementInfusionRecipe recipe, ItemStack base) {
        return recipe.assemble(new SmithingRecipeInput(ItemStack.EMPTY, base, ItemStack.EMPTY));
    }
}
