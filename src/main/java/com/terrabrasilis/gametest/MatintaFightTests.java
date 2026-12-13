package com.terrabrasilis.gametest;

import com.terrabrasilis.gametest.MatintaTests.Platform;
import com.terrabrasilis.matinta.MatintaEntity;
import com.terrabrasilis.matinta.MatintaFight;
import com.terrabrasilis.matinta.MatintaState;
import com.terrabrasilis.matinta.MatintaVisits;
import com.terrabrasilis.matinta.WindGust;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

/**
 * A luta da Matinta: rajada, assobio, mergulho, fúria, desistência e a bruxa que volta. Cada teste corre num tick só,
 * chamando o tick dela à mão: uma Matinta que ficasse no mundo por vários ticks atrapalharia as visitas dos vizinhos.
 */
final class MatintaFightTests {
    private MatintaFightTests() {}

    /** A arena de um teste: plataforma, jogadores falsos registrados e tudo o que precisa sumir no fim. */
    private static final class Arena {
        final GameTestHelper h;
        final ServerLevel level;
        final Platform s;
        final List<ServerPlayer> players = new ArrayList<>();

        Arena(GameTestHelper h) {
            this.h = h;
            this.level = h.getLevel();
            this.s = MatintaTests.platform(h, 40);
        }

        /** Jogador em sobrevivência a {@code dx}/{@code dz} blocos do centro, de pé na plataforma. */
        ServerPlayer player(double dx, double dz) {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, s.rel());
            p.setPos(p.getX() + dx, p.getY(), p.getZ() + dz);
            MatintaVisits.registerExtraPlayer(p);
            players.add(p);
            return p;
        }

        /** A bruxa já lutando com {@code target}, a {@code dx}/{@code dz} do centro e {@code dy} acima do chão. */
        MatintaEntity witch(ServerPlayer target, double dx, double dy, double dz) {
            MatintaEntity m = ModEntities.MATINTA.get().create(level, EntitySpawnReason.EVENT);
            m.snapTo(s.a().getX() + 0.5 + dx, s.a().getY() + dy, s.a().getZ() + 0.5 + dz, 0, 0);
            level.addFreshEntity(m);
            m.startFight(target);
            return m;
        }

        double height(Entity e) {
            return e.getY() - s.a().getY();
        }

        void close() {
            for (ServerPlayer p : players) MatintaVisits.unregisterExtraPlayer(p);
            AABB box = new AABB(s.a()).inflate(40);
            for (Entity e : level.getEntitiesOfClass(Entity.class, box,
                    e -> e instanceof WindGust || e instanceof ItemEntity || e instanceof Pig || e instanceof MatintaEntity)) {
                e.discard();
            }
            s.clear(h);
        }
    }

    private static void fightTest(String name, Consumer<Arena> body) {
        ModGameTests.test(name, h -> {
            Arena a = new Arena(h);
            try {
                body.accept(a);
            } finally {
                a.close();
            }
            h.succeed();
        });
    }

    private static void ticks(MatintaEntity m, int n) {
        for (int i = 0; i < n; i++) m.tick();
    }

    private static int duration(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        MobEffectInstance e = p.getEffect(effect);
        return e == null ? 0 : e.getDuration();
    }

    static void register() {
        fightTest("gust_launches_player", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 6, 4, 0);
            float before = p.getHealth();
            new WindGust(a.level, m).hit(p);
            a.h.assertTrue(p.getHealth() < before, "a rajada fere o jogador");
            a.h.assertValueEqual(p.getDeltaMovement().y, MatintaFight.GUST_LAUNCH, "o jogador é arremessado para o alto");
            // a altura do arremesso, num bicho que o servidor move (o jogador é movido pelo cliente)
            Pig pig = a.h.spawnWithNoFreeWill(EntityTypes.PIG, a.s.rel().offset(3, 0, 3));
            new WindGust(a.level, m).hit(pig);
            a.h.assertValueEqual(pig.getHealth(), pig.getMaxHealth() - MatintaFight.GUST_DAMAGE, "dano 4");
            double y0 = pig.getY(), top = y0;
            for (int i = 0; i < 40; i++) {
                pig.tick();
                top = Math.max(top, pig.getY());
            }
            a.h.assertTrue(top - y0 > 4, "sobe mais de 4 blocos: " + (top - y0));
        });
        fightTest("gust_no_launch_with_air_set", a -> {
            ServerPlayer p = a.player(0, 0);
            AirPowerTests.dress(p, 4);
            MatintaEntity m = a.witch(p, 6, 4, 0);
            float before = p.getHealth();
            new WindGust(a.level, m).hit(p);
            a.h.assertTrue(p.getHealth() < before, "o set do ar não tira o dano");
            a.h.assertTrue(p.getDeltaMovement().y < 0.42, "com o set do ar não é arremessado: " + p.getDeltaMovement().y);
        });
        fightTest("whistle_stuns_in_radius", a -> {
            ServerPlayer near = a.player(8, 0), far = a.player(-12, 0);
            MatintaEntity m = a.witch(near, 0, 1, 0);
            m.fight().setTimers(100000, 1);
            ticks(m, 1);
            a.h.assertTrue(m.isWindingUp(), "preparando o assobio");
            a.h.assertValueEqual(duration(near, MobEffects.NAUSEA), 0, "nada antes de o preparo acabar");
            ticks(m, MatintaFight.WHISTLE_WINDUP);
            a.h.assertFalse(m.isWindingUp(), "o preparo acabou");
            a.h.assertTrue(duration(near, MobEffects.NAUSEA) >= 90, "náusea a 8 blocos: " + duration(near, MobEffects.NAUSEA));
            MobEffectInstance slow = near.getEffect(MobEffects.SLOWNESS);
            a.h.assertTrue(slow != null && slow.getAmplifier() == 1, "lentidão II a 8 blocos");
            a.h.assertValueEqual(duration(far, MobEffects.NAUSEA), 0, "a 12 blocos, sem náusea");
            a.h.assertValueEqual(duration(far, MobEffects.SLOWNESS), 0, "a 12 blocos, sem lentidão");
        });
        fightTest("whistle_cancelled_by_hit", a -> {
            ServerPlayer near = a.player(8, 0);
            MatintaEntity m = a.witch(near, 0, 1, 0);
            m.fight().setTimers(100000, 1);
            ticks(m, 5);
            a.h.assertTrue(m.isWindingUp(), "preparando o assobio");
            m.hurtServer(a.level, a.level.damageSources().generic(), 2f);
            a.h.assertFalse(m.isWindingUp(), "o golpe cancela o preparo");
            ticks(m, MatintaFight.WHISTLE_WINDUP + 10);
            a.h.assertValueEqual(duration(near, MobEffects.NAUSEA), 0, "assobio cancelado: sem náusea");
            a.h.assertValueEqual(duration(near, MobEffects.SLOWNESS), 0, "assobio cancelado: sem lentidão");
            a.h.assertValueEqual(m.fight().phase(), MatintaFight.Phase.HOVER, "volta a pairar, sem mergulho");
        });
        fightTest("whistle_halved_with_air_set", a -> {
            ServerPlayer near = a.player(8, 0);
            AirPowerTests.dress(near, 4);
            MatintaEntity m = a.witch(near, 0, 1, 0);
            m.fight().setTimers(100000, 1);
            ticks(m, MatintaFight.WHISTLE_WINDUP + 1);
            int nausea = duration(near, MobEffects.NAUSEA), slow = duration(near, MobEffects.SLOWNESS);
            a.h.assertTrue(nausea > 0 && nausea <= 50, "náusea pela metade: " + nausea);
            a.h.assertTrue(slow > 0 && slow <= 30, "lentidão pela metade: " + slow);
        });
        fightTest("dive_then_grounded", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 6, 4, 0);
            m.fight().setTimers(100000, 1);
            float before = p.getHealth();
            int n = 0;
            while (m.fight().phase() != MatintaFight.Phase.GROUNDED && n++ < 120) m.tick();
            a.h.assertValueEqual(m.fight().phase(), MatintaFight.Phase.GROUNDED, "depois do assobio ela mergulha e pousa");
            a.h.assertTrue(p.getHealth() < before, "o mergulho feriu o alvo");
            n = 0;
            while (!m.onGround() && n++ < 40) m.tick();
            a.h.assertTrue(m.onGround(), "tocou o chão");
            for (int i = 0; i < MatintaFight.GROUND_TICKS - 2; i++) {
                m.tick();
                a.h.assertTrue(a.height(m) < 1, "no chão, vulnerável: " + a.height(m) + " no tick " + i);
                a.h.assertValueEqual(m.fight().phase(), MatintaFight.Phase.GROUNDED, "ainda no chão no tick " + i);
            }
            ticks(m, 40);
            a.h.assertValueEqual(m.fight().phase(), MatintaFight.Phase.HOVER, "depois volta a voar");
            a.h.assertTrue(a.height(m) > 1, "saiu do chão: " + a.height(m));
        });
        fightTest("hovers_between_3_and_6", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 5, 0, 0);
            m.fight().setTimers(100000, 100000);
            ticks(m, 60); // sobe do chão até a faixa de voo
            for (int i = 0; i < 200; i++) {
                m.tick();
                double height = a.height(m);
                a.h.assertTrue(height >= 2.5 && height <= 6.5, "paira entre 3 e 6 blocos do chão: " + height + " no tick " + i);
            }
            double dist = Math.hypot(m.getX() - p.getX(), m.getZ() - p.getZ());
            a.h.assertTrue(dist > 3 && dist < 10, "dá voltas em torno do alvo: " + dist);
        });
        fightTest("enraged_triple_gust", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity calm = a.witch(p, 6, 4, 0);
            calm.fight().setTimers(1, 100000);
            a.h.assertFalse(calm.isEnraged(), "com a vida cheia, calma");
            ticks(calm, 30);
            a.h.assertValueEqual(calm.fight().gustsShot(), 1, "calma: uma rajada por vez");
            calm.discard();
            MatintaEntity m = a.witch(p, -6, 4, 0);
            m.setHealth(MatintaEntity.MAX_HEALTH / 2);
            m.fight().setTimers(1, 100000);
            a.h.assertTrue(m.isEnraged(), "com metade da vida, enfurecida");
            ticks(m, 30);
            a.h.assertValueEqual(m.fight().gustsShot(), 3, "enfurecida: três rajadas em 30 ticks");
        });
        fightTest("matinta_drops", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 4, 0, 0);
            m.hurtServer(a.level, a.level.damageSources().playerAttack(p), 1000f);
            a.h.assertFalse(m.isAlive(), "morta");
            int feathers = 0, opals = 0;
            for (ItemEntity item : a.level.getEntitiesOfClass(ItemEntity.class, new AABB(m.blockPosition()).inflate(3))) {
                if (item.getItem().is(ModItems.MATINTA_FEATHER.get())) feathers += item.getItem().getCount();
                if (item.getItem().is(ModItems.OPAL.get())) opals += item.getItem().getCount();
            }
            a.h.assertValueEqual(feathers, 1, "uma pena");
            a.h.assertTrue(opals >= 1 && opals <= 2, "1 ou 2 opalas: " + opals);
        });
        fightTest("does_not_chase_far_from_the_fight", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 4, 3, 0);
            double x0 = m.getX(), z0 = m.getZ();
            m.fight().setTimers(100000, 100000);
            p.setPos(p.getX() + 40, p.getY(), p.getZ()); // o alvo corre para longe, ainda ao alcance dela
            ticks(m, 300);
            double strayed = Math.hypot(m.getX() - x0, m.getZ() - z0);
            a.h.assertTrue(strayed > 15 && strayed <= MatintaFight.CHASE_RADIUS + 1, "vai atrás, mas só até 24 blocos da luta: " + strayed);
            a.h.assertValueEqual(m.getState(), MatintaState.FIGHTING, "ainda lutando: o alvo está a menos de 48 blocos");
        });
        fightTest("fight_gives_up", a -> {
            ServerPlayer p = a.player(0, 0);
            MatintaEntity m = a.witch(p, 4, 2, 0); // sem dívida: o pássaro atacado
            p.setPos(p.getX() + 100, p.getY(), p.getZ());
            ticks(m, MatintaFight.GIVE_UP_TICKS - 1);
            a.h.assertValueEqual(m.getState(), MatintaState.FIGHTING, "ainda espera antes dos 600 ticks");
            ticks(m, 2);
            a.h.assertValueEqual(m.getState(), MatintaState.LEAVING, "desiste e vai embora");
            a.h.assertTrue(a.level.getEntitiesOfClass(ItemEntity.class, new AABB(m.blockPosition()).inflate(6)).isEmpty(), "sem drop");
            a.h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), MatintaVisits.today(a.level),
                    "sem dívida, o encontro acabou");
            a.h.assertFalse(p.getData(ModAttachments.MATINTA_DEBT_FLED), "sem dívida, sem marca de fuga");
        });
        fightTest("fleeing_with_debt_brings_witch_next_night", a -> {
            a.h.assertTrue(MatintaVisits.shouldHaunt(true, true, true, false), "fugiu, é noite, Mundo Superior, sem ela por perto");
            a.h.assertFalse(MatintaVisits.shouldHaunt(false, true, true, false), "não fugiu");
            a.h.assertFalse(MatintaVisits.shouldHaunt(true, false, true, false), "de dia");
            a.h.assertFalse(MatintaVisits.shouldHaunt(true, true, false, false), "fora do Mundo Superior");
            a.h.assertFalse(MatintaVisits.shouldHaunt(true, true, true, true), "ela já está aí");

            ServerPlayer p = a.player(0, 0);
            long today = MatintaVisits.today(a.level);
            p.setData(ModAttachments.MATINTA_DEBT_DAY, today);
            MatintaEntity m = a.witch(p, 4, 2, 0);
            m.setDebtor(p.getUUID());
            double x = p.getX();
            p.setPos(x + 100, p.getY(), p.getZ());
            ticks(m, MatintaFight.GIVE_UP_TICKS + 1);
            a.h.assertValueEqual(m.getState(), MatintaState.LEAVING, "desiste da luta");
            a.h.assertValueEqual(p.getData(ModAttachments.MATINTA_DEBT_DAY), today, "a dívida continua");
            a.h.assertTrue(p.getData(ModAttachments.MATINTA_DEBT_FLED), "marcado como fugitivo");
            a.h.assertTrue(p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY) != today, "o encontro não acabou");
            m.discard();

            p.setPos(x, p.getY(), p.getZ());
            long tonight = today * 24000 + 14000, tomorrowNight = tonight + 24000;
            a.h.assertTrue(MatintaVisits.hauntNow(p, tonight).isEmpty(), "na mesma noite ela não volta");
            a.h.assertTrue(MatintaVisits.hauntNow(p, tomorrowNight - 8000).isEmpty(), "de dia ela não vem");
            MatintaEntity witch = MatintaVisits.hauntNow(p, tomorrowNight).orElseThrow();
            a.h.assertValueEqual(witch.getState(), MatintaState.FIGHTING, "a bruxa volta lutando");
            a.h.assertValueEqual(witch.getDebtor().orElse(null), p.getUUID(), "atrás do devedor");
            a.h.assertTrue(witch.getTarget() == p, "o alvo é o devedor");
            double d = witch.position().distanceTo(p.position());
            a.h.assertTrue(d >= MatintaVisits.COLLECT_MIN && d <= MatintaVisits.COLLECT_MAX, "a 6–10 blocos: " + d);
            a.h.assertTrue(witch.shouldBeSaved(), "lutando, é salva com o chunk");
            a.h.assertTrue(MatintaVisits.hauntNow(p, tomorrowNight).isEmpty(), "não vem outra");
        });
        fightTest("debt_cleared_by_death", a -> {
            long today = MatintaVisits.today(a.level);
            // ela morre
            ServerPlayer p = a.player(0, 0);
            p.setData(ModAttachments.MATINTA_DEBT_DAY, today);
            p.setData(ModAttachments.MATINTA_DEBT_FLED, true);
            MatintaEntity m = a.witch(p, 4, 0, 0);
            m.setDebtor(p.getUUID());
            m.hurtServer(a.level, a.level.damageSources().playerAttack(p), 1000f);
            a.h.assertFalse(m.isAlive(), "morta");
            a.h.assertFalse(MatintaVisits.hasDebt(p), "a morte dela quita a dívida");
            a.h.assertFalse(p.getData(ModAttachments.MATINTA_DEBT_FLED), "sem marca de fuga");
            a.h.assertValueEqual(p.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), today, "o encontro acabou");
            // o devedor morre
            ServerPlayer q = a.player(2, 2);
            q.setData(ModAttachments.MATINTA_DEBT_DAY, today);
            MatintaEntity w = a.witch(q, -4, 2, 0);
            w.setDebtor(q.getUUID());
            ticks(w, 5);
            a.h.assertTrue(MatintaVisits.hasDebt(q), "lutando, a dívida continua");
            q.setHealth(0);
            ticks(w, 1);
            a.h.assertFalse(MatintaVisits.hasDebt(q), "a morte do devedor quita a dívida");
            a.h.assertValueEqual(q.getData(ModAttachments.MATINTA_LAST_ENCOUNTER_DAY), today, "o encontro acabou");
            a.h.assertValueEqual(w.getState(), MatintaState.LEAVING, "ela vai embora");
        });
    }
}
