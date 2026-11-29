package com.terrabrasilis.gametest;

import com.terrabrasilis.datagen.ModWorldGen;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Alexandrita: minério, bloco e geração só nas cavernas verdejantes. */
final class AlexandriteTests {
    private AlexandriteTests() {}

    static void register() {
        ModGameTests.test("alexandrite_ore_drops", h -> {
            var ore = ModBlocks.ALEXANDRITE_ORE.get().defaultBlockState();
            Item gem = ModItems.ALEXANDRITE.get();
            h.assertValueEqual(TopazTests.mine(h, ore, new ItemStack(Items.IRON_PICKAXE), new BlockPos(1, 2, 1), gem), 1,
                    "picareta de ferro: 1 alexandrita");
            h.assertValueEqual(TopazTests.mine(h, ore, new ItemStack(Items.STONE_PICKAXE), new BlockPos(4, 2, 1), gem), 0,
                    "picareta de pedra: nada");
            ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
            silk.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
            h.assertValueEqual(TopazTests.mine(h, ore, silk, new BlockPos(1, 2, 4), ModItems.ALEXANDRITE_ORE.get()), 1,
                    "Toque Suave: o próprio minério");
            h.succeed();
        });
        ModGameTests.test("alexandrite_ore_both_variants", h -> {
            for (var b : new net.minecraft.world.level.block.Block[] {ModBlocks.ALEXANDRITE_ORE.get(), ModBlocks.DEEPSLATE_ALEXANDRITE_ORE.get()}) {
                h.assertTrue(b.defaultBlockState().is(ModTags.Blocks.ORES_ALEXANDRITE), b + " em c:ores/alexandrite");
                h.assertTrue(b.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), b + " em mineable/pickaxe");
                h.assertTrue(b.defaultBlockState().is(BlockTags.NEEDS_IRON_TOOL), b + " precisa de ferro");
            }
            h.succeed();
        });
        ModGameTests.test("alexandrite_block_roundtrip", h -> {
            Item a = ModItems.ALEXANDRITE.get();
            ItemStack block = RecipeTests.craft(h, 3, 3, a, a, a, a, a, a, a, a, a).orElse(ItemStack.EMPTY);
            h.assertTrue(block.is(ModItems.ALEXANDRITE_BLOCK.get()), "9 alexandritas → bloco");
            ItemStack back = RecipeTests.craft(h, 1, 1, ModItems.ALEXANDRITE_BLOCK.get()).orElse(ItemStack.EMPTY);
            h.assertTrue(back.is(a) && back.getCount() == 9, "bloco → 9 alexandritas");
            h.succeed();
        });
        ModGameTests.test("alexandrite_only_in_lush_caves", h -> {
            var modifier = h.getLevel().registryAccess().lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                    .getOrThrow(ModWorldGen.ADD_ALEXANDRITE).value();
            h.assertTrue(modifier instanceof BiomeModifiers.AddFeaturesBiomeModifier, "modificador de features");
            var biomes = ((BiomeModifiers.AddFeaturesBiomeModifier) modifier).biomes();
            h.assertValueEqual(biomes.size(), 1, "um bioma só");
            h.assertTrue(biomes.get(0).is(Biomes.LUSH_CAVES), "cavernas verdejantes");
            h.succeed();
        });
    }
}
