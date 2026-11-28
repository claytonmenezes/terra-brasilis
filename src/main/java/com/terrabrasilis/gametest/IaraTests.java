package com.terrabrasilis.gametest;

import com.terrabrasilis.iara.goal.IaraAttackGoal;

import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.iara.IaraState;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import com.terrabrasilis.iara.IaraCharm;
import com.terrabrasilis.iara.IaraSpawner;
import net.minecraft.world.Difficulty;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.elemento.Element;
import java.util.List;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

final class IaraTests {
    private IaraTests() {}

    static void register() {
        ModGameTests.test("iara_attributes", 120, h -> {
            dusk(h);
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(1, 1, 1), new BlockPos(3, 3, 3))) h.setBlock(p, Blocks.WATER);
            IaraEntity wet = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            IaraEntity dry = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(6, 1, 6));
            h.assertValueEqual(wet.getMaxHealth(), 120f, "vida da Iara");
            h.assertValueEqual(wet.getAttributeValue(Attributes.ATTACK_DAMAGE), 4.0, "arranhão da Iara");
            h.runAfterDelay(100, () -> {
                h.assertFalse(wet.isRemoved() || dry.isRemoved(), "a Iara continua no mundo (horário do teste)");
                h.assertValueEqual(wet.getHealth(), 120f, "não se afoga na água");
                h.assertValueEqual(dry.getHealth(), 120f, "não sufoca fora d'água");
                h.succeed();
            });
        });
        ModGameTests.test("iara_drops_comb", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1000f);
            h.runAfterDelay(2, () -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.IARA_COMB.get()), 1, "Iara derrotada dropa 1 pente");
                h.succeed();
            });
        });
        ModGameTests.test("iara_leaves_at_midnight", 80, h -> {
            IaraEntity stays = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(1, 1, 1));
            IaraEntity goes = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(5, 1, 5));
            stays.checkMidnight(13000);
            goes.checkMidnight(18001);
            h.assertTrue(goes.getState() == IaraState.LEAVING, "à meia-noite mergulha e vai embora");
            h.assertTrue(stays.getState() != IaraState.LEAVING, "ao entardecer fica");
            h.succeedWhen(() -> {
                h.assertTrue(goes.isRemoved(), "sumiu");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.IARA_COMB.get()), 0, "sem pente quando vai embora");
            });
        });
        ModGameTests.test("iara_hurt_on_rock_fights", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            iara.setState(IaraState.SEATED);
            h.assertTrue(iara.isSinging(), "sentada na pedra, canta");
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 2f);
            h.assertTrue(iara.getState() == IaraState.FIGHTING, "ferida na pedra, vai lutar");
            h.assertFalse(iara.isSinging(), "lutando, não canta");
            h.succeed();
        });
        ModGameTests.test("iara_state_saved", h -> {
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(3, 1, 3));
            BlockPos home = h.absolutePos(new BlockPos(5, 1, 5));
            iara.setHome(home);
            iara.setState(IaraState.RETURNING);
            IaraEntity copy = reload(h, iara);
            h.assertValueEqual(copy.getState(), IaraState.RETURNING, "estado salvo");
            h.assertValueEqual(copy.getHome(), home, "pedra salva");
            iara.setState(IaraState.GRABBING);
            h.assertValueEqual(reload(h, iara).getState(), IaraState.RETURNING, "agarrão não é salvo: volta para a pedra");
            h.succeed();
        });
        ModGameTests.test("charm_fills_in_range", 220, h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            ServerPlayer near = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            ServerPlayer far = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            far.setPos(far.getX() + 30, far.getY(), far.getZ());
            for (int t = 0; t < IaraCharm.FILL_TICKS; t++) IaraCharm.tickSong(iara, List.of(near, far));
            h.assertTrue(IaraCharm.get(near) >= 0.999f, "no alcance, a barra enche em 200 ticks: " + IaraCharm.get(near));
            h.assertValueEqual(IaraCharm.get(far), 0f, "fora do alcance não enche");
            h.succeed();
        });
        ModGameTests.test("charm_drains_out_of_range", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            p.setPos(p.getX() + 30, p.getY(), p.getZ());
            IaraCharm.set(p, 0.5f);
            for (int t = 0; t < 50; t++) IaraCharm.tickSong(iara, List.of(p));
            h.assertTrue(IaraCharm.get(p) <= 0.001f, "fora do alcance esvazia no dobro: " + IaraCharm.get(p));
            h.succeed();
        });
        ModGameTests.test("charm_full_set_half_speed", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            waterSet(p);
            for (int t = 0; t < IaraCharm.FILL_TICKS; t++) IaraCharm.tickSong(iara, List.of(p));
            h.assertTrue(Math.abs(IaraCharm.get(p) - 0.5f) < 0.01f, "set completo enche na metade: " + IaraCharm.get(p));
            h.succeed();
        });
        ModGameTests.test("charm_broken_by_damage", h -> {
            dusk(h);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
            IaraCharm.set(p, 0.8f);
            p.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 1f);
            h.assertValueEqual(IaraCharm.get(p), 0f, "levar dano quebra o encanto");
            h.succeed();
        });
        ModGameTests.test("iara_hurt_pauses_song", 120, h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            iara.setNoAi(true);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 1f); // sem atacante: continua sentada
            h.assertTrue(iara.getState() == IaraState.SEATED && !iara.isSinging(), "ferida, para de cantar");
            for (int t = 0; t < 20; t++) IaraCharm.tickSong(iara, List.of(p));
            h.assertValueEqual(IaraCharm.get(p), 0f, "sem canto a barra não sobe");
            h.runAfterDelay(IaraEntity.SONG_PAUSE_TICKS + 2, () -> {
                h.assertTrue(iara.isSinging(), "depois de 5 s volta a cantar");
                h.succeed();
            });
        });
        ModGameTests.test("charmed_player_pulled", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 1));
            IaraCharm.set(p, 1f);
            IaraCharm.tickSong(iara, List.of(p));
            Vec3 toIara = iara.position().subtract(p.position()).normalize();
            h.assertTrue(p.getDeltaMovement().dot(toIara) > 0.1, "puxado em direção à Iara: " + p.getDeltaMovement());
            h.assertTrue(p.syncVelocity, "velocidade enviada ao próprio jogador");
            h.succeed();
        });
        ModGameTests.test("grab_and_hold_down", h -> {
            dusk(h);
            pool(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 3));
            ServerPlayer other = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            IaraCharm.set(p, 1f);
            for (int t = 0; t < 40; t++) {
                IaraCharm.tickSong(iara, List.of(p, other));
                iara.tickGrab();
                if (t > 0) h.assertTrue(p.getDeltaMovement().y <= 0, "agarrado não sobe: vy=" + p.getDeltaMovement().y);
            }
            h.assertTrue(iara.getGrabbed() == p && iara.getState() == IaraState.GRABBING, "a Iara agarrou o jogador");
            h.assertTrue(p.getAirSupply() < other.getAirSupply(), "agarrado perde fôlego mais rápido");
            h.succeed();
        });
        ModGameTests.test("grab_not_released_by_damage", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 3));
            iara.grab(p);
            p.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 4f);
            h.assertTrue(iara.getGrabbed() == p, "dano no agarrado não solta");
            h.succeed();
        });
        ModGameTests.test("grabbed_id_synced", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 3));
            h.assertValueEqual(iara.getGrabbedId(), IaraEntity.NO_GRAB, "sem agarrado");
            iara.grab(p);
            h.assertValueEqual(iara.getGrabbedId(), p.getId(), "o cliente sabe quem está agarrado (câmera em terceira pessoa)");
            iara.release(true);
            h.assertValueEqual(iara.getGrabbedId(), IaraEntity.NO_GRAB, "solto: limpa");
            h.succeed();
        });
        ModGameTests.test("three_hits_release", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 3));
            ServerPlayer friend = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 6));
            iara.grab(p);
            for (int i = 0; i < IaraCharm.RELEASE_HITS; i++) {
                h.assertTrue(iara.getGrabbed() == p, "ainda agarrado antes do golpe " + (i + 1));
                iara.damageCooldownTime = 0; // golpes em sequência no mesmo tick
                boolean hurt = iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(friend), 1f);
                h.assertTrue(hurt, "golpe " + (i + 1) + " deveria ferir");
            }
            h.assertTrue(iara.getGrabbed() == null, "3 golpes (de um amigo) soltam");
            h.assertTrue(p.hasEffect(MobEffects.NAUSEA), "escapou atordoado");
            h.assertValueEqual(iara.getState(), IaraState.FIGHTING, "depois de soltar, luta");
            h.succeed();
        });
        ModGameTests.test("grabbed_player_creative_released", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            // o jogador falso fixa o modo em que foi criado: criado em criativo e agarrado à força
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.CREATIVE, new BlockPos(4, 1, 3));
            iara.grab(p);
            iara.tickGrab();
            h.assertTrue(iara.getGrabbed() == null, "criativo: solto");
            h.assertFalse(p.hasEffect(MobEffects.NAUSEA), "sem Náusea");
            h.assertValueEqual(iara.getState(), IaraState.RETURNING, "volta para a pedra");
            h.succeed();
        });
        ModGameTests.test("iara_removed_frees_player", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 3));
            iara.grab(p);
            h.assertTrue(IaraCharm.isGrabbed(p), "agarrado");
            iara.discard();
            h.assertFalse(IaraCharm.isGrabbed(p), "Iara sumiu: jogador livre");
            h.assertTrue(p.hasEffect(MobEffects.NAUSEA), "e atordoado");
            h.succeed();
        });
        ModGameTests.test("second_charmed_not_pulled", h -> {
            dusk(h);
            IaraEntity iara = seated(h, new BlockPos(1, 1, 1));
            ServerPlayer a = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 1));
            ServerPlayer b = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 1));
            iara.grab(a);
            IaraCharm.set(b, 1f);
            b.setDeltaMovement(Vec3.ZERO);
            for (int t = 0; t < 20; t++) IaraCharm.tickSong(iara, List.of(a, b));
            h.assertTrue(b.getDeltaMovement().lengthSqr() < 1e-6, "B não é puxado enquanto ela segura A");
            h.assertTrue(iara.getGrabbed() == a, "continua segurando só A");
            h.succeed();
        });
        ModGameTests.test("iara_fights_swimmer", h -> {
            dusk(h);
            pool(h);
            IaraEntity iara = h.spawn(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            iara.setHome(h.absolutePos(new BlockPos(2, 1, 2)));
            iara.setState(IaraState.FIGHTING);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(5, 1, 2));
            IaraCharm.registerExtraPlayer(iara, p);
            float start = p.getHealth();
            h.succeedWhen(() -> h.assertTrue(p.getHealth() < start, "a Iara ataca quem está na água"));
        });
        ModGameTests.test("iara_chase_speed", h -> {
            h.assertValueEqual(IaraAttackGoal.chaseSpeed(0), IaraAttackGoal.BASE_SWIM_SPEED, "parado: velocidade base");
            h.assertTrue(Math.abs(IaraAttackGoal.chaseSpeed(0.5) - 0.6) < 1e-6, "nadando a 0,5 b/t: ela a 0,6 (20% a mais)");
            h.assertTrue(IaraAttackGoal.BASE_SWIM_SPEED >= 1.2 * IaraAttackGoal.PLAYER_SPRINT_SWIM, "base: 20% acima do nado em sprint");
            var tracker = new IaraAttackGoal.SpeedTracker();
            Vec3 pos = Vec3.ZERO;
            for (int i = 0; i < 40; i++) tracker.update(pos = pos.add(0.5, 0, 0));
            h.assertTrue(Math.abs(tracker.speed() - 0.5) < 0.02, "mede a velocidade do alvo: " + tracker.speed());
            h.succeed();
        });
        ModGameTests.test("iara_swims_fast_to_swimmer", h -> {
            dusk(h);
            pool(h);
            IaraEntity iara = h.spawn(ModEntities.IARA.get(), new BlockPos(0, 1, 0));
            iara.setHome(h.absolutePos(new BlockPos(0, 1, 0)));
            iara.setState(IaraState.FIGHTING);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(7, 1, 7));
            IaraCharm.registerExtraPlayer(iara, p);
            Vec3 start = iara.position();
            h.runAfterDelay(10, () -> {
                double moved = iara.position().subtract(start).horizontalDistance();
                h.assertTrue(moved >= 2.0, "em 10 ticks nada pelo menos 2 blocos rumo ao jogador: " + moved);
                h.succeed();
            });
        });
        ModGameTests.test("iara_returns_when_alone", 220, h -> {
            dusk(h);
            IaraEntity iara = h.spawn(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            BlockPos home = h.absolutePos(new BlockPos(5, 1, 5));
            iara.setHome(home);
            iara.setState(IaraState.FIGHTING);
            h.runAfterDelay(5, () -> h.assertTrue(iara.getState() != IaraState.FIGHTING, "ninguém na água: deixa de lutar"));
            h.succeedWhen(() -> {
                h.assertValueEqual(iara.getState(), IaraState.SEATED, "voltou a sentar");
                h.assertTrue(iara.position().distanceTo(Vec3.atBottomCenterOf(home)) <= 1.5, "na pedra");
            });
        });
        ModGameTests.test("iara_returning_hurt_fights", h -> {
            dusk(h);
            IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            iara.setHome(h.absolutePos(new BlockPos(5, 1, 5)));
            iara.setState(IaraState.RETURNING);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            iara.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1f);
            h.assertValueEqual(iara.getState(), IaraState.FIGHTING, "ferida voltando, volta a lutar");
            h.succeed();
        });
        ModGameTests.test("iara_seated_doesnt_attack", 70, h -> {
            dusk(h);
            pool(h);
            IaraEntity iara = h.spawn(ModEntities.IARA.get(), new BlockPos(2, 1, 2));
            iara.setHome(h.absolutePos(new BlockPos(2, 1, 2)));
            iara.setState(IaraState.SEATED);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(5, 1, 2));
            IaraCharm.registerExtraPlayer(iara, p);
            float start = p.getHealth();
            h.runAfterDelay(60, () -> {
                h.assertValueEqual(p.getHealth(), start, "sentada, só canta");
                h.assertValueEqual(iara.getState(), IaraState.SEATED, "continua na pedra");
                h.succeed();
            });
        });
        ModGameTests.test("iara_spawn_conditions", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            h.assertTrue(IaraSpawner.conditionsMet(p, true, 13000, Difficulty.NORMAL), "rio ao entardecer: pode surgir");
            h.assertFalse(IaraSpawner.conditionsMet(p, true, 6000, Difficulty.NORMAL), "de dia não surge");
            h.assertFalse(IaraSpawner.conditionsMet(p, true, 19000, Difficulty.NORMAL), "depois da meia-noite não surge");
            h.assertTrue(IaraSpawner.conditionsMet(p, true, 24000 + 12500, Difficulty.NORMAL), "entardecer do dia seguinte");
            h.assertFalse(IaraSpawner.conditionsMet(p, true, 13000, Difficulty.PEACEFUL), "no Pacífico não surge");
            h.assertFalse(IaraSpawner.conditionsMet(p, false, 13000, Difficulty.NORMAL), "fora do rio não surge");
            ServerPlayer creative = TestUtil.player(h, GameType.CREATIVE, new BlockPos(2, 1, 2));
            h.assertFalse(IaraSpawner.conditionsMet(creative, true, 13000, Difficulty.NORMAL), "criativo não chama a Iara");
            h.succeed();
        });
        ModGameTests.test("iara_bank_detection", h -> {
            riverBank(h);
            h.assertTrue(IaraSpawner.isBank(h.getLevel(), h.absolutePos(new BlockPos(3, 2, 3))), "pedra com água ao lado é margem");
            h.assertFalse(IaraSpawner.isBank(h.getLevel(), h.absolutePos(new BlockPos(1, 2, 3))), "pedra longe da água não é margem");
            h.assertFalse(IaraSpawner.isBank(h.getLevel(), h.absolutePos(new BlockPos(5, 2, 3))), "em cima da água não é margem");
            h.succeed();
        });
        ModGameTests.test("iara_finds_bank_in_ring", h -> {
            riverBank(h);
            BlockPos bank = h.absolutePos(new BlockPos(3, 2, 3));
            BlockPos center = bank.offset(-25, 0, 0);
            BlockPos found = IaraSpawner.findBank(h.getLevel(), center, null, net.minecraft.util.RandomSource.create(3));
            h.assertTrue(found != null, "achou uma margem");
            double d = Math.sqrt(found.distSqr(center.atY(found.getY())));
            h.assertTrue(d >= IaraSpawner.MIN_DIST && d <= IaraSpawner.MAX_DIST, "a 20–40 blocos: " + d);
            h.assertTrue(IaraSpawner.isBank(h.getLevel(), found), "o lugar achado é margem");
            h.succeed();
        });
        ModGameTests.test("iara_spawn_excluded_near_other", h -> {
            IaraEntity other = seated(h, new BlockPos(3, 1, 3));
            h.assertTrue(IaraSpawner.otherIaraNear(h.getLevel(), other.blockPosition().offset(30, 0, 0)), "já tem Iara a 30 blocos");
            h.succeed();
        });
        ModGameTests.test("iara_spawn_at_bank", h -> {
            dusk(h);
            riverBank(h);
            BlockPos bank = h.absolutePos(new BlockPos(3, 2, 3));
            IaraEntity iara = IaraSpawner.spawnAt(h.getLevel(), bank);
            h.assertTrue(iara != null && iara.getState() == IaraState.SEATED, "surge sentada");
            h.assertValueEqual(iara.getHome(), bank, "a pedra é a casa dela");
            h.assertTrue(iara.blockPosition().equals(bank), "em cima da pedra");
            h.succeed();
        });
    }

    /** Faixa de água em x 4–6 (y 1) ao lado de pedra em x 0–3: a pedra em (3,1,3) é margem; (3,2,3) é onde ela senta. */
    static void riverBank(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 1, 6))) {
            h.setBlock(p, p.getX() <= 3 ? Blocks.STONE : Blocks.WATER);
        }
    }

    static IaraEntity seated(GameTestHelper h, BlockPos rel) {
        IaraEntity iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), rel);
        iara.setHome(h.absolutePos(rel));
        iara.setState(IaraState.SEATED);
        return iara;
    }

    /** Piscina de água 7x3x7 (y 1–3). */
    static void pool(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(7, 3, 7))) h.setBlock(p, Blocks.WATER);
    }

    static void waterSet(ServerPlayer p) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        for (int i = 0; i < 4; i++) {
            ItemStack stack = new ItemStack(items[i]);
            stack.set(ModDataComponents.ELEMENT.get(), Element.WATER);
            p.setItemSlot(slots[i], stack);
        }
    }

    /** Põe o relógio do mundo no entardecer (a Iara vai embora fora do horário). */
    static void dusk(GameTestHelper h) {
        var clock = h.getLevel().registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        new TestEnvironmentDefinition.ClockTime(clock, IaraEntity.DUSK + 1000).setup(h.getLevel());
    }

    static IaraEntity reload(GameTestHelper h, IaraEntity iara) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        iara.saveWithoutId(out);
        IaraEntity copy = new IaraEntity(ModEntities.IARA.get(), h.getLevel());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
        return copy;
    }
}
