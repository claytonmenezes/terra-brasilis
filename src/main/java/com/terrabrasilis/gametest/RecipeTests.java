package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;

final class RecipeTests {
    private RecipeTests() {}

    static void register() {
        ModGameTests.test("alloy_recipe_gives_four", h -> {
            ItemStack out = craft(h, 2, 2, ModItems.NIOBIUM_INGOT.get(), Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT)
                    .orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.NIOBIUM_STEEL_INGOT.get()), "liga deveria gerar aço de nióbio, gerou " + out);
            h.assertValueEqual(out.getCount(), 4, "quantidade da liga");
            h.succeed();
        });
        ModGameTests.test("blast_furnace_smelts_raw", h -> {
            var r = h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.BLASTING,
                    new SingleRecipeInput(new ItemStack(ModItems.RAW_NIOBIUM.get())), h.getLevel());
            h.assertTrue(r.isPresent(), "alto-forno deveria fundir nióbio bruto");
            h.assertTrue(r.get().value().assemble(new SingleRecipeInput(new ItemStack(ModItems.RAW_NIOBIUM.get())))
                    .is(ModItems.NIOBIUM_INGOT.get()), "resultado deveria ser lingote de nióbio");
            h.succeed();
        });
        ModGameTests.test("furnace_does_not_smelt_raw", h -> {
            var r = h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING,
                    new SingleRecipeInput(new ItemStack(ModItems.RAW_NIOBIUM.get())), h.getLevel());
            h.assertFalse(r.isPresent(), "fornalha comum não deveria fundir nióbio bruto");
            h.succeed();
        });
        ModGameTests.test("storage_blocks_roundtrip", h -> {
            ItemLike ingot = ModItems.NIOBIUM_STEEL_INGOT.get();
            ItemStack block = craft(h, 3, 3, ingot, ingot, ingot, ingot, ingot, ingot, ingot, ingot, ingot).orElse(ItemStack.EMPTY);
            h.assertTrue(block.is(ModItems.NIOBIUM_STEEL_BLOCK.get()), "9 lingotes → bloco");
            ItemStack back = craft(h, 1, 1, ModItems.NIOBIUM_STEEL_BLOCK.get()).orElse(ItemStack.EMPTY);
            h.assertTrue(back.is(ModItems.NIOBIUM_STEEL_INGOT.get()) && back.getCount() == 9, "bloco → 9 lingotes");
            h.succeed();
        });
    }

    /** Monta uma grade de crafting com os itens (linha a linha) e retorna o resultado, se houver receita. */
    static Optional<ItemStack> craft(GameTestHelper h, int w, int hgt, ItemLike... items) {
        List<ItemStack> stacks = java.util.Arrays.stream(items).map(ItemStack::new).toList();
        CraftingInput input = CraftingInput.of(w, hgt, stacks);
        return h.getLevel().getServer().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }
}
