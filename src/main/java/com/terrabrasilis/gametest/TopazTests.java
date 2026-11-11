package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.topazio.TopazCrystalFeature;
import com.terrabrasilis.topazio.TopazGeodeFeature;
import net.minecraft.util.RandomSource;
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
        ModGameTests.test("topaz_crystal_feature_on_wall", h -> {
            fillStone(h, new BlockPos(1, 2, 4), new BlockPos(5, 6, 4)); // parede com ar na frente (z = 3)
            boolean placed = new TopazCrystalFeature().place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(),
                    RandomSource.create(42), h.absolutePos(new BlockPos(3, 4, 4)));
            h.assertTrue(placed, "deveria colocar topázio na parede");
            h.assertTrue(count(h, new BlockPos(0, 1, 2), new BlockPos(6, 7, 6), ModBlocks.TOPAZ_ORE.get()) >= 1, "veio de rocha com topázio");
            boolean attached = false;
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 2), new BlockPos(6, 7, 6))) {
                BlockState st = h.getBlockState(p);
                if (st.is(ModBlocks.TOPAZ_CLUSTER.get())) {
                    Direction facing = st.getValue(AmethystClusterBlock.FACING);
                    h.assertTrue(h.getBlockState(p.relative(facing.getOpposite())).is(ModBlocks.TOPAZ_ORE.get()), "cristal preso na rocha com topázio");
                    attached = true;
                }
            }
            h.assertTrue(attached, "deveria nascer ao menos um cristal virado para o ar");
            h.succeed();
        });
        ModGameTests.test("topaz_crystal_feature_needs_air", h -> {
            fillStone(h, new BlockPos(0, 1, 0), new BlockPos(6, 7, 6));
            boolean placed = new TopazCrystalFeature().place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(),
                    RandomSource.create(42), h.absolutePos(new BlockPos(3, 4, 3)));
            h.assertFalse(placed, "pedra maciça sem ar por perto: não coloca nada");
            h.assertValueEqual(count(h, new BlockPos(0, 1, 0), new BlockPos(6, 7, 6), ModBlocks.TOPAZ_ORE.get()), 0, "nada mudou");
            h.succeed();
        });
        ModGameTests.test("topaz_geode_feature", h -> {
            fillStone(h, new BlockPos(0, 1, 0), new BlockPos(6, 7, 6));
            boolean placed = new TopazGeodeFeature().place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(),
                    RandomSource.create(7), h.absolutePos(new BlockPos(3, 4, 3)));
            h.assertTrue(placed, "drusa colocada no cubo de pedra");
            h.assertTrue(h.getBlockState(new BlockPos(3, 4, 3)).isAir() || h.getBlockState(new BlockPos(3, 4, 3)).is(ModBlocks.TOPAZ_CLUSTER.get()),
                    "interior oco");
            h.assertTrue(h.getBlockState(new BlockPos(0, 4, 3)).is(Blocks.STONE), "por fora continua pedra (fechada)");
            h.assertTrue(count(h, new BlockPos(0, 1, 0), new BlockPos(6, 7, 6), ModBlocks.TOPAZ_CLUSTER.get()) >= 3, "ao menos 3 cristais dentro");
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

    /** Preenche com pedra o paralelepípedo relativo [from, to]. */
    private static void fillStone(GameTestHelper h, BlockPos from, BlockPos to) {
        BlockPos.betweenClosed(from, to).forEach(p -> h.setBlock(p, Blocks.STONE));
    }

    private static int count(GameTestHelper h, BlockPos from, BlockPos to, net.minecraft.world.level.block.Block block) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) if (h.getBlockState(p).is(block)) n++;
        return n;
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
