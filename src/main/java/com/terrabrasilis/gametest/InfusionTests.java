package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;

final class InfusionTests {
    private InfusionTests() {}

    static void register() {
        ModGameTests.test("infusion_applies_fire", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
            base.setDamageValue(10);
            ItemStack out = infuse(h, base).orElseThrow(() -> new IllegalStateException("infusão não casou"));
            h.assertTrue(out.get(ModDataComponents.ELEMENT.get()) == Element.FIRE, "resultado deveria ser de fogo");
            h.assertValueEqual(out.getEnchantments().size(), 1, "mantém o encantamento");
            h.assertValueEqual(out.getDamageValue(), 10, "mantém o desgaste");
            h.assertValueEqual(out.get(DataComponents.ITEM_NAME), Component.translatable("item.terrabrasilis.niobium_steel_sword.fire"),
                    "nome com o elemento");
            h.succeed();
        });
        ModGameTests.test("infusion_keeps_custom_name", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.set(DataComponents.CUSTOM_NAME, Component.literal("Minha"));
            ItemStack out = infuse(h, base).orElseThrow(() -> new IllegalStateException("infusão não casou"));
            h.assertValueEqual(out.get(DataComponents.CUSTOM_NAME), Component.literal("Minha"), "mantém o nome personalizado");
            h.succeed();
        });
        ModGameTests.test("infusion_rejects_elemental_base", h -> {
            ItemStack base = ElementTests.fire(new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(infuse(h, base).isEmpty(), "peça que já tem elemento não aceita outro");
            h.succeed();
        });
        ModGameTests.test("infusion_rejects_other_items", h -> {
            h.assertTrue(infuse(h, new ItemStack(Items.IRON_SWORD)).isEmpty(), "espada de ferro não recebe infusão");
            h.succeed();
        });
        ModGameTests.test("infused_item_still_repairable", h -> {
            ItemStack out = infuse(h, new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get()))
                    .orElseThrow(() -> new IllegalStateException("infusão não casou"));
            h.assertTrue(out.isValidRepairItem(new ItemStack(ModItems.NIOBIUM_STEEL_INGOT.get())), "reparável com lingote de aço de nióbio");
            h.assertTrue(out.is(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL), "continua na tag de upgrade");
            h.succeed();
        });
        ModGameTests.test("eye_duplication_recipe", h -> {
            Item t = ModItems.TOPAZ.get();
            ItemStack out = RecipeTests.craft(h, 3, 3, t, ModItems.BOITATA_EYE.get(), t, t, Items.MAGMA_BLOCK, t, t, t, t)
                    .orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.BOITATA_EYE.get()) && out.getCount() == 2, "1 olho + 7 topázio + magma → 2 olhos");
            h.succeed();
        });
    }

    /** Coloca olho + base + topázio na mesa de ferraria e devolve o resultado, se alguma receita casar. */
    static Optional<ItemStack> infuse(GameTestHelper h, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.BOITATA_EYE.get()), base, new ItemStack(ModItems.TOPAZ.get()));
        return h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }
}
