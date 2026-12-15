package com.terrabrasilis.gametest;

import com.terrabrasilis.cuca.CucaCompassItem;
import com.terrabrasilis.registry.ModItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

/** Bússola da Cuca: a receita na mesa de ferraria e o alvo gravado no item. */
final class CucaCompassTests {
    private CucaCompassTests() {}

    static void register() {
        ModGameTests.test("compass_recipe", h -> {
            var recipes = h.getLevel().getServer().getRecipeManager();
            java.util.function.Function<java.util.List<ItemStack>, ItemStack> craft = items -> {
                var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 2, java.util.stream.Stream.concat(items.stream(),
                        java.util.stream.Stream.generate(() -> ItemStack.EMPTY)).limit(6).toList());
                return recipes.getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
            };
            ItemStack out = craft.apply(java.util.List.of(new ItemStack(Items.COMPASS), new ItemStack(ModItems.TOPAZ.get()), new ItemStack(ModItems.TOURMALINE.get()),
                    new ItemStack(ModItems.ALEXANDRITE.get()), new ItemStack(ModItems.OPAL.get())));
            h.assertTrue(out.is(ModItems.CUCA_COMPASS.get()), "bússola + uma gema de cada elemento vira a Bússola da Cuca");
            h.assertTrue(craft.apply(java.util.List.of(new ItemStack(Items.COMPASS), new ItemStack(ModItems.TOPAZ.get()), new ItemStack(ModItems.TOURMALINE.get()),
                    new ItemStack(ModItems.ALEXANDRITE.get()))).isEmpty(), "faltando uma gema não sai");
            h.assertTrue(craft.apply(java.util.List.of(new ItemStack(Items.CLOCK), new ItemStack(ModItems.TOPAZ.get()), new ItemStack(ModItems.TOURMALINE.get()),
                    new ItemStack(ModItems.ALEXANDRITE.get()), new ItemStack(ModItems.OPAL.get()))).isEmpty(), "outra base não serve");
            SmithingRecipeInput old = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(Items.COMPASS), new ItemStack(ModItems.HEART_OF_THE_FOUR.get()));
            h.assertTrue(recipes.getRecipeFor(RecipeType.SMITHING, old, h.getLevel()).isEmpty(), "a receita antiga, com o Coração, não existe mais");
            h.succeed();
        });
        ModGameTests.test("compass_points_to_lair", h -> {
            ItemStack compass = new ItemStack(ModItems.CUCA_COMPASS.get());
            BlockPos lair = h.absolutePos(new BlockPos(4, 2, 4));
            CucaCompassItem.setTarget(compass, h.getLevel(), Optional.of(lair));
            var target = CucaCompassItem.target(compass).orElse(null);
            h.assertTrue(target != null && target.pos().equals(lair) && target.dimension() == h.getLevel().dimension(), "o alvo gravado é o covil");
            h.assertFalse(compass.get(DataComponents.LODESTONE_TRACKER).tracked(), "não depende de magnetita (o jogo não apaga o alvo)");
            // o tick de bússola do jogo não mexe no alvo
            h.assertTrue(compass.get(DataComponents.LODESTONE_TRACKER).tick(h.getLevel()).target().isPresent(), "o alvo sobrevive ao tick do rastreador");
            h.succeed();
        });
        ModGameTests.test("compass_spins_without_lair", h -> {
            ItemStack compass = new ItemStack(ModItems.CUCA_COMPASS.get());
            h.assertFalse(compass.has(DataComponents.LODESTONE_TRACKER), "recém-feita não tem alvo");
            // o mundo de teste não tem covil: a busca não acha nada e a agulha fica sem alvo
            var pig = h.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(4, 2, 4));
            compass.getItem().inventoryTick(compass, h.getLevel(), pig, EquipmentSlot.MAINHAND);
            h.assertTrue(compass.has(DataComponents.LODESTONE_TRACKER), "a primeira vez na mão já procura");
            h.assertTrue(CucaCompassItem.target(compass).isEmpty(), "sem covil ao alcance: sem alvo");
            CucaCompassItem.setTarget(compass, h.getLevel(), Optional.of(h.absolutePos(new BlockPos(1, 2, 1))));
            CucaCompassItem.setTarget(compass, h.getLevel(), Optional.empty());
            h.assertTrue(CucaCompassItem.target(compass).isEmpty(), "perder o covil apaga o alvo");
            h.succeed();
        });
    }
}
