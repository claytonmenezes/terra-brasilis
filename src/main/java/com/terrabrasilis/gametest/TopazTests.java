package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

final class TopazTests {
    private TopazTests() {}

    static void register() {
        ModGameTests.test("topaz_cluster_drops_gems", h -> {
            int withPick = mine(h, cluster(), new ItemStack(Items.IRON_PICKAXE), new BlockPos(1, 2, 1), ModItems.TOPAZ.get());
            h.assertTrue(withPick >= 2 && withPick <= 4, "cristal com picareta deveria dar 2 a 4 topázios, deu " + withPick);
            ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
            silk.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
            h.assertValueEqual(mine(h, cluster(), silk, new BlockPos(4, 2, 1), ModItems.TOPAZ_CLUSTER.get()), 1,
                    "Toque Suave deveria dropar o próprio cristal");
            h.assertValueEqual(mine(h, cluster(), ItemStack.EMPTY, new BlockPos(1, 2, 4), ModItems.TOPAZ.get()), 1,
                    "sem picareta o cristal deveria dar 1 topázio");
            h.succeed();
        });
        ModGameTests.test("topaz_ore_needs_iron", h -> {
            BlockState ore = ModBlocks.TOPAZ_ORE.get().defaultBlockState();
            h.assertTrue(ore.is(BlockTags.NEEDS_IRON_TOOL) && ore.is(BlockTags.MINEABLE_WITH_PICKAXE), "rocha com topázio: picareta de ferro");
            h.assertValueEqual(mine(h, ore, new ItemStack(Items.STONE_PICKAXE), new BlockPos(1, 2, 1), ModItems.TOPAZ.get()), 0,
                    "picareta de pedra não deveria dropar topázio");
            h.assertValueEqual(mine(h, ore, new ItemStack(Items.IRON_PICKAXE), new BlockPos(4, 2, 4), ModItems.TOPAZ.get()), 1,
                    "picareta de ferro deveria dropar 1 topázio");
            h.succeed();
        });
        ModGameTests.test("topaz_cluster_light", h -> {
            h.assertValueEqual(cluster().getLightEmission(), 4, "luz do cristal de topázio");
            h.succeed();
        });
        ModGameTests.test("topaz_block_roundtrip", h -> {
            Item t = ModItems.TOPAZ.get();
            ItemStack block = RecipeTests.craft(h, 3, 3, t, t, t, t, t, t, t, t, t).orElse(ItemStack.EMPTY);
            h.assertTrue(block.is(ModItems.TOPAZ_BLOCK.get()), "9 topázios → bloco");
            ItemStack back = RecipeTests.craft(h, 1, 1, ModItems.TOPAZ_BLOCK.get()).orElse(ItemStack.EMPTY);
            h.assertTrue(back.is(t) && back.getCount() == 9, "bloco → 9 topázios");
            h.succeed();
        });
    }

    private static BlockState cluster() {
        return ModBlocks.TOPAZ_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
    }

    /** Coloca o bloco sobre pedra, quebra com a ferramenta (jogador de sobrevivência) e conta os itens dropados. */
    static int mine(GameTestHelper h, BlockState state, ItemStack tool, BlockPos rel, Item counted) {
        h.setBlock(rel.below(), Blocks.STONE);
        h.setBlock(rel, state);
        ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, rel.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        BlockPos abs = h.absolutePos(rel);
        player.gameMode.destroyBlock(abs);
        int n = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(1.5)).stream()
                .filter(e -> e.getItem().is(counted)).mapToInt(e -> e.getItem().getCount()).sum();
        h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(1.5)).forEach(ItemEntity::discard);
        return n;
    }
}
