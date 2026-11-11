package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

final class NiobiumTests {
    private NiobiumTests() {}

    static void register() {
        ModGameTests.test("ore_needs_iron_pickaxe", h -> {
            h.assertValueEqual(mineAndCount(h, ModBlocks.NIOBIUM_ORE.get(), Items.STONE_PICKAXE, new BlockPos(2, 1, 2)), 0,
                    "picareta de pedra não deveria dropar nióbio bruto");
            h.assertValueEqual(mineAndCount(h, ModBlocks.NIOBIUM_ORE.get(), Items.IRON_PICKAXE, new BlockPos(5, 1, 5)), 1,
                    "picareta de ferro deveria dropar 1 nióbio bruto");
            h.succeed();
        });
        ModGameTests.test("deepslate_ore_drops_raw", h -> {
            h.assertValueEqual(mineAndCount(h, ModBlocks.DEEPSLATE_NIOBIUM_ORE.get(), Items.IRON_PICKAXE, new BlockPos(3, 1, 3)), 1,
                    "minério de ardósia deveria dropar 1 nióbio bruto");
            h.succeed();
        });
        ModGameTests.test("steel_block_is_beacon_base", h -> {
            h.assertTrue(ModBlocks.NIOBIUM_STEEL_BLOCK.get().defaultBlockState().is(BlockTags.BEACON_BASE_BLOCKS),
                    "bloco de aço de nióbio deveria ser base de sinalizador");
            h.succeed();
        });
    }

    /** Minera o bloco com a ferramenta dada (jogador de sobrevivência) e conta os nióbios brutos dropados. */
    static int mineAndCount(GameTestHelper h, Block block, Item tool, BlockPos rel) {
        h.setBlock(rel, block);
        ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, rel.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
        BlockPos abs = h.absolutePos(rel);
        player.gameMode.destroyBlock(abs);
        Item raw = ModItems.RAW_NIOBIUM.get();
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(1.5)).stream()
                .filter(e -> e.getItem().is(raw))
                .mapToInt(e -> e.getItem().getCount())
                .sum();
    }
}
