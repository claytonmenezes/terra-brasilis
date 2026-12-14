package com.terrabrasilis.compat.jei;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.ElementInfusionRecipe;
import com.terrabrasilis.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Integração com o JEI (opcional: só é carregada quando o JEI está instalado).
 * - a Infusão elemental aparece na aba da mesa de ferraria;
 * - páginas de informação explicam como conseguir o que não tem receita (olho do Boitatá, gorro do Saci...).
 */
@JeiPlugin
public class TerraBrasilisJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return TerraBrasilis.id("jei");
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getSmithingCategory().addExtension(ElementInfusionRecipe.class, new InfusionCategoryExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(ModItems.BOITATA_EYE.get(), Component.translatable("jei.terrabrasilis.info.boitata_eye"));
        registration.addIngredientInfo(ModItems.SACI_HAT.get(), Component.translatable("jei.terrabrasilis.info.saci_hat"));
        registration.addIngredientInfo(ModItems.SACI_BOTTLE.get(), Component.translatable("jei.terrabrasilis.info.saci_bottle"));
        registration.addIngredientInfo(ModItems.SIEVE.get(), Component.translatable("jei.terrabrasilis.info.sieve"));
        registration.addIngredientInfo(ModItems.TOPAZ.get(), Component.translatable("jei.terrabrasilis.info.topaz"));
        registration.addIngredientInfo(ModItems.IARA_COMB.get(), Component.translatable("jei.terrabrasilis.info.iara_comb"));
        registration.addIngredientInfo(ModItems.TOURMALINE.get(), Component.translatable("jei.terrabrasilis.info.tourmaline"));
        registration.addIngredientInfo(ModItems.CURUPIRA_SEED.get(), Component.translatable("jei.terrabrasilis.info.curupira_seed"));
        registration.addIngredientInfo(ModItems.ALEXANDRITE.get(), Component.translatable("jei.terrabrasilis.info.alexandrite"));
        ModItems.SUPREME_ARMOR.forEach(i -> registration.addIngredientInfo(i.get(), Component.translatable("jei.terrabrasilis.info.supreme")));
        registration.addIngredientInfo(ModItems.FOUR_FORGE.get(), Component.translatable("jei.terrabrasilis.info.four_forge"));
        registration.addIngredientInfo(ModItems.CUCA_COMPASS.get(), Component.translatable("jei.terrabrasilis.info.cuca_compass"));
        registration.addIngredientInfo(ModItems.CUCA_SCALE.get(), Component.translatable("jei.terrabrasilis.info.cuca_scale"));
        registration.addIngredientInfo(ModItems.CUCA_HEAD.get(), Component.translatable("jei.terrabrasilis.info.cuca_scale"));
    }
}
