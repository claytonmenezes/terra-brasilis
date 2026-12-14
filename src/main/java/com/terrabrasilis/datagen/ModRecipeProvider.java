package com.terrabrasilis.datagen;

import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.ElementInfusionRecipe;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.world.item.crafting.Ingredient;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void buildRecipes() {
        // Nióbio só funde no alto-forno (processo "industrial"); não há receita de fornalha comum.
        blastOnly(List.of(ModItems.RAW_NIOBIUM.get(), ModItems.NIOBIUM_ORE.get(), ModItems.DEEPSLATE_NIOBIUM_ORE.get()),
                ModItems.NIOBIUM_INGOT.get(), 0.7f, 100, "niobium_ingot");

        // Liga: 1 nióbio + 3 ferro → 4 aço de nióbio.
        shapeless(RecipeCategory.MISC, ModItems.NIOBIUM_STEEL_INGOT.get(), 4)
                .requires(ModItems.NIOBIUM_INGOT.get())
                .requires(Items.IRON_INGOT, 3)
                .unlockedBy("has_niobium_ingot", has(ModItems.NIOBIUM_INGOT.get()))
                .save(output);

        niobiumSteelEquipment();
        elements();

        shaped(RecipeCategory.TOOLS, ModItems.SIEVE.get())
                .define('S', Items.STICK).define('T', Items.STRING)
                .pattern("STS").pattern("TTT").pattern("STS")
                .unlockedBy("has_string", has(Items.STRING))
                .save(output);

        storage(ModItems.RAW_NIOBIUM.get(), ModItems.RAW_NIOBIUM_BLOCK.get());
        storage(ModItems.NIOBIUM_INGOT.get(), ModItems.NIOBIUM_BLOCK.get());
        storage(ModItems.NIOBIUM_STEEL_INGOT.get(), ModItems.NIOBIUM_STEEL_BLOCK.get());
        storage(ModItems.TOPAZ.get(), ModItems.TOPAZ_BLOCK.get());
        storage(ModItems.ALEXANDRITE.get(), ModItems.ALEXANDRITE_BLOCK.get());
        storage(ModItems.OPAL.get(), ModItems.OPAL_BLOCK.get());
        storage(ModItems.TOURMALINE.get(), ModItems.TOURMALINE_BLOCK.get());
    }

    /** Equipamento no formato vanilla, trocando o material por lingote de aço de nióbio. */
    private void niobiumSteelEquipment() {
        ItemLike m = ModItems.NIOBIUM_STEEL_INGOT.get();
        tool(ModItems.NIOBIUM_STEEL_SWORD.get(), m, "X", "X", "#");
        tool(ModItems.NIOBIUM_STEEL_SHOVEL.get(), m, "X", "#", "#");
        tool(ModItems.NIOBIUM_STEEL_PICKAXE.get(), m, "XXX", " # ", " # ");
        tool(ModItems.NIOBIUM_STEEL_AXE.get(), m, "XX", "X#", " #");
        tool(ModItems.NIOBIUM_STEEL_HOE.get(), m, "XX", " #", " #");
        tool(ModItems.NIOBIUM_STEEL_MACHETE.get(), m, "  X", " X ", "#  ");
        armor(ModItems.NIOBIUM_STEEL_HELMET.get(), m, "XXX", "X X");
        armor(ModItems.NIOBIUM_STEEL_CHESTPLATE.get(), m, "X X", "XXX", "XXX");
        armor(ModItems.NIOBIUM_STEEL_LEGGINGS.get(), m, "XXX", "X X", "X X");
        armor(ModItems.NIOBIUM_STEEL_BOOTS.get(), m, "X X", "X X");
    }

    private void tool(ItemLike result, ItemLike material, String... pattern) {
        var b = shaped(RecipeCategory.TOOLS, result).define('X', material).define('#', Items.STICK);
        for (String row : pattern) b.pattern(row);
        b.unlockedBy(getHasName(material), has(material)).save(output);
    }

    private void armor(ItemLike result, ItemLike material, String... pattern) {
        var b = shaped(RecipeCategory.COMBAT, result).define('X', material);
        for (String row : pattern) b.pattern(row);
        b.unlockedBy(getHasName(material), has(material)).save(output);
    }

    /** Infusões de fogo e de água (mesa de ferraria) e duplicação dos moldes. */
    private void elements() {
        output.accept(key("fire_infusion"), new ElementInfusionRecipe(new Recipe.CommonInfo(true),
                Ingredient.of(ModItems.BOITATA_EYE.get()), tag(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL),
                Ingredient.of(ModItems.TOPAZ.get()), Element.FIRE), null);
        shaped(RecipeCategory.MISC, ModItems.BOITATA_EYE.get(), 2)
                .define('T', ModItems.TOPAZ.get()).define('E', ModItems.BOITATA_EYE.get()).define('M', Items.MAGMA_BLOCK)
                .pattern("TET").pattern("TMT").pattern("TTT")
                .unlockedBy("has_boitata_eye", has(ModItems.BOITATA_EYE.get()))
                .save(output, key("boitata_eye_duplication"));
        output.accept(key("water_infusion"), new ElementInfusionRecipe(new Recipe.CommonInfo(true),
                Ingredient.of(ModItems.IARA_COMB.get()), tag(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL),
                Ingredient.of(ModItems.TOURMALINE.get()), Element.WATER), null);
        shaped(RecipeCategory.MISC, ModItems.IARA_COMB.get(), 2)
                .define('T', ModItems.TOURMALINE.get()).define('C', ModItems.IARA_COMB.get()).define('P', Items.PRISMARINE)
                .pattern("TCT").pattern("TPT").pattern("TTT")
                .unlockedBy("has_iara_comb", has(ModItems.IARA_COMB.get()))
                .save(output, key("iara_comb_duplication"));
        shaped(RecipeCategory.MISC, ModItems.OFFERING_BASKET.get())
                .define('H', Items.HONEY_BOTTLE).define('S', Items.SWEET_BERRIES).define('G', Items.GLOW_BERRIES)
                .define('B', Items.BREAD).define('W', tag(ItemTags.PLANKS))
                .pattern("HSG").pattern("WBW").pattern("WWW")
                .unlockedBy("has_honey", has(Items.HONEY_BOTTLE))
                .save(output, key("offering_basket"));
        // Sem desbloqueio por inventário: a promessa à Matinta libera a receita (gatilho impossível = nunca dispara sozinho).
        shaped(RecipeCategory.MISC, ModItems.ROPE_TOBACCO.get())
                .define('L', tag(ModTags.Items.TOBACCO_LEAVES)).define('S', Items.STRING)
                .pattern("LLL").pattern(" S ")
                .unlockedBy("never", net.minecraft.advancements.triggers.CriteriaTriggers.IMPOSSIBLE.createCriterion(
                        new net.minecraft.advancements.triggers.ImpossibleTrigger.TriggerInstance()))
                .save(output, key("rope_tobacco"));
        output.accept(key("mata_infusion"), new ElementInfusionRecipe(new Recipe.CommonInfo(true),
                Ingredient.of(ModItems.CURUPIRA_SEED.get()), tag(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL),
                Ingredient.of(ModItems.ALEXANDRITE.get()), Element.MATA), null);
        shaped(RecipeCategory.MISC, ModItems.CURUPIRA_SEED.get(), 2)
                .define('A', ModItems.ALEXANDRITE.get()).define('S', ModItems.CURUPIRA_SEED.get()).define('M', Items.MOSS_BLOCK)
                .pattern("ASA").pattern("AMA").pattern("AAA")
                .unlockedBy("has_curupira_seed", has(ModItems.CURUPIRA_SEED.get()))
                .save(output, key("curupira_seed_duplication"));
        output.accept(key("air_infusion"), new ElementInfusionRecipe(new Recipe.CommonInfo(true),
                Ingredient.of(ModItems.MATINTA_FEATHER.get()), tag(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL),
                Ingredient.of(ModItems.OPAL.get()), Element.AIR), null);
        shaped(RecipeCategory.MISC, ModItems.MATINTA_FEATHER.get(), 2)
                .define('O', ModItems.OPAL.get()).define('P', ModItems.MATINTA_FEATHER.get()).define('F', Items.FEATHER)
                .pattern("OPO").pattern("OFO").pattern("OOO")
                .unlockedBy("has_matinta_feather", has(ModItems.MATINTA_FEATHER.get()))
                .save(output, key("matinta_feather_duplication"));
        // Coração dos Quatro: os quatro moldes nos lados, as quatro gemas nos cantos, aço no centro
        shaped(RecipeCategory.MISC, ModItems.HEART_OF_THE_FOUR.get())
                .define('E', ModItems.BOITATA_EYE.get()).define('C', ModItems.IARA_COMB.get())
                .define('S', ModItems.CURUPIRA_SEED.get()).define('F', ModItems.MATINTA_FEATHER.get())
                .define('t', ModItems.TOPAZ.get()).define('u', ModItems.TOURMALINE.get())
                .define('a', ModItems.ALEXANDRITE.get()).define('o', ModItems.OPAL.get())
                .define('N', ModItems.NIOBIUM_STEEL_INGOT.get())
                .pattern("tEu").pattern("CNS").pattern("aFo")
                .unlockedBy("has_matinta_feather", has(ModItems.MATINTA_FEATHER.get()))
                .save(output, key("heart_of_the_four"));
        shaped(RecipeCategory.DECORATIONS, ModItems.FOUR_FORGE.get())
                .define('N', ModItems.NIOBIUM_STEEL_INGOT.get()).define('M', Items.SMITHING_TABLE)
                .define('t', ModItems.TOPAZ.get()).define('u', ModItems.TOURMALINE.get())
                .define('a', ModItems.ALEXANDRITE.get()).define('o', ModItems.OPAL.get())
                .pattern("NtN").pattern("uMa").pattern("NoN")
                .unlockedBy("has_opal", has(ModItems.OPAL.get()))
                .save(output, key("four_forge"));
    }

    /** 9 itens ↔ 1 bloco, com IDs no namespace do mod ({@code <bloco>} e {@code <item>_from_<bloco>}). */
    protected void storage(ItemLike item, ItemLike block) {
        String itemName = getItemName(item);
        String blockName = getItemName(block);
        shaped(RecipeCategory.BUILDING_BLOCKS, block)
                .define('#', item).pattern("###").pattern("###").pattern("###")
                .unlockedBy(getHasName(item), has(item))
                .save(output, key(blockName));
        shapeless(RecipeCategory.MISC, item, 9)
                .requires(block)
                .unlockedBy(getHasName(block), has(block))
                .save(output, key(itemName + "_from_" + blockName));
    }

    private static ResourceKey<Recipe<?>> key(String path) {
        return ResourceKey.create(Registries.RECIPE, TerraBrasilis.id(path));
    }

    /** Receita apenas de alto-forno (sem fornalha comum). */
    protected void blastOnly(List<ItemLike> inputs, ItemLike output, float xp, int ticks, String group) {
        oreBlasting(inputs, RecipeCategory.MISC, CookingBookCategory.MISC, output, xp, ticks, group);
    }
}
