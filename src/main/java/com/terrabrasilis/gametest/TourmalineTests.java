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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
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
        ModGameTests.test("pan_requires_gravel_and_water", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
            ServerPlayer wet = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            ServerPlayer dry = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(5, 1, 5));
            wet.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get()));
            dry.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get()));
            h.assertFalse(Panning.canPan(wet), "sem cascalho na mão direita não garimpa");
            wet.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRAVEL, 4));
            dry.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRAVEL, 4));
            h.assertTrue(Panning.canPan(wet), "peneira na esquerda, cascalho na direita e pés na água: garimpa");
            h.assertFalse(Panning.canPan(dry), "fora d'água não garimpa");
            wet.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            h.assertFalse(Panning.canPan(wet), "sem a peneira na mão esquerda não garimpa");
            h.succeed();
        });
        ModGameTests.test("pan_roll_table", h -> {
            RandomSource rng = RandomSource.create(7);
            java.util.Map<Item, Integer> river = new java.util.HashMap<>();
            int nothing = 0, n = 20000;
            for (int i = 0; i < n; i++) {
                ItemStack s = Panning.roll(rng, true);
                if (s.isEmpty()) nothing++;
                else river.merge(s.getItem(), 1, Integer::sum);
            }
            h.assertTrue(Math.abs(nothing / (float) n - 0.35f) < 0.02f, "nada ~35%: " + nothing);
            h.assertTrue(Math.abs(river.getOrDefault(ModItems.TOURMALINE.get(), 0) / (float) n - 0.05f) < 0.01f,
                    "turmalina ~5% no rio: " + river.get(ModItems.TOURMALINE.get()));
            for (Item it : new Item[] {Items.FLINT, Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.SAND, Items.CLAY_BALL, ModItems.RAW_NIOBIUM.get()}) {
                h.assertTrue(river.getOrDefault(it, 0) > 0, "sai " + it);
            }
            int tourmalineOutside = 0;
            for (int i = 0; i < n; i++) if (Panning.roll(rng, false).is(ModItems.TOURMALINE.get())) tourmalineOutside++;
            h.assertValueEqual(tourmalineOutside, 0, "fora do rio não sai turmalina");
            h.succeed();
        });
        ModGameTests.test("pan_once_consumes_gravel", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRAVEL, 3));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get()));
            Panning.panOnce(p, true, RandomSource.create(1));
            h.assertValueEqual(p.getMainHandItem().getCount(), 2, "um cascalho a menos");
            h.succeed();
        });
        ModGameTests.test("sieve_use_starts_panning", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRAVEL, 2));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get()));
            ItemStack sieve = p.getOffhandItem();
            sieve.use(h.getLevel(), p, InteractionHand.OFF_HAND);
            h.assertTrue(p.isUsingItem(), "segura a peneira chacoalhando");
            h.assertValueEqual(sieve.getCount(), 1, "a peneira não foi arremessada");
            int duration = sieve.getUseDuration(p);
            for (int t = 1; t <= Panning.PAN_TICKS; t++) sieve.onUseTick(h.getLevel(), p, duration - t);
            h.assertValueEqual(p.getMainHandItem().getCount(), 1, "a cada 2 s um cascalho vira achado");
            h.succeed();
        });
        ModGameTests.test("sieve_offhand_never_throws", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get(), 2));
            var result = p.getOffhandItem().use(h.getLevel(), p, InteractionHand.OFF_HAND);
            h.assertFalse(result.consumesAction(), "na mão esquerda, sem garimpo, a peneira não faz nada: " + result);
            h.assertFalse(p.isUsingItem(), "sem cascalho não garimpa");
            h.assertValueEqual(p.getOffhandItem().getCount(), 2, "a peneira não foi arremessada");
            h.succeed();
        });
        ModGameTests.test("sieve_mainhand_throws", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SIEVE.get(), 2));
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            h.assertFalse(p.isUsingItem(), "na mão direita não garimpa");
            h.assertValueEqual(p.getMainHandItem().getCount(), 1, "a peneira foi arremessada (captura do Saci)");
            h.succeed();
        });
        ModGameTests.test("gravel_not_placed_with_sieve_offhand", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GRAVEL, 2));
            h.assertFalse(Panning.holdsPanningGear(p), "sem a peneira, o cascalho é colocado normalmente");
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.SIEVE.get()));
            h.assertTrue(Panning.holdsPanningGear(p), "com a peneira na esquerda o cascalho não vai pro chão");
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
