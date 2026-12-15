package com.terrabrasilis.gametest;

import com.terrabrasilis.cuca.CucaArena;
import com.terrabrasilis.cuca.CucaCauldronBlockEntity;
import com.terrabrasilis.cuca.CucaEntity;
import com.terrabrasilis.cuca.CucaLair;
import com.terrabrasilis.cuca.CucaState;
import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.MataPowers;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** A Cuca adormecida, o despertar pela bússola e o ciclo da luta no salão. */
final class CucaTests {
    private CucaTests() {}

    /** O covil montado na arena grande: o caldeirão e a Cuca dormindo. */
    record Lair(BlockPos origin, CucaCauldronBlockEntity cauldron, CucaEntity cuca) {}

    static Lair lair(GameTestHelper h) {
        h.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        BlockPos origin = CucaLairTests.placeArena(h);
        CucaCauldronBlockEntity be = (CucaCauldronBlockEntity) h.getLevel().getBlockEntity(origin.above());
        CucaEntity cuca = be.cucaEntity();
        if (cuca == null) cuca = be.spawnSleeping(h.getLevel());
        cuca.fight().autonomous = false; // os testes pedem cada ação à mão
        return new Lair(origin, be, cuca);
    }

    /** Fere a Cuca já fora da invulnerabilidade do despertar. */
    static boolean hurt(Lair lair, ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        lair.cuca().fight().endInvulnerability();
        return lair.cuca().hurtServer(level, source, amount);
    }

    /** Jogador de Armadura Suprema completa dentro do salão. */
    static ServerPlayer supreme(GameTestHelper h, int dx, int dz) {
        ServerPlayer p = fighter(h, GameType.SURVIVAL, dx, dz);
        SupremeTests.dress(p, 4);
        com.terrabrasilis.suprema.SupremePowers.tick(p);
        return p;
    }

    static float lost(ServerPlayer p) {
        return p.getMaxHealth() - p.getHealth();
    }

    /** Jogador falso dentro do salão, a (dx, dz) do caldeirão, contado pelas listas do mod. */
    static ServerPlayer fighter(GameTestHelper h, GameType mode, int dx, int dz) {
        ServerPlayer p = TestUtil.connectedPlayer(h, mode, CucaLairTests.ORIGIN.offset(dx, 1, dz));
        CurupiraEntity.registerExtraPlayer(p);
        return p;
    }

    static InteractionResult useOnCauldron(GameTestHelper h, Lair lair, ServerPlayer p, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = lair.origin().above();
        return h.getLevel().getBlockState(pos).useItemOn(stack, h.getLevel(), p, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    static boolean sealed(GameTestHelper h, Lair lair) {
        return lair.cauldron().entrance().stream().allMatch(p -> h.getLevel().getBlockState(p).is(Blocks.CRYING_OBSIDIAN));
    }

    static void move(ServerPlayer p, BlockPos to) {
        p.setPos(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
    }

    static void register() {
        ModGameTests.bigTest("cuca_sleeps", 100, h -> {
            Lair lair = lair(h);
            CucaEntity cuca = lair.cuca();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            h.assertTrue(cuca.getState() == CucaState.SLEEPING && cuca.getHealth() == CucaEntity.MAX_HEALTH, "nasce dormindo, de vida cheia (800)");
            h.assertTrue(cuca.blockPosition().equals(lair.origin().above().offset(CucaCauldronBlockEntity.BED)), "dorme ao lado do caldeirão");
            h.assertFalse(cuca.hurtServer(h.getLevel(), cuca.damageSources().playerAttack(p), 50f), "dormindo não leva dano");
            h.assertFalse(cuca.canBeSeenAsEnemy(), "dormindo não é alvo");
            h.assertTrue(lair.cauldron().spawnSleeping(h.getLevel()) == null, "uma Cuca só por covil");
            Vec3 where = cuca.position();
            h.runAfterDelay(30, () -> {
                h.assertTrue(cuca.isAlive() && cuca.position().distanceTo(where) < 0.01, "dormindo não se move");
                h.assertTrue(cuca.getHealth() == CucaEntity.MAX_HEALTH, "a vida continua cheia");
                h.succeed();
            });
        });
        ModGameTests.bigTest("compass_awakens", 100, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            ItemStack stick = new ItemStack(Items.STICK);
            h.assertTrue(useOnCauldron(h, lair, p, stick) == InteractionResult.PASS && stick.getCount() == 1
                    && lair.cuca().getState() == CucaState.SLEEPING, "outro item não acorda nem se gasta");
            ItemStack compass = new ItemStack(ModItems.CUCA_COMPASS.get());
            useOnCauldron(h, lair, p, compass);
            h.assertTrue(compass.getCount() == 1 && lair.cuca().getState() == CucaState.SLEEPING, "a bússola não acorda nem se gasta");
            ItemStack heart = new ItemStack(ModItems.HEART_OF_THE_FOUR.get());
            useOnCauldron(h, lair, p, heart);
            h.assertTrue(heart.isEmpty(), "o Coração é consumido");
            h.assertTrue(lair.cuca().getState() == CucaState.FIGHTING && lair.cauldron().getState() == CucaState.FIGHTING, "a Cuca acorda para a luta");
            h.assertTrue(sealed(h, lair), "a entrada se tranca");
            h.assertTrue(lair.cauldron().participants().contains(p.getUUID()), "quem acordou é participante");
            h.assertTrue(hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(p), 10f), "acordada leva dano");
            ItemStack second = new ItemStack(ModItems.HEART_OF_THE_FOUR.get());
            useOnCauldron(h, lair, p, second);
            h.assertTrue(second.getCount() == 1, "com a luta em curso, outro Coração não se gasta");
            h.succeed();
        });
        ModGameTests.bigTest("cuca_ignores_control", 100, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            h.assertTrue(lair.cauldron().awaken(p), "acorda");
            CucaEntity cuca = lair.cuca();
            AirPowers.launch(cuca, p);
            h.assertTrue(cuca.getDeltaMovement().horizontalDistance() == 0 && cuca.getDeltaMovement().y <= 0, "sem arremesso nem empurrão do ar");
            cuca.knockback(2.0, 1, 0, cuca.damageSources().playerAttack(p), 4f);
            cuca.push(3, 1, 3);
            h.assertTrue(cuca.getDeltaMovement().horizontalDistance() == 0 && cuca.getDeltaMovement().y <= 0, "sem empurrão de golpe");
            MataPowers.root(cuca, 100);
            h.assertFalse(cuca.hasEffect(ModEffects.ROOTED), "não enraíza");
            cuca.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 400, 3));
            h.assertTrue(cuca.getEffect(MobEffects.SLOWNESS) != null && cuca.getEffect(MobEffects.SLOWNESS).getDuration() <= CucaEntity.MAX_SLOW_TICKS,
                    "lentidão de no máximo 1 s");
            h.assertFalse(cuca.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1)), "veneno não pega");
            h.assertFalse(cuca.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1)), "fraqueza não pega");
            var type = cuca.getType().builtInRegistryHolder();
            h.assertTrue(type.is(ModTags.Entities.BOSSES), "é chefe");
            h.assertFalse(type.is(ModTags.Entities.FIRE_CREATURES) || type.is(ModTags.Entities.WATER_CREATURES)
                    || type.is(ModTags.Entities.MATA_CREATURES) || type.is(ModTags.Entities.AIR_CREATURES), "nenhum elemento dá +50% nela");
            h.succeed();
        });
        ModGameTests.test("cuca_phases_follow_health", h -> {
            h.assertTrue(CucaEntity.phaseIndex(800, 800) == 0 && CucaEntity.phaseIndex(601, 800) == 0, "fogo até 600");
            h.assertTrue(CucaEntity.phaseIndex(600, 800) == 1 && CucaEntity.phaseIndex(401, 800) == 1, "água de 600 a 400");
            h.assertTrue(CucaEntity.phaseIndex(400, 800) == 2 && CucaEntity.phaseIndex(201, 800) == 2, "mata de 400 a 200");
            h.assertTrue(CucaEntity.phaseIndex(200, 800) == 3 && CucaEntity.phaseIndex(0, 800) == 3, "ar no fim");
            h.assertTrue(CucaEntity.phaseIndex(900, 1200) == 1, "com dois jogadores as fases são quartos de 1200");
            h.assertTrue(CucaEntity.PHASES[0] == Element.FIRE && CucaEntity.PHASES[1] == Element.WATER
                    && CucaEntity.PHASES[2] == Element.MATA && CucaEntity.PHASES[3] == Element.AIR, "ordem: fogo, água, mata, ar");
            h.succeed();
        });
        ModGameTests.test("supreme_halving_does_not_apply_to_cuca", h -> {
            CucaEntity cuca = h.spawnWithNoFreeWill(ModEntities.CUCA.get(), new BlockPos(4, 1, 4));
            Zombie zombie = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
            ServerPlayer a = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            ServerPlayer b = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            for (ServerPlayer p : new ServerPlayer[] {a, b}) {
                SupremeTests.dress(p, 4);
                com.terrabrasilis.suprema.SupremePowers.tick(p);
            }
            a.hurtServer(h.getLevel(), a.damageSources().mobAttack(zombie), 12f);
            b.hurtServer(h.getLevel(), b.damageSources().mobAttack(cuca), 12f);
            float fromZombie = a.getMaxHealth() - a.getHealth(), fromCuca = b.getMaxHealth() - b.getHealth();
            cuca.discard();
            h.assertTrue(fromZombie > 0 && Math.abs(fromCuca - fromZombie) < 0.01f, "a Suprema não corta o dano da Cuca (" + fromZombie + " → " + fromCuca + ")");
            h.succeed();
        });
        registerArena();
    }

    private static void registerArena() {
        ModGameTests.bigTest("arena_blocks_cannot_break_or_place", 100, h -> {
            Lair lair = lair(h);
            ServerLevel level = h.getLevel();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            BlockPos wall = lair.origin().offset(CucaLair.PILLAR_DISTANCE, 2, 0);
            BlockPos outside = lair.origin().offset(0, 2, CucaLair.SHELL);
            var before = new BreakBlockEvent(level, wall, level.getBlockState(wall), p);
            h.assertFalse(NeoForge.EVENT_BUS.post(before).isCanceled(), "sem luta, o pilar pode ser quebrado");
            h.assertTrue(lair.cauldron().awaken(p), "acorda");
            h.assertTrue(NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, wall, level.getBlockState(wall), p)).isCanceled(), "na luta não se quebra bloco do salão");
            h.assertTrue(CucaArena.fightAt(level, lair.origin().offset(3, 1, 3)) == lair.cauldron(), "o salão inteiro está protegido (é onde colocar bloco é recusado)");
            h.assertTrue(CucaArena.fightAt(level, outside) == null, "fora do salão vale a regra normal");
            h.assertFalse(NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, outside, level.getBlockState(outside), p)).isCanceled(), "fora do salão se quebra");
            // o que a luta cria fica dentro do salão e some no reinício
            h.assertTrue(lair.cauldron().placeFightBlock(level, lair.origin().offset(4, 1, 4), Blocks.FIRE.defaultBlockState()), "a luta põe fogo no salão");
            h.assertFalse(lair.cauldron().placeFightBlock(level, lair.origin().offset(0, 1, CucaLair.SHELL + 4), Blocks.FIRE.defaultBlockState()), "a luta não cria bloco fora do salão");
            h.assertFalse(lair.cauldron().placeFightBlock(level, wall, Blocks.WATER.defaultBlockState()), "a luta não troca parede nem pilar");
            lair.cauldron().reset(level);
            h.assertTrue(level.getBlockState(lair.origin().offset(4, 1, 4)).isAir() && lair.cauldron().fightBlocks().isEmpty(), "o reinício limpa o que a luta criou");
            h.assertFalse(NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, wall, level.getBlockState(wall), p)).isCanceled(), "depois do reinício o salão volta ao normal");
            h.succeed();
        });
        ModGameTests.bigTest("entrance_seals_and_reopens", 100, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            h.assertFalse(sealed(h, lair), "dormindo, a entrada está aberta");
            lair.cauldron().awaken(p);
            h.assertTrue(sealed(h, lair), "na luta, trancada");
            lair.cauldron().reset(h.getLevel());
            h.assertTrue(lair.cauldron().entrance().stream().allMatch(c -> h.getLevel().getBlockState(c).isAir()), "no reinício, aberta de novo");
            h.succeed();
        });
        ModGameTests.bigTest("pearl_and_chorus_stay_inside", 100, h -> {
            Lair lair = lair(h);
            ServerLevel level = h.getLevel();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            ServerPlayer creative = fighter(h, GameType.CREATIVE, 2, 3);
            Vec3 out = Vec3.atCenterOf(lair.origin().offset(0, 2, CucaLair.SHELL + 6)), in = Vec3.atCenterOf(lair.origin().offset(6, 1, -6));
            h.assertFalse(NeoForge.EVENT_BUS.post(new EntityTeleportEvent(p, level, out.x, out.y, out.z)).isCanceled(), "sem luta, sai-se à vontade");
            lair.cauldron().awaken(p);
            h.assertTrue(NeoForge.EVENT_BUS.post(new EntityTeleportEvent(p, level, out.x, out.y, out.z)).isCanceled(), "fruta do coro e afins também");
            h.assertFalse(NeoForge.EVENT_BUS.post(new EntityTeleportEvent(p, level, in.x, in.y, in.z)).isCanceled(), "dentro do salão o teleporte vale");
            h.assertFalse(NeoForge.EVENT_BUS.post(new EntityTeleportEvent(creative, level, out.x, out.y, out.z)).isCanceled(), "criativo não fica preso");
            h.assertTrue(NeoForge.EVENT_BUS.post(new EntityTeleportEvent(lair.cuca(), level, out.x, out.y, out.z)).isCanceled(), "a Cuca não sai do salão");
            h.succeed();
        });
        ModGameTests.bigTest("all_dead_resets", 200, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            lair.cauldron().awaken(p);
            hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(p), 300f);
            lair.cauldron().placeFightBlock(h.getLevel(), lair.origin().offset(5, 1, 5), Blocks.COBWEB.defaultBlockState());
            p.setHealth(0f);
            h.runAfterDelay(CucaCauldronBlockEntity.EMPTY_GRACE_TICKS + 10, () -> {
                h.assertTrue(lair.cauldron().getState() == CucaState.SLEEPING && lair.cuca().getState() == CucaState.SLEEPING, "todos mortos: ela volta a dormir");
                h.assertTrue(lair.cuca().getHealth() == CucaEntity.MAX_HEALTH, "de vida cheia");
                h.assertTrue(lair.cuca().blockPosition().equals(lair.origin().above().offset(CucaCauldronBlockEntity.BED)), "no lugar dela");
                h.assertTrue(h.getLevel().getBlockState(lair.origin().offset(5, 1, 5)).isAir(), "o salão é limpo");
                h.assertFalse(sealed(h, lair), "a entrada reabre");
                h.succeed();
            });
        });
        ModGameTests.bigTest("leaving_resets_and_others_do_not_count", 300, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            ServerPlayer creative = fighter(h, GameType.CREATIVE, 2, 3);
            ServerPlayer spectator = fighter(h, GameType.SPECTATOR, -2, 3);
            h.assertFalse(lair.cauldron().awaken(creative), "criativo não acorda a Cuca");
            h.assertFalse(lair.cauldron().awaken(spectator), "espectador também não");
            h.assertTrue(lair.cauldron().awaken(p), "sobrevivência acorda");
            h.assertTrue(lair.cuca().effectiveMaxHealth() == CucaEntity.MAX_HEALTH, "criativo e espectador não aumentam a vida dela");
            h.runAfterDelay(CucaCauldronBlockEntity.EMPTY_GRACE_TICKS + 10, () -> {
                h.assertTrue(lair.cauldron().getState() == CucaState.FIGHTING, "com o lutador lá dentro a luta segue");
                // um atrasado entra com a luta em curso: nada reinicia nem muda a vida dela
                ServerPlayer late = fighter(h, GameType.SURVIVAL, -3, -3);
                hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(late), 100f);
                float health = lair.cuca().getHealth();
                h.runAfterDelay(20, () -> {
                    h.assertTrue(lair.cauldron().getState() == CucaState.FIGHTING && lair.cuca().getHealth() == health
                            && lair.cuca().effectiveMaxHealth() == CucaEntity.MAX_HEALTH, "quem entra atrasado não reinicia a luta");
                    BlockPos away = lair.origin().offset(0, 1, CucaLair.SHELL + 8);
                    move(p, away);
                    move(late, away);
                    h.runAfterDelay(CucaCauldronBlockEntity.EMPTY_GRACE_TICKS + 10, () -> {
                        h.assertTrue(lair.cauldron().getState() == CucaState.SLEEPING, "só criativo e espectador no salão: a luta reinicia");
                        h.assertTrue(lair.cuca().getHealth() == CucaEntity.MAX_HEALTH, "de vida cheia");
                        h.succeed();
                    });
                });
            });
        });
        ModGameTests.bigTest("fight_survives_save_reload", 200, h -> {
            Lair lair = lair(h);
            ServerLevel level = h.getLevel();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            lair.cauldron().awaken(p);
            hurt(lair, level, lair.cuca().damageSources().playerAttack(p), 250f);
            lair.cauldron().placeFightBlock(level, lair.origin().offset(5, 1, 5), Blocks.COBWEB.defaultBlockState());
            // salvar e recarregar o caldeirão no meio da luta
            var tag = lair.cauldron().saveWithoutMetadata(level.registryAccess());
            lair.cauldron().loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
            h.assertTrue(lair.cauldron().getState() == CucaState.FIGHTING && lair.cauldron().fightBlocks().size() == 1
                    && lair.cauldron().participants().contains(p.getUUID()), "o estado da luta vai e volta do disco");
            h.runAfterDelay(5, () -> {
                h.assertTrue(lair.cauldron().getState() == CucaState.SLEEPING, "ao recarregar, a luta recomeça limpa");
                h.assertTrue(lair.cuca().isAlive() && lair.cuca().getState() == CucaState.SLEEPING && lair.cuca().getHealth() == CucaEntity.MAX_HEALTH,
                        "a mesma Cuca, dormindo, de vida cheia");
                h.assertFalse(sealed(h, lair), "a entrada não fica trancada para sempre");
                h.assertTrue(level.getBlockState(lair.origin().offset(5, 1, 5)).isAir(), "o salão é limpo");
                long cucas = level.getEntitiesOfClass(CucaEntity.class, lair.cauldron().arena()).stream().filter(CucaEntity::isAlive).count();
                h.assertTrue(cucas == 1, "uma Cuca só (" + cucas + ")");
                h.succeed();
            });
        });
        ModGameTests.bigTest("orphan_cuca_vanishes", 100, h -> {
            Lair lair = lair(h);
            // uma Cuca antiga deste covil, que o caldeirão não reconhece mais, some ao aparecer
            CucaEntity old = ModEntities.CUCA.get().create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
            old.snapTo(lair.origin().getX() + 5.5, lair.origin().getY() + 1, lair.origin().getZ() + 5.5, 0f, 0f);
            old.setCauldron(lair.origin().above());
            h.getLevel().addFreshEntity(old);
            h.runAfterDelay(5, () -> {
                h.assertTrue(old.isRemoved(), "a Cuca que sobrou some");
                h.assertTrue(lair.cuca().isAlive(), "a do caldeirão fica");
                h.succeed();
            });
        });
        ModGameTests.bigTest("health_scales_with_players", 100, h -> {
            Lair lair = lair(h);
            ServerPlayer a = fighter(h, GameType.SURVIVAL, 0, 3), b = fighter(h, GameType.SURVIVAL, 3, 3);
            lair.cauldron().awaken(a);
            h.assertTrue(lair.cuca().effectiveMaxHealth() == 1200f, "dois jogadores: a vida dela vale 1200 (" + lair.cuca().effectiveMaxHealth() + ")");
            h.assertTrue(lair.cauldron().participants().contains(b.getUUID()), "os dois são participantes");
            hurt(lair, h.getLevel(), h.getLevel().damageSources().indirectMagic(a, a), 300f);
            h.assertTrue(Math.abs(lair.cuca().getHealth() - 600f) < 0.5f, "300 de dano tiram um quarto da barra (sobrou " + lair.cuca().getHealth() + " de 800)");
            lair.cauldron().reset(h.getLevel());
            h.assertTrue(lair.cuca().effectiveMaxHealth() == CucaEntity.MAX_HEALTH && lair.cuca().getHealth() == CucaEntity.MAX_HEALTH, "o reinício volta para 800");
            h.succeed();
        });
        ModGameTests.bigTest("victory_marks_lair_done", 100, h -> {
            Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            lair.cauldron().awaken(p);
            lair.cauldron().placeFightBlock(h.getLevel(), lair.origin().offset(5, 1, 5), Blocks.COBWEB.defaultBlockState());
            hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(p), 5000f);
            h.assertTrue(lair.cuca().isDeadOrDying(), "ela morre");
            h.assertTrue(lair.cauldron().getState() == CucaState.DEFEATED, "o covil fica marcado como vencido");
            h.assertFalse(sealed(h, lair), "a entrada abre");
            h.assertTrue(h.getLevel().getBlockState(lair.origin().offset(5, 1, 5)).isAir(), "o salão é limpo");
            h.assertTrue(lair.cauldron().spawnSleeping(h.getLevel()) == null, "não nasce outra Cuca neste covil");
            ItemStack heart = new ItemStack(ModItems.HEART_OF_THE_FOUR.get());
            useOnCauldron(h, lair, p, heart);
            h.assertTrue(heart.getCount() == 1, "outro Coração não se gasta num covil vencido");
            h.succeed();
        });
    }
}
