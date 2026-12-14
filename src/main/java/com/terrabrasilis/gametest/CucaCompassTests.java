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
            SmithingRecipeInput input = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(Items.COMPASS), new ItemStack(ModItems.HEART_OF_THE_FOUR.get()));
            ItemStack out = recipes.getRecipeFor(RecipeType.SMITHING, input, h.getLevel()).map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.CUCA_COMPASS.get()), "bússola + Coração dos Quatro, sem molde, vira a Bússola da Cuca");
            SmithingRecipeInput wrong = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(Items.CLOCK), new ItemStack(ModItems.HEART_OF_THE_FOUR.get()));
            h.assertTrue(recipes.getRecipeFor(RecipeType.SMITHING, wrong, h.getLevel()).isEmpty(), "outra base não serve");
            SmithingRecipeInput noHeart = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(Items.COMPASS), new ItemStack(Items.DIAMOND));
            h.assertTrue(recipes.getRecipeFor(RecipeType.SMITHING, noHeart, h.getLevel()).isEmpty(), "sem o Coração não sai");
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
