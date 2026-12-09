package com.terrabrasilis.gametest;

import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.curupira.CurupiraRootBlockEntity;
import com.terrabrasilis.curupira.CurupiraState;
import com.terrabrasilis.curupira.CurupiraWrath;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.phys.Vec3;
import com.terrabrasilis.curupira.HollowTreeFeature;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModEffects;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import com.terrabrasilis.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Curupira: blocos, oferenda, aparição, barra de ira e luta. */
final class CurupiraTests {
    private CurupiraTests() {}

    private static final int OFFERING_BASKET_NUTRITION = 12;

    static void register() {
        ModGameTests.test("offering_basket_recipe", h -> {
            // frutas em cima, pão no meio, tábuas (qualquer madeira) no fundo e nas laterais
            ItemStack out = RecipeTests.craft(h, 3, 3, Items.HONEY_BOTTLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES,
                    Items.OAK_PLANKS, Items.BREAD, Items.SPRUCE_PLANKS,
                    Items.JUNGLE_PLANKS, Items.BAMBOO_PLANKS, Items.CHERRY_PLANKS).orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.OFFERING_BASKET.get()), "frutas + pão + tábuas em forma de cesto → cesta, deu " + out);
            h.assertTrue(RecipeTests.craft(h, 3, 2, Items.HONEY_BOTTLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES,
                    Items.WHEAT_SEEDS, Items.BREAD, Items.AIR).isEmpty(), "receita antiga (com semente) não vale mais");
            h.assertValueEqual(new ItemStack(ModItems.OFFERING_BASKET.get()).getMaxStackSize(), 1, "não empilha");
            h.succeed();
        });
        ModGameTests.test("offering_basket_edible", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.getFoodData().setFoodLevel(4);
            ItemStack basket = new ItemStack(ModItems.OFFERING_BASKET.get());
            ItemStack left = basket.finishUsingItem(h.getLevel(), p);
            h.assertValueEqual(p.getFoodData().getFoodLevel(), 4 + OFFERING_BASKET_NUTRITION, "a cesta mata a fome");
            h.assertTrue(left.isEmpty(), "a cesta comida acaba");
            h.succeed();
        });
        ModGameTests.test("footprint_no_collision_no_drop", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_FOOTPRINT.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
            var state = h.getBlockState(pos);
            h.assertTrue(state.getCollisionShape(h.getLevel(), h.absolutePos(pos), CollisionContext.empty()).isEmpty(), "sem colisão");
            var player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 2));
            player.gameMode.destroyBlock(h.absolutePos(pos));
            h.assertValueEqual(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(pos)).inflate(2)).size(), 0, "não dropa");
            h.assertFalse(Blocks.STONE.defaultBlockState().canBeReplaced(), "sanidade");
            h.succeed();
        });
        ModGameTests.test("root_unbreakable_survival", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_ROOT.get());
            h.assertTrue(h.getBlockState(pos).getDestroySpeed(h.getLevel(), h.absolutePos(pos)) < 0, "inquebrável em sobrevivência");
            h.succeed();
        });
        ModGameTests.test("root_offering_day_saved", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            h.setBlock(pos, ModBlocks.CURUPIRA_ROOT.get());
            CurupiraRootBlockEntity root = (CurupiraRootBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(pos));
            h.assertValueEqual(root.getLastOfferingDay(), -1L, "começa sem oferenda");
            UUID id = UUID.randomUUID();
            root.setLastOfferingDay(5);
            root.setCurupira(id);
            var registries = h.getLevel().registryAccess();
            var tag = root.saveWithFullMetadata(registries);
            var copy = (CurupiraRootBlockEntity) BlockEntity.loadStatic(h.absolutePos(pos), h.getBlockState(pos), tag, registries);
            h.assertValueEqual(copy.getLastOfferingDay(), 5L, "dia salvo");
            h.assertValueEqual(copy.getCurupira(), id, "Curupira salvo");
            h.succeed();
        });
        ModGameTests.test("hollow_tree_has_root_inside", h -> {
            grass(h);
            boolean placed = HollowTreeFeature.placeTree(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 2)), RandomSource.create(3), false);
            h.assertTrue(placed, "árvore colocada na grama");
            h.assertBlockPresent(ModBlocks.CURUPIRA_ROOT.get(), new BlockPos(3, 0, 3));
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 1, 3));
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 3));
            h.assertBlockPresent(Blocks.DARK_OAK_LOG, new BlockPos(2, 1, 2));
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 1, 2)); // abertura (lado norte), 1 de largura
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 2)); // e 2 de altura
            boolean leaves = false;
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 6, 0), new BlockPos(7, 16, 7))) {
                if (h.getBlockState(p).is(BlockTags.LEAVES)) leaves = true;
            }
            h.assertTrue(leaves, "tem copa");
            h.succeed();
        });
        ModGameTests.test("hollow_tree_needs_soil", h -> {
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
            h.assertFalse(HollowTreeFeature.placeTree(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 2)), RandomSource.create(3), false),
                    "sobre pedra não nasce");
            h.succeed();
        });
        ModGameTests.test("hollow_tree_jungle_logs", h -> {
            grass(h);
            HollowTreeFeature.placeTree(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 2)), RandomSource.create(3), true);
            h.assertBlockPresent(Blocks.JUNGLE_LOG, new BlockPos(2, 1, 2));
            h.succeed();
        });
        ModGameTests.test("curupira_appears_near_root", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            h.assertTrue(c != null, "jogador a menos de 12 blocos: o Curupira aparece");
            h.assertValueEqual(c.getState(), CurupiraState.WARY, "aparece desconfiado");
            h.assertValueEqual(c.getRoot(), root.getBlockPos(), "ligado à raiz");
            h.assertValueEqual(root.getCurupira(), c.getUUID(), "a raiz guarda o Curupira");
            h.assertTrue(c.position().distanceTo(Vec3.atBottomCenterOf(root.getBlockPos().above())) < 1.5, "no oco");
            h.succeed();
        });
        ModGameTests.test("curupira_not_in_peaceful", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            h.assertTrue(root.tickAppear(h.getLevel(), List.of(p), Difficulty.PEACEFUL) == null, "no Pacífico não aparece");
            ServerPlayer creative = TestUtil.connectedPlayer(h, GameType.CREATIVE, new BlockPos(5, 1, 5));
            h.assertTrue(root.tickAppear(h.getLevel(), List.of(creative), Difficulty.NORMAL) == null, "para criativo não aparece");
            h.succeed();
        });
        ModGameTests.test("curupira_far_player_no_appear", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            p.teleportTo(p.getX() + 20, p.getY(), p.getZ());
            h.assertTrue(root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL) == null, "a mais de 12 blocos não aparece");
            h.succeed();
        });
        ModGameTests.test("curupira_one_per_root", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            h.assertTrue(root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL) == null, "já tem um: não cria outro");
            h.assertValueEqual(curupiras(h).size(), 1, "um Curupira por raiz");
            h.succeed();
        });
        ModGameTests.test("curupira_rest_day_after_defeat", h -> {
            CurupiraRootBlockEntity root = root(h);
            root.setLastDefeatDay(CurupiraRootBlockEntity.today(h.getLevel()));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            h.assertTrue(root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL) == null, "derrotado hoje: só volta amanhã");
            h.succeed();
        });
        ModGameTests.test("curupira_vanishes_when_alone", 700, h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            p.discard();
            h.succeedWhen(() -> h.assertTrue(c.isRemoved(), "sem ninguém a 32 blocos por 30 s, some"));
        });
        ModGameTests.test("offering_gives_seed", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = withBasket(h, new BlockPos(5, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            h.assertTrue(c.acceptOffering(p), "aceita a cesta");
            h.assertTrue(p.getMainHandItem().isEmpty(), "a cesta foi entregue");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.CURUPIRA_SEED.get()), 1, "dá uma semente");
            h.assertValueEqual(c.getState(), CurupiraState.LEAVING, "vai embora contente");
            h.assertValueEqual(root.getLastOfferingDay(), CurupiraRootBlockEntity.today(h.getLevel()), "a raiz guarda o dia");
            h.succeed();
        });
        ModGameTests.test("offering_once_per_day", h -> {
            CurupiraRootBlockEntity root = root(h);
            root.setLastOfferingDay(CurupiraRootBlockEntity.today(h.getLevel()));
            ServerPlayer p = withBasket(h, new BlockPos(5, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            h.assertFalse(c.acceptOffering(p), "no mesmo dia só agradece");
            h.assertTrue(p.getMainHandItem().is(ModItems.OFFERING_BASKET.get()), "a cesta não é gasta");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.CURUPIRA_SEED.get()), 0, "sem semente");
            root.setLastOfferingDay(CurupiraRootBlockEntity.today(h.getLevel()) - 1);
            h.assertTrue(c.acceptOffering(p), "no dia seguinte aceita");
            h.succeed();
        });
        ModGameTests.test("offering_too_far", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = withBasket(h, new BlockPos(5, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            p.teleportTo(c.getX() + 6, c.getY(), c.getZ());
            h.assertFalse(c.acceptOffering(p), "a 6 blocos não alcança");
            h.succeed();
        });
        ModGameTests.test("wrath_fills_in_10s", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            for (int i = 0; i < CurupiraWrath.FILL_TICKS - 1; i++) CurupiraWrath.tick(c, List.of(p));
            h.assertTrue(CurupiraWrath.get(p) < 1f && c.getState() == CurupiraState.WARY, "antes de 10 s ainda não luta: " + CurupiraWrath.get(p));
            CurupiraWrath.tick(c, List.of(p));
            h.assertValueEqual(c.getState(), CurupiraState.FIGHTING, "10 s de mãos vazias: luta");
            h.assertTrue(c.getTarget() == p, "mira em quem encheu a barra");
            h.assertValueEqual(CurupiraWrath.get(p), 0f, "a barra zera quando a luta começa");
            h.succeed();
        });
        ModGameTests.test("wrath_not_with_basket", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = withBasket(h, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            for (int i = 0; i < 300; i++) CurupiraWrath.tick(c, List.of(p));
            h.assertValueEqual(CurupiraWrath.get(p), 0f, "com a cesta na mão a barra não enche");
            h.succeed();
        });
        ModGameTests.test("wrath_half_speed_with_mata_set", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = MataPowerTests.dressedPlayer(h, 6, 4);
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            for (int i = 0; i < CurupiraWrath.FILL_TICKS; i++) CurupiraWrath.tick(c, List.of(p));
            h.assertTrue(Math.abs(CurupiraWrath.get(p) - 0.5f) < 0.02f, "set da mata: metade da velocidade, está " + CurupiraWrath.get(p));
            h.succeed();
        });
        ModGameTests.test("wrath_drains_when_far", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            CurupiraWrath.set(p, 0.5f);
            p.teleportTo(c.getX() + 20, c.getY(), c.getZ());
            for (int i = 0; i < CurupiraWrath.FILL_TICKS / 2; i++) CurupiraWrath.tick(c, List.of(p));
            h.assertValueEqual(CurupiraWrath.get(p), 0f, "longe, a barra esvazia");
            h.assertValueEqual(c.getState(), CurupiraState.WARY, "sem luta");
            h.succeed();
        });
        ModGameTests.test("wrath_instant_on_attack", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(5, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1f);
            h.assertValueEqual(c.getState(), CurupiraState.FIGHTING, "bateu nele: luta na hora");
            h.assertTrue(c.getTarget() == p, "mira em quem bateu");
            h.succeed();
        });
        ModGameTests.test("wrath_instant_on_log_break", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            h.setBlock(new BlockPos(6, 1, 1), Blocks.OAK_LOG);
            p.gameMode.destroyBlock(h.absolutePos(new BlockPos(6, 1, 1)));
            h.assertValueEqual(c.getState(), CurupiraState.FIGHTING, "cortou árvore perto dele: luta na hora");
            h.succeed();
        });
        ModGameTests.test("wrath_per_player_offering_calms_all", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer a = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            ServerPlayer b = withBasket(h, new BlockPos(5, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(a, b), Difficulty.NORMAL);
            CurupiraWrath.set(a, 0.6f);
            CurupiraEntity.registerExtraPlayer(a); // jogador falso não está na lista do servidor
            h.assertTrue(c.acceptOffering(b), "B entrega a cesta");
            h.assertValueEqual(CurupiraWrath.get(a), 0f, "a oferenda acalma também a barra de A");
            h.assertTrue(c.getState() != CurupiraState.FIGHTING, "sem luta");
            a.discard(); // não deixa o jogador registrado mantendo vivo o Curupira das arenas vizinhas
            h.succeed();
        });
        ModGameTests.test("curupira_fights_and_hits", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 3));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.startFight(p, List.of(p));
            float start = p.getHealth();
            h.succeedWhen(() -> h.assertTrue(p.getHealth() < start, "lutando, ele bate no jogador"));
        });
        ModGameTests.test("curupira_camouflage_near_leaves", h -> {
            CurupiraRootBlockEntity root = root(h);
            for (BlockPos l : BlockPos.betweenClosed(new BlockPos(1, 3, 1), new BlockPos(5, 3, 5))) h.setBlock(l, Blocks.OAK_LEAVES);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.setNoAi(true);
            h.assertFalse(c.isCamouflaged(), "desconfiado não se camufla");
            c.startFight(p, List.of(p));
            h.succeedWhen(() -> h.assertTrue(c.isCamouflaged(), "lutando perto de folhas: camuflado"));
        });
        ModGameTests.test("curupira_no_camouflage_in_open", 40, h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.setNoAi(true);
            c.startFight(p, List.of(p));
            h.runAfterDelay(20, () -> {
                h.assertFalse(c.isCamouflaged(), "no aberto não se camufla");
                h.succeed();
            });
        });
        ModGameTests.test("curupira_roots_target", 220, h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.startFight(p, List.of(p));
            h.succeedWhen(() -> h.assertTrue(p.hasEffect(ModEffects.ROOTED), "as raízes prendem o alvo"));
        });
        ModGameTests.test("curupira_calls_allies_at_half", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.startFight(p, List.of(p));
            c.setHealth(CurupiraEntity.MAX_HEALTH / 2);
            h.runAfterDelay(2, () -> {
                h.assertValueEqual(allies(h, c, Ocelot.class), 2, "duas jaguatiricas");
                h.assertValueEqual(allies(h, c, Wolf.class), 1, "um lobo");
                c.setHealth(CurupiraEntity.MAX_HEALTH / 2 - 5);
                h.runAfterDelay(2, () -> {
                    h.assertValueEqual(allies(h, c, Ocelot.class) + allies(h, c, Wolf.class), 3, "chama só uma vez");
                    h.succeed();
                });
            });
        });
        ModGameTests.test("curupira_allies_vanish", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.startFight(p, List.of(p));
            c.setHealth(CurupiraEntity.MAX_HEALTH / 2);
            h.runAfterDelay(2, () -> {
                c.kill(h.getLevel());
                h.runAfterDelay(2, () -> {
                    h.assertValueEqual(allies(h, c, Ocelot.class) + allies(h, c, Wolf.class), 0, "derrotado: os bichos somem");
                    h.succeed();
                });
            });
        });
        ModGameTests.test("curupira_drops_and_rest_day", h -> {
            CurupiraRootBlockEntity root = root(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            CurupiraEntity c = root.tickAppear(h.getLevel(), List.of(p), Difficulty.NORMAL);
            c.startFight(p, List.of(p));
            c.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1000f);
            h.runAfterDelay(2, () -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.CURUPIRA_SEED.get()), 1, "uma semente");
                int alex = SaciBehaviorTests.itemEntities(h, ModItems.ALEXANDRITE.get());
                h.assertTrue(alex >= 1 && alex <= 2, "1–2 alexandritas, deu " + alex);
                h.assertValueEqual(root.getLastDefeatDay(), CurupiraRootBlockEntity.today(h.getLevel()), "folga até amanhã");
                h.succeed();
            });
        });
        ModGameTests.test("footprints_point_away", h -> {
            BlockPos root = new BlockPos(100, 64, -50);
            for (long seed = 0; seed < 20; seed++) {
                var trails = HollowTreeFeature.planTrails(root, RandomSource.create(seed));
                for (var trail : trails) {
                    for (HollowTreeFeature.Footprint f : trail) {
                        int dx = f.pos().getX() - root.getX(), dz = f.pos().getZ() - root.getZ();
                        h.assertTrue(f.facing().getStepX() * dx + f.facing().getStepZ() * dz > 0,
                                "pegada em " + f.pos() + " aponta " + f.facing() + " (deveria apontar para longe da árvore)");
                    }
                }
            }
            h.succeed();
        });
        ModGameTests.test("trail_count_and_length", h -> {
            BlockPos root = new BlockPos(0, 64, 0);
            for (long seed = 0; seed < 20; seed++) {
                var trails = HollowTreeFeature.planTrails(root, RandomSource.create(seed));
                h.assertTrue(trails.size() >= 3 && trails.size() <= 5, "3 a 5 trilhas, deu " + trails.size());
                for (var trail : trails) {
                    var last = trail.get(trail.size() - 1).pos();
                    double far = Math.sqrt(last.distSqr(new BlockPos(0, last.getY(), 0)));
                    h.assertTrue(far >= 20 && far <= 40, "a trilha vai até 20–40 blocos, foi " + far);
                    for (int i = 1; i < trail.size(); i++) {
                        double step = Math.sqrt(trail.get(i).pos().distSqr(trail.get(i - 1).pos()));
                        // passo sorteado de 2–3 blocos, arredondado para o bloco: até ~1,4 a mais ou a menos
                        h.assertTrue(step >= 1.0 && step <= 4.5, "pegada a cada 2–3 blocos, deu " + step);
                    }
                }
            }
            h.succeed();
        });
    }

    /** Raiz em (3,0,3) com ar em cima; devolve a block entity. */
    static CurupiraRootBlockEntity root(net.minecraft.gametest.framework.GameTestHelper h) {
        h.setBlock(new BlockPos(3, 0, 3), ModBlocks.CURUPIRA_ROOT.get());
        return (CurupiraRootBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(3, 0, 3)));
    }

    static ServerPlayer withBasket(net.minecraft.gametest.framework.GameTestHelper h, BlockPos at) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, at);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.OFFERING_BASKET.get()));
        return p;
    }

    static int allies(net.minecraft.gametest.framework.GameTestHelper h, CurupiraEntity c, Class<? extends net.minecraft.world.entity.Mob> type) {
        return h.getLevel().getEntitiesOfClass(type, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(48),
                e -> e.entityTags().contains(c.allyTag())).size();
    }

    static java.util.List<CurupiraEntity> curupiras(net.minecraft.gametest.framework.GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(CurupiraEntity.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(12));
    }

    /** Chão de grama 8×8 em y=0. */
    private static void grass(net.minecraft.gametest.framework.GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.GRASS_BLOCK);
    }
}
