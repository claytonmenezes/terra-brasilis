package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import com.terrabrasilis.turmalina.Panning;
import com.terrabrasilis.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import com.terrabrasilis.turmalina.TourmalineRiverbedFeature;

final class TourmalineTests {
    private TourmalineTests() {}

    static void register() {
        ModGameTests.test("tourmaline_cluster_drops_gems", h -> {
            int withPick = TopazTests.mine(h, cluster(), new ItemStack(Items.IRON_PICKAXE), new BlockPos(1, 2, 1), ModItems.TOURMALINE.get());
            h.assertTrue(withPick >= 2 && withPick <= 4, "cristal com picareta deveria dar 2 a 4 turmalinas, deu " + withPick);
            h.assertValueEqual(TopazTests.mine(h, cluster(), silk(h, Items.IRON_PICKAXE), new BlockPos(4, 2, 1),
                    ModItems.TOURMALINE_CLUSTER.get()), 1, "Toque Suave deveria dropar o próprio cristal");
            h.assertValueEqual(TopazTests.mine(h, cluster(), ItemStack.EMPTY, new BlockPos(1, 2, 4), ModItems.TOURMALINE.get()), 1,
                    "sem picareta o cristal deveria dar 1 turmalina");
            h.succeed();
        });
        ModGameTests.test("tourmaline_cluster_waterlogs", h -> {
            BlockPos pos = new BlockPos(2, 2, 2);
            h.setBlock(pos.below(), Blocks.STONE);
            h.setBlock(pos, Blocks.WATER);
            BlockState placed = cluster().setValue(BlockStateProperties.WATERLOGGED, true);
            h.setBlock(pos, placed);
            BlockState st = h.getBlockState(pos);
            h.assertTrue(st.is(ModBlocks.TOURMALINE_CLUSTER.get()) && st.getValue(BlockStateProperties.WATERLOGGED),
                    "cristal de turmalina deveria ficar submerso");
            h.assertValueEqual(st.getLightEmission(), 4, "luz do cristal de turmalina");
            h.succeed();
        });
        ModGameTests.test("tourmaline_gravel_drops", h -> {
            BlockState gravel = ModBlocks.TOURMALINE_GRAVEL.get().defaultBlockState();
            h.assertTrue(gravel.is(BlockTags.MINEABLE_WITH_SHOVEL), "cascalho com turmalina: pá");
            h.assertValueEqual(TopazTests.mine(h, gravel, new ItemStack(Items.IRON_SHOVEL), new BlockPos(1, 2, 1), ModItems.TOURMALINE.get()), 1,
                    "com pá deveria dar 1 turmalina");
            h.assertValueEqual(TopazTests.mine(h, gravel, ItemStack.EMPTY, new BlockPos(4, 2, 1), ModItems.TOURMALINE.get()), 1,
                    "com a mão deveria dar 1 turmalina");
            h.assertValueEqual(TopazTests.mine(h, gravel, silk(h, Items.IRON_SHOVEL), new BlockPos(1, 2, 4),
                    ModItems.TOURMALINE_GRAVEL.get()), 1, "Toque Suave deveria dropar o próprio bloco");
            h.succeed();
        });
        ModGameTests.test("tourmaline_gravel_falls", h -> {
            BlockPos pos = new BlockPos(2, 5, 2);
            h.setBlock(pos, ModBlocks.TOURMALINE_GRAVEL.get());
            AABB box = new AABB(h.absolutePos(pos)).inflate(2);
            h.succeedWhen(() -> h.assertTrue(!h.getLevel().getEntitiesOfClass(FallingBlockEntity.class, box).isEmpty(),
                    "cascalho com turmalina sobre o ar deveria cair"));
        });
        ModGameTests.test("tourmaline_block_roundtrip", h -> {
            Item t = ModItems.TOURMALINE.get();
            ItemStack block = RecipeTests.craft(h, 3, 3, t, t, t, t, t, t, t, t, t).orElse(ItemStack.EMPTY);
            h.assertTrue(block.is(ModItems.TOURMALINE_BLOCK.get()), "9 turmalinas → bloco");
            ItemStack back = RecipeTests.craft(h, 1, 1, ModItems.TOURMALINE_BLOCK.get()).orElse(ItemStack.EMPTY);
            h.assertTrue(back.is(t) && back.getCount() == 9, "bloco → 9 turmalinas");
            h.succeed();
        });
        ModGameTests.test("riverbed_feature_places", h -> {
            riverbed(h, true);
            boolean placed = new TourmalineRiverbedFeature().place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(),
                    RandomSource.create(42), h.absolutePos(new BlockPos(3, 2, 3)));
            h.assertTrue(placed, "deveria colocar turmalina no fundo do rio");
            int gravel = 0, clusters = 0;
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 4, 6))) {
                BlockState st = h.getBlockState(p);
                if (st.is(ModBlocks.TOURMALINE_GRAVEL.get())) gravel++;
                if (st.is(ModBlocks.TOURMALINE_CLUSTER.get())) {
                    clusters++;
                    h.assertTrue(st.getValue(BlockStateProperties.WATERLOGGED), "cristal submerso");
                    h.assertTrue(st.getValue(AmethystClusterBlock.FACING) == Direction.UP, "cristal virado para cima");
                    h.assertTrue(h.getBlockState(p.below()).is(ModBlocks.TOURMALINE_GRAVEL.get()), "cristal sobre a mancha");
                }
            }
            h.assertTrue(gravel >= 1 && clusters >= 1, "mancha (" + gravel + ") e cristais (" + clusters + ")");
            h.succeed();
        });
        ModGameTests.test("riverbed_feature_needs_water", h -> {
            riverbed(h, false);
            boolean placed = new TourmalineRiverbedFeature().place(h.getLevel(), h.getLevel().getChunkSource().getGenerator(),
                    RandomSource.create(42), h.absolutePos(new BlockPos(3, 2, 3)));
            h.assertFalse(placed, "piso seco: não coloca nada");
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 1, 6)))
                h.assertTrue(h.getBlockState(p).is(Blocks.GRAVEL), "nada mudou");
            h.succeed();
        });
        ModGameTests.test("pan_gravel_underwater", h -> {
            BlockPos pos = new BlockPos(3, 1, 3);
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            ItemStack sieve = new ItemStack(ModItems.SIEVE.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, sieve);
            RandomSource rng = RandomSource.create(42);
            int tourmaline = 0, flint = 0;
            for (int i = 0; i < 100; i++) {
                h.setBlock(pos, Blocks.GRAVEL);
                h.setBlock(pos.above(), Blocks.WATER);
                h.assertTrue(Panning.tryPan(p, sieve, h.absolutePos(pos), true, rng), "garimpo " + i + " deveria funcionar");
                h.assertTrue(h.getBlockState(pos).is(Blocks.WATER), "o cascalho vira água");
                for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(pos)).inflate(2))) {
                    if (e.getItem().is(ModItems.TOURMALINE.get())) tourmaline += e.getItem().getCount();
                    if (e.getItem().is(Items.FLINT)) flint += e.getItem().getCount();
                    e.discard();
                }
                p.setData(ModAttachments.PAN_READY_AT, 0L); // sem esperar a recarga entre as 100 rodadas
            }
            h.assertValueEqual(tourmaline + flint, 100, "um item por garimpo");
            h.assertTrue(tourmaline >= 1 && flint >= 1, "turmalina (" + tourmaline + ") e pederneira (" + flint + ")");
            h.assertValueEqual(sieve.getCount(), 1, "a Peneira não se gasta");
            h.succeed();
        });
        ModGameTests.test("pan_requires_conditions", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            ItemStack sieve = new ItemStack(ModItems.SIEVE.get());
            RandomSource rng = RandomSource.create(1);
            h.setBlock(new BlockPos(2, 1, 2), Blocks.GRAVEL); // sem água em cima
            h.assertFalse(Panning.tryPan(p, sieve, h.absolutePos(new BlockPos(2, 1, 2)), true, rng), "cascalho seco não garimpa");
            h.setBlock(new BlockPos(4, 1, 4), Blocks.GRAVEL);
            h.setBlock(new BlockPos(4, 2, 4), Blocks.WATER);
            h.assertFalse(Panning.tryPan(p, sieve, h.absolutePos(new BlockPos(4, 1, 4)), false, rng), "fora do rio não garimpa");
            h.setBlock(new BlockPos(6, 1, 6), Blocks.SAND);
            h.setBlock(new BlockPos(6, 2, 6), Blocks.WATER);
            h.assertFalse(Panning.tryPan(p, sieve, h.absolutePos(new BlockPos(6, 1, 6)), true, rng), "areia não garimpa");
            h.assertTrue(h.getBlockState(new BlockPos(2, 1, 2)).is(Blocks.GRAVEL) && h.getBlockState(new BlockPos(4, 1, 4)).is(Blocks.GRAVEL)
                    && h.getBlockState(new BlockPos(6, 1, 6)).is(Blocks.SAND), "nada mudou");
            h.succeed();
        });
        ModGameTests.test("pan_cooldown", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            ItemStack sieve = new ItemStack(ModItems.SIEVE.get());
            RandomSource rng = RandomSource.create(1);
            for (int x : new int[] {3, 5}) {
                h.setBlock(new BlockPos(x, 1, 3), Blocks.GRAVEL);
                h.setBlock(new BlockPos(x, 2, 3), Blocks.WATER);
            }
            h.assertTrue(Panning.tryPan(p, sieve, h.absolutePos(new BlockPos(3, 1, 3)), true, rng), "primeiro garimpo");
            h.assertFalse(Panning.tryPan(p, sieve, h.absolutePos(new BlockPos(5, 1, 3)), true, rng), "segundo no mesmo tick: recarga");
            h.succeed();
        });
        ModGameTests.test("sieve_still_throws", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SIEVE.get()));
            BlockPos stone = new BlockPos(3, 1, 3);
            h.setBlock(stone, Blocks.STONE);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(h.absolutePos(stone)), Direction.UP, h.absolutePos(stone), false);
            InteractionResult r = p.getMainHandItem().useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit));
            h.assertTrue(r == InteractionResult.PASS, "em bloco que não garimpa a Peneira deixa o arremesso acontecer, deu " + r);
            h.succeed();
        });
    }

    /** Piso 7x7 de cascalho em y=1, com 3 blocos de água em cima (ou seco). */
    private static void riverbed(GameTestHelper h, boolean water) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 1, 6))) {
            h.setBlock(p, Blocks.GRAVEL);
            if (water) for (int y = 2; y <= 4; y++) h.setBlock(p.atY(y), Blocks.WATER);
        }
    }

    static BlockState cluster() {
        return ModBlocks.TOURMALINE_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
    }

    private static ItemStack silk(GameTestHelper h, Item tool) {
        ItemStack stack = new ItemStack(tool);
        stack.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        return stack;
    }
}
