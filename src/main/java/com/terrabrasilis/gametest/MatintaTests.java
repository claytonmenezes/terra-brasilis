package com.terrabrasilis.gametest;

import com.terrabrasilis.matinta.MatintaEntity;
import com.terrabrasilis.matinta.MatintaState;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import com.terrabrasilis.matinta.MatintaVisits;
import com.terrabrasilis.registry.ModAttachments;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Matinta Pereira: entidade base, formas de pássaro e de velha. */
final class MatintaTests {
    private MatintaTests() {}

    static void register() {
        // as visitas primeiro: são síncronas e precisam de nenhuma outra Matinta por perto (as dos testes de baixo ficam)
        registerVisits();
        registerPromise();
        ModGameTests.test("matinta_egg_spawns_collecting", h -> {
            BlockPos ground = new BlockPos(3, 0, 3);
            h.setBlock(ground, Blocks.STONE);
            ServerPlayer p = TestUtil.player(h, GameType.CREATIVE, new BlockPos(1, 1, 1));
            ItemStack egg = new ItemStack(ModItems.MATINTA_SPAWN_EGG.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, egg);
            BlockPos click = h.absolutePos(ground);
            var hit = new BlockHitResult(Vec3.atCenterOf(click), Direction.UP, click, false);
            h.assertTrue(egg.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit)).consumesAction(), "o ovo foi usado");
            List<MatintaEntity> found = h.getLevel().getEntitiesOfClass(MatintaEntity.class, new AABB(click).inflate(3));
            h.assertValueEqual(found.size(), 1, "uma Matinta saiu do ovo");
            MatintaEntity m = found.getFirst();
            h.assertValueEqual(m.getState(), MatintaState.COLLECTING, "sai do ovo como a velha");
            h.assertValueEqual(m.getHealth(), MatintaEntity.MAX_HEALTH, "vida cheia");
            h.assertValueEqual(m.getMaxHealth(), 120f, "vida máxima 120");
            h.assertTrue(m.getDebtor().isEmpty(), "sem devedor");
            h.succeed();
        });
        ModGameTests.test("matinta_dimensions_follow_form", h -> {
            MatintaEntity m = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            m.setState(MatintaState.PERCHED);
            h.assertTrue(MatintaState.PERCHED.isBird() && MatintaState.LEAVING.isBird(), "pousada e indo embora: pássaro");
            h.assertFalse(MatintaState.COLLECTING.isBird() || MatintaState.FIGHTING.isBird(), "cobrando e lutando: velha");
            h.assertTrue(m.getBbHeight() < 0.6f, "pássaro baixinho: " + m.getBbHeight());
            m.setState(MatintaState.FIGHTING);
            h.assertTrue(m.getBbHeight() > 1.5f, "velha alta: " + m.getBbHeight());
            m.setState(MatintaState.LEAVING);
            h.assertTrue(m.getBbHeight() < 0.6f, "voltou a ser pássaro: " + m.getBbHeight());
            h.succeed();
        });
        ModGameTests.test("matinta_leave_removes", h -> {
            MatintaEntity m = h.spawn(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            double startY = m.getY();
            m.leave();
            h.assertValueEqual(m.getState(), MatintaState.LEAVING, "estado LEAVING");
            h.runAfterDelay(20, () -> h.assertTrue(m.isRemoved() || m.getY() > startY + 1, "sobe voando: " + (m.getY() - startY)));
            h.runAfterDelay(80, () -> {
                h.assertTrue(m.isRemoved(), "removida em até 80 ticks");
                AABB area = new AABB(h.absolutePos(BlockPos.ZERO)).inflate(16);
                h.assertValueEqual(h.getLevel().getEntitiesOfClass(ItemEntity.class, area).size(), 0, "nenhum item no chão");
                h.assertValueEqual(h.getLevel().getEntitiesOfClass(ExperienceOrb.class, area).size(), 0, "nenhuma experiência");
                h.succeed();
            });
        });
        ModGameTests.test("matinta_state_saved", h -> {
            MatintaEntity m = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            UUID debtor = UUID.randomUUID();
            m.setState(MatintaState.FIGHTING);
            m.setDebtor(debtor);
            MatintaEntity copy = reload(h, m);
            h.assertValueEqual(copy.getState(), MatintaState.FIGHTING, "estado salvo");
            h.assertValueEqual(copy.getDebtor().orElse(null), debtor, "devedor salvo");
            h.assertTrue(copy.getBbHeight() > 1.5f, "recarregada lutando, tamanho de velha: " + copy.getBbHeight());
            m.setState(MatintaState.PERCHED);
            MatintaEntity bird = reload(h, m);
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "pássaro salvo");
            h.assertTrue(bird.getBbHeight() < 0.6f, "recarregada pássaro, tamanho de pássaro: " + bird.getBbHeight());
            h.succeed();
        });
        ModGameTests.test("matinta_in_tags", h -> {
            var holder = ModEntities.MATINTA.get().builtInRegistryHolder();
            h.assertTrue(holder.is(ModTags.Entities.AIR_CREATURES), "criatura do ar");
            h.assertTrue(holder.is(ModTags.Entities.BOSSES), "chefe");
            h.succeed();
        });
    }

    /** Hora (relógio do Mundo Superior) de meia-noite e de manhã, para os fatos passados ao pássaro. */
    static final long MIDNIGHT = 18000, MORNING = 24000 + 1000;


    static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> ROPE_TOBACCO_RECIPE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("terrabrasilis", "rope_tobacco"));

    static void registerPromise() {
        ModGameTests.test("promise_with_empty_hand", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, true);
            h.assertTrue(MatintaVisits.rollNight(p, always()), "o pássaro veio");
            MatintaEntity bird = birds(h, s).getFirst();
            h.assertFalse(MatintaVisits.hasDebt(p), "sem dívida antes");
            h.assertFalse(p.getRecipeBook().contains(ROPE_TOBACCO_RECIPE), "receita ainda desconhecida");
            h.assertTrue(p.getMainHandItem().isEmpty(), "mão vazia");
            h.assertTrue(bird.interact(p, InteractionHand.MAIN_HAND, bird.position()).consumesAction(), "o clique valeu");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_DEBT_DAY), MatintaVisits.today(h.getLevel()), "dívida do dia");
            h.assertTrue(MatintaVisits.hasDebt(p), "tem dívida");
            h.assertTrue(p.getRecipeBook().contains(ROPE_TOBACCO_RECIPE), "aprendeu o Fumo de Corda");
            h.assertValueEqual(bird.getState(), MatintaState.LEAVING, "o pássaro vai embora");
            h.assertTrue(MatintaVisits.sleepBlocker(h.getLevel(), s.bed).isEmpty(), "a cama está livre");
            h.assertTrue(trySleep(p, s.bed) == null, "pode dormir");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("promise_needs_empty_hand", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, true);
            h.assertTrue(MatintaVisits.rollNight(p, always()), "o pássaro veio");
            MatintaEntity bird = birds(h, s).getFirst();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.STICK));
            h.assertFalse(bird.interact(p, InteractionHand.MAIN_HAND, bird.position()).consumesAction(), "com item na mão passa direto");
            h.assertFalse(MatintaVisits.hasDebt(p), "sem dívida");
            h.assertFalse(p.getRecipeBook().contains(ROPE_TOBACCO_RECIPE), "sem receita");
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "continua pousado");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("promise_debt_only_clicker", h -> {
            Scene s = scene(h);
            ServerPlayer a = visitor(h, s, true);
            ServerPlayer b = visitor(h, s, true);
            h.assertTrue(MatintaVisits.rollNight(a, always()), "o pássaro veio");
            MatintaEntity bird = birds(h, s).getFirst();
            h.assertTrue(bird.interact(a, InteractionHand.MAIN_HAND, bird.position()).consumesAction(), "a prometeu");
            h.assertTrue(MatintaVisits.hasDebt(a), "a deve");
            h.assertFalse(MatintaVisits.hasDebt(b), "b não deve");
            h.assertFalse(b.getRecipeBook().contains(ROPE_TOBACCO_RECIPE), "b não aprendeu a receita");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("attacking_bird_starts_fight", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, true);
            h.assertTrue(MatintaVisits.rollNight(p, always()), "o pássaro veio");
            MatintaEntity bird = birds(h, s).getFirst();
            bird.hurtServer(h.getLevel(), h.getLevel().damageSources().magic(), 1f);
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "dano que não é de jogador não luta");
            bird.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1f);
            h.assertValueEqual(bird.getState(), MatintaState.FIGHTING, "luta");
            h.assertTrue(bird.getTarget() == p, "alvo = o agressor");
            h.assertFalse(MatintaVisits.hasDebt(p), "sem dívida");
            s.clear(h);
            h.succeed();
        });
    }

    static void registerVisits() {
        ModGameTests.test("visit_chance_grows", h -> {
            h.assertTrue(Math.abs(MatintaVisits.chance(0) - 0.2f) < 1e-5f, "primeira noite: 20%");
            h.assertTrue(Math.abs(MatintaVisits.chance(3) - 0.5f) < 1e-5f, "três noites sem visita: 50%");
            h.assertValueEqual(MatintaVisits.chance(8), 1f, "nona noite: garantida");
            h.assertValueEqual(MatintaVisits.chance(20), 1f, "não passa de 100%");
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, false);
            long today = MatintaVisits.today(h.getLevel());
            for (int night = 1; night <= 8; night++) {
                p.setData(ModAttachments.MATINTA_LAST_ROLL_DAY, today - 1); // noite nova
                h.assertFalse(MatintaVisits.rollNight(p, never()), "noite " + night + " sem visita");
                h.assertValueEqual(p.getData(ModAttachments.MATINTA_MISSED_NIGHTS), night, "noites sem visita contadas");
            }
            p.setData(ModAttachments.MATINTA_LAST_ROLL_DAY, today - 1);
            h.assertTrue(MatintaVisits.rollNight(p, never()), "a nona noite sempre visita");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_MISSED_NIGHTS), 0, "depois da visita volta a zero");
            h.assertValueEqual(birds(h, s).size(), 1, "um pássaro veio");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("visit_rolls_once_per_night", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, false);
            long today = MatintaVisits.today(h.getLevel());
            h.assertFalse(MatintaVisits.rollNight(p, never()), "primeira rolagem falha");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_MISSED_NIGHTS), 1, "rolou uma vez");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today, "a noite ficou marcada");
            h.assertFalse(MatintaVisits.rollNight(p, always()), "na mesma noite não rola de novo");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_MISSED_NIGHTS), 1, "não rolou de novo");
            h.assertValueEqual(birds(h, s).size(), 0, "nenhum pássaro");
            // noite seguinte, longe de casa: não rola e a noite não é gasta; chegou em casa à meia-noite: rola
            p.setData(ModAttachments.MATINTA_LAST_ROLL_DAY, today - 1);
            setBed(p, s.bed.offset(200, 0, 0));
            h.assertFalse(MatintaVisits.rollNight(p, always()), "longe da cama não rola");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today - 1, "a noite não foi gasta");
            setBed(p, s.bed);
            h.assertFalse(MatintaVisits.rollNight(p, never()), "em casa: rolou (e falhou)");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_MISSED_NIGHTS), 2, "rolou ao chegar em casa");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today, "noite marcada ao chegar");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("visit_group_roll_spares_ineligible", h -> {
            Scene s = scene(h);
            ServerPlayer a = visitor(h, s, false);
            ServerPlayer b = visitor(h, s, false);
            b.setPos(a.getX() - 100, a.getY(), a.getZ()); // b longe quando a rola ao anoitecer
            setBed(b, s.bed.offset(200, 0, 0)); // b está explorando, longe da própria cama
            MatintaVisits.registerExtraPlayer(a);
            MatintaVisits.registerExtraPlayer(b);
            try {
                long today = MatintaVisits.today(h.getLevel());
                h.assertFalse(MatintaVisits.rollNight(a, never()), "a rolou (e falhou)");
                h.assertValueEqual(a.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today, "a noite de a foi sorteada");
                b.setPos(a.getX() - 10, a.getY(), a.getZ()); // mais tarde b passa perto de a
                h.assertFalse(MatintaVisits.rollNight(b, never()), "b passa perto do grupo já sorteado");
                h.assertFalse(b.getData(ModAttachments.MATINTA_LAST_ROLL_DAY) == today, "b não podia ser visitado: a noite dele não foi gasta");
                // b se afasta de a e chega na própria cama à meia-noite: é sorteado
                a.setPos(a.getX() + 100, a.getY(), a.getZ());
                setBed(b, s.bed);
                int before = b.getData(ModAttachments.MATINTA_MISSED_NIGHTS);
                h.assertFalse(MatintaVisits.rollNight(b, never()), "b rolou (e falhou)");
                h.assertValueEqual(b.getData(ModAttachments.MATINTA_MISSED_NIGHTS), before + 1, "b foi sorteado nesta noite");
                h.assertValueEqual(b.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today, "noite de b marcada");
            } finally {
                MatintaVisits.unregisterExtraPlayer(a);
                MatintaVisits.unregisterExtraPlayer(b);
                s.clear(h);
            }
            h.succeed();
        });
        ModGameTests.test("visit_rest_survives_vanished_bird", h -> {
            Scene s = scene(h);
            ServerPlayer a = visitor(h, s, false);
            ServerPlayer b = visitor(h, s, false);
            b.setPos(a.getX() - 10, a.getY(), a.getZ());
            MatintaVisits.registerExtraPlayer(a);
            MatintaVisits.registerExtraPlayer(b);
            try {
                long today = MatintaVisits.today(h.getLevel());
                MatintaEntity bird = MatintaVisits.startVisit(a).orElseThrow();
                bird.discard(); // sumiu sem ir embora (saiu do jogo, chunk descarregado, Pacífico)
                for (ServerPlayer p : List.of(a, b)) {
                    long last = p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY);
                    h.assertValueEqual(last, today, "o encontro já conta desde a chegada");
                    long first = p.getData(ModAttachments.MATINTA_FIRST_DAY);
                    for (int d = 1; d <= 4; d++) {
                        h.assertFalse(MatintaVisits.canVisit(today + d, first, last, true, true, false, 0, false), "folga: dia +" + d);
                    }
                }
            } finally {
                MatintaVisits.unregisterExtraPlayer(a);
                MatintaVisits.unregisterExtraPlayer(b);
                s.clear(h);
            }
            h.succeed();
        });
        ModGameTests.test("visit_rules", h -> {
            long day = 100, first = 90, never = Long.MIN_VALUE;
            double near = 10 * 10, edge = 48 * 48;
            h.assertTrue(MatintaVisits.canVisit(day, first, never, true, true, false, near, false), "caso base");
            for (long f : new long[] {100, 99, 98}) {
                h.assertFalse(MatintaVisits.canVisit(day, f, never, true, true, false, near, false), "noite " + (day - f) + " do jogador");
            }
            h.assertTrue(MatintaVisits.canVisit(day, 97, never, true, true, false, near, false), "quarta noite do jogador");
            h.assertFalse(MatintaVisits.canVisit(day, first, day - 4, true, true, false, near, false), "encontro há 4 dias");
            h.assertTrue(MatintaVisits.canVisit(day, first, day - 5, true, true, false, near, false), "encontro há 5 dias");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, false, true, false, near, false), "fora do Mundo Superior");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, true, false, false, near, false), "criativo/espectador");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, true, true, true, near, false), "Pacífico");
            h.assertTrue(MatintaVisits.canVisit(day, first, never, true, true, false, edge, false), "cama a 48 blocos");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, true, true, false, 49 * 49, false), "cama a 49 blocos");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, true, true, false, Double.MAX_VALUE, false), "sem cama");
            h.assertFalse(MatintaVisits.canVisit(day, first, never, true, true, false, near, true), "Matinta já por perto");
            h.succeed();
        });
        ModGameTests.test("visit_spawns_bird_in_range", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, false);
            Optional<MatintaEntity> found = MatintaVisits.startVisit(p);
            h.assertTrue(found.isPresent(), "o pássaro veio");
            MatintaEntity bird = found.get();
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "pousado");
            double d = bird.position().distanceTo(p.position());
            h.assertTrue(d >= MatintaVisits.PERCH_MIN && d <= MatintaVisits.PERCH_MAX, "a 8–16 blocos: " + d);
            BlockPos at = BlockPos.containing(bird.position());
            h.assertTrue(h.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()) <= at.getY(), "céu aberto acima");
            h.assertTrue(h.getLevel().getBlockState(at.below()).is(BlockTags.FENCES), "pousou na cerca, não na torre: " + at);
            h.assertTrue(bird.getVisitors().contains(p), "lembra quem visitou");
            s.clear(h);
            h.succeed();
        });
        ModGameTests.test("sleep_blocked_while_whistling", h -> {
            BlockPos bed = h.absolutePos(new BlockPos(1, 1, 1));
            h.setBlock(new BlockPos(1, 1, 1), Blocks.BED.red());
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            EmbeddedChannel channel = (EmbeddedChannel) p.connection.getConnection().channel();
            MatintaEntity bird = perched(h, bed.offset(20, 0, 0));
            Player.BedSleepingProblem first = trySleep(p, bed);
            h.assertTrue(first != null && isKey(first.message(), MatintaVisits.MSG_CANNOT_SLEEP), "a cama recusa com a mensagem");
            h.assertValueEqual(hints(channel), 1, "a dica aparece na primeira recusa");
            h.assertTrue(trySleep(p, bed) != null, "recusa de novo");
            h.assertValueEqual(hints(channel), 0, "a dica não se repete na visita");
            h.assertTrue(trySleep(p, bed.offset(-20, 0, 0)) == null, "a 40 blocos dorme");
            p.startSleeping(bed);
            h.assertTrue(p.isSleeping(), "deitado");
            h.assertFalse(EventHooks.canEntityContinueSleeping(p, null), "quem está deitado é acordado");
            bird.leave();
            h.assertTrue(EventHooks.canEntityContinueSleeping(p, null), "foi embora: dorme");
            p.stopSleeping();
            bird.discard();
            h.succeed();
        });
        ModGameTests.test("visit_shared_by_nearby_players", h -> {
            Scene s = scene(h);
            ServerPlayer p1 = visitor(h, s, true);
            ServerPlayer p2 = visitor(h, s, true);
            p2.setPos(p1.getX() - 10, p1.getY(), p1.getZ());
            MatintaVisits.registerExtraPlayer(p1);
            MatintaVisits.registerExtraPlayer(p2);
            try {
                long today = MatintaVisits.today(h.getLevel());
                h.assertTrue(MatintaVisits.group(p1).contains(p2), "os dois são um grupo");
                h.assertTrue(MatintaVisits.rollNight(p1, always()), "visita");
                h.assertFalse(MatintaVisits.rollNight(p2, always()), "o outro não rola de novo");
                h.assertValueEqual(birds(h, s).size(), 1, "um pássaro só");
                h.assertValueEqual(p2.getData(ModAttachments.MATINTA_LAST_ROLL_DAY), today, "a noite contou para os dois");
                h.assertTrue(trySleep(p1, s.bed) != null, "o primeiro não dorme");
                h.assertTrue(trySleep(p2, BlockPos.containing(p2.position())) != null, "o segundo não dorme");
                MatintaEntity bird = birds(h, s).getFirst();
                for (ServerPlayer p : List.of(p1, p2)) p.setData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY, Long.MIN_VALUE);
                bird.perchedTick(MORNING, true);
                h.assertValueEqual(bird.getState(), MatintaState.LEAVING, "amanheceu: foi embora");
                for (ServerPlayer p : List.of(p1, p2)) {
                    long last = p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY);
                    h.assertValueEqual(last, today, "encontro gravado para os dois");
                    long first = p.getData(ModAttachments.MATINTA_FIRST_DAY);
                    h.assertFalse(MatintaVisits.canVisit(today + 4, first, last, true, true, false, 0, false), "folga de 5 noites");
                    h.assertTrue(MatintaVisits.canVisit(today + 5, first, last, true, true, false, 0, false), "depois da folga");
                }
            } finally {
                MatintaVisits.unregisterExtraPlayer(p1);
                MatintaVisits.unregisterExtraPlayer(p2);
                s.clear(h);
            }
            h.succeed();
        });
        ModGameTests.test("bird_leaves_at_dawn_or_alone", h -> {
            Scene s = scene(h);
            ServerPlayer p = visitor(h, s, false);
            long today = MatintaVisits.today(h.getLevel());
            // de manhã
            MatintaEntity bird = MatintaVisits.startVisit(p).orElseThrow();
            p.setData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY, Long.MIN_VALUE); // a saída também grava
            bird.perchedTick(MIDNIGHT, true);
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "de noite fica");
            h.assertTrue(MatintaVisits.sleepBlocker(h.getLevel(), s.bed).isPresent(), "não deixa dormir");
            bird.perchedTick(MORNING, true);
            h.assertValueEqual(bird.getState(), MatintaState.LEAVING, "de manhã vai embora");
            h.assertTrue(MatintaVisits.sleepBlocker(h.getLevel(), s.bed).isEmpty(), "o sono foi liberado");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), today, "encontro gravado");
            bird.discard();
            // sozinho
            MatintaEntity alone = MatintaVisits.startVisit(p).orElseThrow();
            p.setData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY, Long.MIN_VALUE);
            for (int i = 0; i < MatintaEntity.ALONE_TICKS - 1; i++) alone.perchedTick(MIDNIGHT, false);
            alone.perchedTick(MIDNIGHT, true);
            for (int i = 0; i < MatintaEntity.ALONE_TICKS - 1; i++) alone.perchedTick(MIDNIGHT, false);
            h.assertValueEqual(alone.getState(), MatintaState.PERCHED, "alguém passou por perto: a conta recomeça");
            alone.perchedTick(MIDNIGHT, false);
            h.assertValueEqual(alone.getState(), MatintaState.LEAVING, "200 ticks sem ninguém: foi embora");
            h.assertTrue(MatintaVisits.sleepBlocker(h.getLevel(), s.bed).isEmpty(), "o sono foi liberado");
            h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), today, "encontro gravado");
            alone.discard();
            s.clear(h);
            h.succeed();
        });
    }

    /**
     * Cena no alto (acima do teto de barreiras da arena), com céu aberto: o jogador fica em {@code a}; uma cerca a 10
     * blocos sobre chão de pedra; uma torre de 10 toras a 12 blocos, alta demais para clicar do chão. Cama na arena.
     */
    record Scene(BlockPos a, BlockPos bed, List<BlockPos> placed) {
        void clear(GameTestHelper h) {
            for (BlockPos p : placed) h.getLevel().setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
            for (MatintaEntity m : birds(h, this)) m.discard();
        }
    }

    static Scene scene(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos a = h.absolutePos(new BlockPos(0, 20, 0));
        List<BlockPos> placed = new ArrayList<>();
        java.util.function.BiConsumer<BlockPos, BlockState> set = (pos, st) -> {
            level.setBlockAndUpdate(pos, st);
            placed.add(pos);
        };
        set.accept(a.offset(10, -1, 0), Blocks.STONE.defaultBlockState());
        set.accept(a.offset(11, -1, 0), Blocks.STONE.defaultBlockState());
        set.accept(a.offset(10, 0, 0), Blocks.OAK_FENCE.defaultBlockState());
        set.accept(a.offset(0, -1, 12), Blocks.STONE.defaultBlockState());
        set.accept(a.offset(1, -1, 12), Blocks.STONE.defaultBlockState());
        for (int i = 0; i < 10; i++) set.accept(a.offset(0, i, 12), Blocks.OAK_LOG.defaultBlockState());
        h.setBlock(new BlockPos(2, 1, 2), Blocks.BED.red());
        return new Scene(a, h.absolutePos(new BlockPos(2, 1, 2)), placed);
    }

    /** Jogador em sobrevivência na cena, há 10 dias no mundo, com a cama da cena como ponto de renascimento. */
    static ServerPlayer visitor(GameTestHelper h, Scene s, boolean connected) {
        BlockPos rel = new BlockPos(0, 20, 0);
        ServerPlayer p = connected ? TestUtil.connectedPlayer(h, GameType.SURVIVAL, rel) : TestUtil.player(h, GameType.SURVIVAL, rel);
        p.setData(ModAttachments.MATINTA_FIRST_DAY, MatintaVisits.today(h.getLevel()) - 10);
        setBed(p, s.bed);
        return p;
    }

    static void setBed(ServerPlayer p, BlockPos bed) {
        p.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(Level.OVERWORLD, bed, 0, 0), false), false);
    }

    static List<MatintaEntity> birds(GameTestHelper h, Scene s) {
        return h.getLevel().getEntitiesOfClass(MatintaEntity.class, new AABB(s.a).inflate(40), m -> !m.isRemoved());
    }

    static MatintaEntity perched(GameTestHelper h, BlockPos pos) {
        MatintaEntity m = ModEntities.MATINTA.get().create(h.getLevel(), EntitySpawnReason.EVENT);
        m.setState(MatintaState.PERCHED);
        m.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        h.getLevel().addFreshEntity(m);
        return m;
    }

    static Player.BedSleepingProblem trySleep(ServerPlayer p, BlockPos bed) {
        return NeoForge.EVENT_BUS.post(new CanPlayerSleepEvent(p, bed, null)).getProblem();
    }

    static boolean isKey(Component c, String key) {
        return c.getContents() instanceof TranslatableContents t && t.getKey().equals(key);
    }

    /** Quantas dicas da Matinta chegaram ao cliente falso desde a última leitura. */
    static int hints(EmbeddedChannel channel) {
        int n = 0;
        for (Object msg; (msg = channel.readOutbound()) != null; ) {
            if (msg instanceof ClientboundSystemChatPacket chat && isKey(chat.content(), MatintaVisits.MSG_HINT)) n++;
        }
        return n;
    }

    /** Sorteio que sempre falha (só a chance de 100% passa) e um que sempre passa. */
    static RandomSource never() {
        return new SingleThreadedRandomSource(1) {
            @Override
            public float nextFloat() {
                return 0.99999f;
            }
        };
    }

    static RandomSource always() {
        return new SingleThreadedRandomSource(1) {
            @Override
            public float nextFloat() {
                return 0f;
            }
        };
    }

    static MatintaEntity reload(GameTestHelper h, MatintaEntity m) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        m.saveWithoutId(out);
        MatintaEntity copy = new MatintaEntity(ModEntities.MATINTA.get(), h.getLevel());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
        return copy;
    }
}
