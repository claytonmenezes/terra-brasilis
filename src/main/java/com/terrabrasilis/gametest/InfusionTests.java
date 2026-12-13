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
        ModGameTests.test("water_infusion_applies", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
            ItemStack out = infuseWater(h, base).orElseThrow(() -> new IllegalStateException("infusão de água não casou"));
            h.assertTrue(out.get(ModDataComponents.ELEMENT.get()) == Element.WATER, "resultado deveria ser de água");
            h.assertValueEqual(out.getEnchantments().size(), 1, "mantém o encantamento");
            h.assertValueEqual(out.get(DataComponents.ITEM_NAME), Component.translatable("item.terrabrasilis.niobium_steel_sword.water"),
                    "nome com o elemento água");
            h.succeed();
        });
        ModGameTests.test("water_infusion_rejects_fire_base", h -> {
            ItemStack base = ElementTests.fire(new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(infuseWater(h, base).isEmpty(), "peça de fogo não aceita água");
            h.succeed();
        });
        ModGameTests.test("fire_infusion_rejects_water_base", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.set(ModDataComponents.ELEMENT.get(), Element.WATER);
            h.assertTrue(infuse(h, base).isEmpty(), "peça de água não aceita fogo");
            h.succeed();
        });
        ModGameTests.test("water_item_repairable", h -> {
            ItemStack out = infuseWater(h, new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get()))
                    .orElseThrow(() -> new IllegalStateException("infusão de água não casou"));
            h.assertTrue(out.isValidRepairItem(new ItemStack(ModItems.NIOBIUM_STEEL_INGOT.get())), "reparável com lingote de aço de nióbio");
            h.assertTrue(out.is(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL), "continua na tag de upgrade");
            h.succeed();
        });
        ModGameTests.test("comb_duplication_recipe", h -> {
            Item t = ModItems.TOURMALINE.get();
            ItemStack out = RecipeTests.craft(h, 3, 3, t, ModItems.IARA_COMB.get(), t, t, Items.PRISMARINE, t, t, t, t)
                    .orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.IARA_COMB.get()) && out.getCount() == 2, "1 pente + 7 turmalina + prismarinho → 2 pentes");
            h.succeed();
        });
        ModGameTests.test("mata_infusion", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
            ItemStack out = infuseMata(h, base).orElseThrow(() -> new IllegalStateException("infusão da mata não casou"));
            h.assertTrue(out.get(ModDataComponents.ELEMENT.get()) == Element.MATA, "resultado deveria ser da mata");
            h.assertValueEqual(out.getEnchantments().size(), 1, "mantém o encantamento");
            h.assertValueEqual(out.get(DataComponents.ITEM_NAME), Component.translatable("item.terrabrasilis.niobium_steel_sword.mata"),
                    "nome com o elemento mata");
            h.succeed();
        });
        ModGameTests.test("mata_infusion_rejects_elemental_base", h -> {
            h.assertTrue(infuseMata(h, ElementTests.fire(new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()))).isEmpty(), "fogo recusado");
            ItemStack water = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            water.set(ModDataComponents.ELEMENT.get(), Element.WATER);
            h.assertTrue(infuseMata(h, water).isEmpty(), "água recusada");
            h.succeed();
        });
        ModGameTests.test("curupira_seed_duplication", h -> {
            Item a = ModItems.ALEXANDRITE.get();
            ItemStack out = RecipeTests.craft(h, 3, 3, a, ModItems.CURUPIRA_SEED.get(), a, a, Items.MOSS_BLOCK, a, a, a, a)
                    .orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.CURUPIRA_SEED.get()) && out.getCount() == 2, "1 semente + 7 alexandrita + musgo → 2 sementes");
            h.succeed();
        });
        ModGameTests.test("air_infusion", h -> {
            ItemStack base = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            base.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
            ItemStack out = infuseAir(h, base).orElseThrow(() -> new IllegalStateException("infusão do ar não casou"));
            h.assertTrue(out.get(ModDataComponents.ELEMENT.get()) == Element.AIR, "resultado deveria ser do ar");
            h.assertValueEqual(out.getEnchantments().size(), 1, "mantém o encantamento");
            h.assertValueEqual(out.get(DataComponents.ITEM_NAME), Component.translatable("item.terrabrasilis.niobium_steel_sword.air"),
                    "nome com o elemento ar");
            h.succeed();
        });
        ModGameTests.test("air_infusion_rejects_elemental_base", h -> {
            h.assertTrue(infuseAir(h, ElementTests.fire(new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()))).isEmpty(), "fogo recusado");
            ItemStack mata = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            mata.set(ModDataComponents.ELEMENT.get(), Element.MATA);
            h.assertTrue(infuseAir(h, mata).isEmpty(), "mata recusada");
            h.succeed();
        });
        ModGameTests.test("matinta_feather_duplication", h -> {
            Item o = ModItems.OPAL.get();
            ItemStack out = RecipeTests.craft(h, 3, 3, o, ModItems.MATINTA_FEATHER.get(), o, o, Items.FEATHER, o, o, o, o)
                    .orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.MATINTA_FEATHER.get()) && out.getCount() == 2, "1 pena + 7 opalas + pena comum → 2 penas");
            h.succeed();
        });
        ModGameTests.test("mata_creatures_tag", h -> {
            h.assertTrue(com.terrabrasilis.registry.ModEntities.CURUPIRA.get().builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES), "curupira");
            h.assertTrue(net.minecraft.world.entity.EntityTypes.BOGGED.builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES), "bogged");
            h.assertFalse(net.minecraft.world.entity.EntityTypes.CREAKING.builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES), "creaking fica de fora");
            h.assertFalse(net.minecraft.world.entity.EntityTypes.ZOMBIE.builtInRegistryHolder().is(ModTags.Entities.MATA_CREATURES), "zumbi não");
            h.succeed();
        });
        ModGameTests.test("air_creatures_tag", h -> {
            for (var type : new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityTypes.PHANTOM,
                    net.minecraft.world.entity.EntityTypes.VEX, net.minecraft.world.entity.EntityTypes.BREEZE}) {
                h.assertTrue(type.builtInRegistryHolder().is(ModTags.Entities.AIR_CREATURES), type + " é criatura do ar");
            }
            h.assertTrue(com.terrabrasilis.registry.ModEntities.MATINTA.get().builtInRegistryHolder().is(ModTags.Entities.AIR_CREATURES), "matinta");
            h.assertFalse(net.minecraft.world.entity.EntityTypes.ZOMBIE.builtInRegistryHolder().is(ModTags.Entities.AIR_CREATURES), "zumbi não");
            h.succeed();
        });
        ModGameTests.test("water_creatures_tag", h -> {
            for (var type : new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityTypes.DROWNED,
                    net.minecraft.world.entity.EntityTypes.GUARDIAN, net.minecraft.world.entity.EntityTypes.ELDER_GUARDIAN,
                    com.terrabrasilis.registry.ModEntities.IARA.get()}) {
                h.assertTrue(type.builtInRegistryHolder().is(ModTags.Entities.WATER_CREATURES), type + " é criatura da água");
            }
            h.assertFalse(net.minecraft.world.entity.EntityTypes.ZOMBIE.builtInRegistryHolder().is(ModTags.Entities.WATER_CREATURES), "zumbi não");
            h.succeed();
        });
    }

    /** Semente + base + alexandrita na mesa de ferraria. */
    static Optional<ItemStack> infuseMata(GameTestHelper h, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.CURUPIRA_SEED.get()), base, new ItemStack(ModItems.ALEXANDRITE.get()));
        return h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }

    /** Pena + base + opala na mesa de ferraria. */
    static Optional<ItemStack> infuseAir(GameTestHelper h, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.MATINTA_FEATHER.get()), base, new ItemStack(ModItems.OPAL.get()));
        return h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }

    /** Pente + base + turmalina na mesa de ferraria. */
    static Optional<ItemStack> infuseWater(GameTestHelper h, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.IARA_COMB.get()), base, new ItemStack(ModItems.TOURMALINE.get()));
        return h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }

    /** Coloca olho + base + topázio na mesa de ferraria e devolve o resultado, se alguma receita casar. */
    static Optional<ItemStack> infuse(GameTestHelper h, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.BOITATA_EYE.get()), base, new ItemStack(ModItems.TOPAZ.get()));
        return h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, h.getLevel())
                .map(r -> r.value().assemble(input));
    }
}
