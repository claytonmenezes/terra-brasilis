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
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Opala: minério, bloco e geração só nos biomas secos (savanas e badlands). */
final class OpalTests {
    private OpalTests() {}

    static void register() {
        ModGameTests.test("opal_ore_drops", h -> {
            var ore = ModBlocks.OPAL_ORE.get().defaultBlockState();
            Item gem = ModItems.OPAL.get();
            h.assertValueEqual(TopazTests.mine(h, ore, new ItemStack(Items.IRON_PICKAXE), new BlockPos(1, 2, 1), gem), 1,
                    "picareta de ferro: 1 opala");
            h.assertValueEqual(TopazTests.mine(h, ore, new ItemStack(Items.STONE_PICKAXE), new BlockPos(4, 2, 1), gem), 0,
                    "picareta de pedra: nada");
            ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
            silk.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
            h.assertValueEqual(TopazTests.mine(h, ore, silk, new BlockPos(1, 2, 4), ModItems.OPAL_ORE.get()), 1,
                    "Toque Suave: o próprio minério");
            h.succeed();
        });
        ModGameTests.test("opal_ore_both_variants", h -> {
            for (var b : new Block[] {ModBlocks.OPAL_ORE.get(), ModBlocks.DEEPSLATE_OPAL_ORE.get()}) {
                h.assertTrue(b.defaultBlockState().is(ModTags.Blocks.ORES_OPAL), b + " em c:ores/opal");
                h.assertTrue(b.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), b + " em mineable/pickaxe");
                h.assertTrue(b.defaultBlockState().is(BlockTags.NEEDS_IRON_TOOL), b + " precisa de ferro");
            }
            h.succeed();
        });
        ModGameTests.test("opal_block_roundtrip", h -> {
            Item o = ModItems.OPAL.get();
            ItemStack block = RecipeTests.craft(h, 3, 3, o, o, o, o, o, o, o, o, o).orElse(ItemStack.EMPTY);
            h.assertTrue(block.is(ModItems.OPAL_BLOCK.get()), "9 opalas → bloco");
            ItemStack back = RecipeTests.craft(h, 1, 1, ModItems.OPAL_BLOCK.get()).orElse(ItemStack.EMPTY);
            h.assertTrue(back.is(o) && back.getCount() == 9, "bloco → 9 opalas");
            h.succeed();
        });
        ModGameTests.test("opal_only_in_dry_biomes", h -> {
            var access = h.getLevel().registryAccess();
            var modifier = access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                    .getOrThrow(ModWorldGen.ADD_OPAL_ORE).value();
            h.assertTrue(modifier instanceof BiomeModifiers.AddFeaturesBiomeModifier, "modificador de features");
            var biomes = ((BiomeModifiers.AddFeaturesBiomeModifier) modifier).biomes();
            var expected = java.util.List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA,
                    Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS);
            h.assertValueEqual(biomes.size(), expected.size(), "seis biomas");
            var lookup = access.lookupOrThrow(Registries.BIOME);
            for (var key : expected) {
                h.assertTrue(biomes.stream().anyMatch(b -> b.is(key)), key + " na lista");
                h.assertTrue(ModWorldGen.isOpalBiome(lookup.getOrThrow(key)), key + " é bioma da opala");
            }
            h.assertTrue(!ModWorldGen.isOpalBiome(lookup.getOrThrow(Biomes.PLAINS)), "planície não é bioma da opala");
            h.assertTrue(!ModWorldGen.isOpalBiome(lookup.getOrThrow(Biomes.LUSH_CAVES)), "caverna verdejante não é bioma da opala");
            h.succeed();
        });
    }
}
