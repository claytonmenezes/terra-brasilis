package com.terrabrasilis.gametest;

import static com.terrabrasilis.gametest.CucaTests.fighter;
import static com.terrabrasilis.gametest.CucaTests.lair;
import static com.terrabrasilis.gametest.CucaTests.lost;
import static com.terrabrasilis.gametest.CucaTests.move;
import static com.terrabrasilis.gametest.CucaTests.supreme;

import com.terrabrasilis.cuca.CucaFight;
import com.terrabrasilis.cuca.CucaLair;
import com.terrabrasilis.cuca.CucaLullaby;
import com.terrabrasilis.cuca.CucaMagic;
import com.terrabrasilis.cuca.CucaMagic.Strength;
import com.terrabrasilis.cuca.CucaState;
import com.terrabrasilis.cuca.phase.AirPhase;
import com.terrabrasilis.cuca.phase.FirePhase;
import com.terrabrasilis.cuca.phase.MataPhase;
import com.terrabrasilis.cuca.phase.WaterPhase;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.suprema.SupremePowers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/** A magia da Cuca, os golpes básicos, a cantiga e as quatro fases. */
final class CucaFightTests {
    /** O que cada força tira de quem está de Suprema completa (metade da base). */
    private static final float SC = Strength.SCORCH.base / 2, CM = Strength.COMMON.base / 2, ST = Strength.STRONG.base / 2,
            PH = Strength.PHASE.base / 2;

    private CucaFightTests() {}

    private static void near(GameTestHelper h, float value, float expected, String what) {
        h.assertTrue(Math.abs(value - expected) <= 0.5f, what + " (esperado " + expected + ", veio " + value + ")");
    }

    private static ServerPlayer netherite(GameTestHelper h, int dx, int dz) {
        ServerPlayer p = fighter(h, GameType.SURVIVAL, dx, dz);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        return p;
    }

    /** O covil com a Cuca acordada e parada (sem escolher ações), na fase {@code phase} (ou nenhuma, com -1). */
    private static CucaTests.Lair fight(GameTestHelper h, ServerPlayer waker, int phase) {
        CucaTests.Lair lair = lair(h);
        h.assertTrue(lair.cauldron().awaken(waker), "acorda");
        lair.cuca().fight().endInvulnerability();
        if (phase >= 0) lair.cuca().fight().enterPhase(phase, false);
        return lair;
    }

    static void register() {
        registerDamage();
        registerLullaby();
        registerFire();
        registerWater();
        registerMata();
        registerAir();
    }

    private static void registerDamage() {
        ModGameTests.test("common_hit_supreme", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            SupremeTests.dress(p, 4);
            SupremePowers.tick(p);
            p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 3));
            CucaMagic.hit(p, null, Strength.COMMON);
            near(h, lost(p), CM, "golpe comum de Suprema: metade, mesmo com Resistência IV");
            h.succeed();
        });
        ModGameTests.test("strong_hit_supreme", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            SupremeTests.dress(p, 4);
            CucaMagic.hit(p, null, Strength.STRONG);
            near(h, lost(p), ST, "ataque forte de Suprema: metade");
            ServerPlayer half = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            half.setItemSlot(EquipmentSlot.HEAD, new ItemStack(com.terrabrasilis.registry.ModItems.SUPREME_ARMOR.get(0).get()));
            half.setItemSlot(EquipmentSlot.CHEST, new ItemStack(com.terrabrasilis.registry.ModItems.SUPREME_ARMOR.get(1).get()));
            CucaMagic.hit(half, null, Strength.COMMON);
            near(h, lost(half), Strength.COMMON.base * 0.75f, "duas peças supremas tiram um quarto");
            h.succeed();
        });
        ModGameTests.test("common_hit_netherite", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            for (var e : new Object[][] {{EquipmentSlot.HEAD, Items.NETHERITE_HELMET}, {EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE},
                    {EquipmentSlot.LEGS, Items.NETHERITE_LEGGINGS}, {EquipmentSlot.FEET, Items.NETHERITE_BOOTS}}) {
                p.setItemSlot((EquipmentSlot) e[0], new ItemStack((net.minecraft.world.item.Item) e[1]));
            }
            CucaMagic.hit(p, null, Strength.COMMON);
            near(h, lost(p), Strength.COMMON.base, "golpe comum de netherite: inteiro");
            h.succeed();
        });
        ModGameTests.test("strong_hit_netherite_kills", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
            CucaMagic.hit(p, null, Strength.STRONG);
            near(h, lost(p), Strength.STRONG.base, "sem a Suprema, o ataque forte entra inteiro (netherite não segura nada)");
            ServerPlayer s = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            SupremeTests.dress(s, 4);
            CucaMagic.hit(s, null, Strength.PHASE);
            near(h, lost(s), PH, "o grande ataque da fase é o golpe mais forte, mas não mata de uma vez");
            h.succeed();
        });
        ModGameTests.test("magic_ignores_fire_and_drowning_immunity", h -> {
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
            SupremeTests.dress(p, 4);
            SupremePowers.tick(p);
            p.hurtServer(h.getLevel(), p.damageSources().lava(), 6f);
            p.hurtServer(h.getLevel(), p.damageSources().drown(), 6f);
            h.assertTrue(lost(p) == 0f, "a Suprema é imune a fogo e a afogamento (" + lost(p) + ")");
            CucaMagic.hit(p, null, Strength.SCORCH);
            near(h, lost(p), SC, "a magia da Cuca fere assim mesmo");
            h.succeed();
        });
        ModGameTests.bigTest("her_own_hall_does_not_hurt_her", 100, h -> {
            ServerPlayer p = supreme(h, 0, 6);
            CucaTests.Lair lair = fight(h, p, 0);
            var cuca = lair.cuca();
            lair.cuca().fight().endInvulnerability();
            var src = cuca.damageSources();
            for (var s : new net.minecraft.world.damagesource.DamageSource[] {src.inWall(), src.inFire(), src.onFire(), src.lava(), src.drown(), src.cramming(), src.magic()}) {
                h.assertFalse(cuca.hurtServer(h.getLevel(), s, 50f), "o salão não a fere: " + s.getMsgId());
            }
            h.assertTrue(cuca.getHealth() == cuca.getMaxHealth(), "vida cheia");
            h.assertTrue(cuca.hurtServer(h.getLevel(), src.playerAttack(p), 5f), "quem luta com ela, fere");
            h.succeed();
        });
        ModGameTests.bigTest("reappears_only_where_she_fits", 100, h -> {
            ServerPlayer p = supreme(h, 0, 6);
            CucaTests.Lair lair = fight(h, p, 0);
            CucaFight f = lair.cuca().fight();
            ServerLevel level = h.getLevel();
            for (int i = 0; i < 300; i++) {
                BlockPos spot = f.randomSpot(2, 16);
                if (spot == null) continue;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = 0; dy <= 2; dy++) {
                            BlockPos c = spot.offset(dx, dy, dz);
                            h.assertTrue(level.getBlockState(c).getCollisionShape(level, c).isEmpty(), "sem parede nem pilar encostado em " + spot);
                        }
                    }
                }
            }
            BlockPos pillar = lair.origin().offset(CucaLair.pillarCenter(0).getX(), 1, CucaLair.pillarCenter(0).getZ());
            h.assertFalse(f.roomFor(pillar.north(2)) && f.roomFor(pillar.south(2)) && f.roomFor(pillar.east(2)) && f.roomFor(pillar.west(2)),
                    "colada num pilar ela não cabe");
            h.succeed();
        });
        ModGameTests.bigTest("staff_hits_who_comes_close", 100, h -> {
            ServerPlayer close = supreme(h, 0, -2), far = supreme(h, 0, 8);
            CucaTests.Lair lair = fight(h, close, -1);
            lair.cuca().fight().staff();
            h.assertTrue(lost(close) == 0f, "ela ergue o cajado antes: nada na hora");
            h.runAfterDelay(CucaFight.STAFF_WINDUP + 3, () -> {
                near(h, lost(close), CM, "o cajado dá um golpe comum em quem ficou perto");
                h.assertTrue(lost(far) == 0f, "e nada em quem está longe");
                h.succeed();
            });
        });
        ModGameTests.bigTest("teleport_stays_in_the_hall", 100, h -> {
            ServerPlayer p = supreme(h, 0, 2);
            CucaTests.Lair lair = fight(h, p, -1);
            ServerLevel level = h.getLevel();
            for (int i = 0; i < 30; i++) {
                lair.cuca().fight().teleport();
                Vec3 at = lair.cuca().position();
                BlockPos c = lair.origin().above();
                h.assertTrue(CucaLair.insideArena(at.x - 0.5 - c.getX(), at.z - 0.5 - c.getZ()) && at.y == c.getY(), "reaparece no chão do salão (" + at + ")");
                h.assertTrue(level.getBlockState(lair.cuca().blockPosition()).isAir() && level.getBlockState(lair.cuca().blockPosition().above(2)).isAir(),
                        "num lugar livre, fora de pilar");
            }
            h.succeed();
        });
        ModGameTests.bigTest("phase_change_is_invulnerable_and_shown_weak", 200, h -> {
            ServerPlayer p = supreme(h, 0, 2);
            CucaTests.Lair lair = lair(h);
            lair.cuca().fight().autonomous = true;
            lair.cauldron().awaken(p);
            h.runAfterDelay(3, () -> {
                CucaFight f = lair.cuca().fight();
                h.assertTrue(f.phaseIndex() == 0 && f.phase() instanceof FirePhase, "a luta abre na fase do fogo");
                h.assertTrue(f.invulnerable() && !lair.cuca().hurtServer(h.getLevel(), lair.cuca().damageSources().playerAttack(p), 20f),
                        "invulnerável na troca de fase");
                h.assertTrue(f.busy(), "o ataque da fase é mostrado logo na entrada");
                h.assertTrue(!((FirePhase) f.phase()).burning().isEmpty(), "as poças de fogo acendem");
                h.assertTrue(lost(p) == 0f, "nada fere antes do aviso fechar");
            });
            h.runAfterDelay(CucaFight.TRANSITION_TICKS + 8, () -> h.assertTrue(lair.cuca().hurtServer(h.getLevel(),
                    lair.cuca().damageSources().playerAttack(p), 20f), "passados 3 s, ela volta a levar dano"));
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS + 8, () -> {
                near(h, lost(p), SC, "a apresentação só arranha, não mata");
                h.assertTrue(lair.cauldron().getState() == CucaState.FIGHTING && !lair.cuca().fight().busy(), "e a luta segue");
                h.succeed();
            });
        });
        ModGameTests.bigTest("phases_switch_at_600_400_200", 100, h -> {
            ServerPlayer p = supreme(h, 0, 2);
            CucaTests.Lair lair = lair(h);
            lair.cuca().fight().autonomous = true;
            lair.cauldron().awaken(p);
            ServerLevel level = h.getLevel();
            BlockPos wet = lair.origin().offset(5, 1, 5);
            h.runAfterDelay(2, () -> {
                h.assertTrue(lair.cuca().fight().phaseIndex() == 0, "800: fogo");
                h.assertTrue(lair.cauldron().fightBlocks().stream().anyMatch(b -> level.getBlockState(b).is(Blocks.FIRE)), "há fogo no salão");
                lair.cuca().setHealth(599f);
            });
            h.runAfterDelay(4, () -> {
                h.assertTrue(lair.cuca().fight().phase() instanceof WaterPhase, "abaixo de 600: água");
                h.assertTrue(lair.cauldron().fightBlocks().stream().noneMatch(b -> level.getBlockState(b).is(Blocks.FIRE)), "o fogo some");
                h.assertTrue(level.getBlockState(wet).is(Blocks.WATER), "o salão alaga");
                h.assertTrue(lair.cuca().fight().invulnerable(), "invulnerável na troca");
                lair.cuca().setHealth(399f);
            });
            h.runAfterDelay(6, () -> {
                h.assertTrue(lair.cuca().fight().phase() instanceof MataPhase, "abaixo de 400: mata");
                // as raízes nascem em pontos sorteados e podem cair justo aqui: o que importa é não sobrar água
                h.assertTrue(level.getFluidState(wet).isEmpty(), "a água some");
                h.assertTrue(lair.cauldron().fightBlocks().stream().anyMatch(b -> level.getBlockState(b).is(Blocks.MANGROVE_ROOTS)), "as raízes crescem");
                lair.cuca().setHealth(199f);
            });
            h.runAfterDelay(8, () -> {
                h.assertTrue(lair.cuca().fight().phase() instanceof AirPhase, "abaixo de 200: ar");
                h.assertTrue(lair.cauldron().fightBlocks().isEmpty(), "as raízes somem");
                h.assertTrue(lair.cuca().phase() == com.terrabrasilis.elemento.Element.AIR, "a barra acompanha");
                h.succeed();
            });
        });
    }

    private static void registerLullaby() {
        ModGameTests.bigTest("lullaby_grounds_flyers", 100, h -> {
            ServerPlayer p = supreme(h, 0, 3);
            CucaTests.Lair lair = fight(h, p, -1);
            var flight = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
            h.assertTrue(flight.getValue() > 0, "de Suprema, voa");
            p.getAbilities().flying = true;
            h.assertTrue(CucaLullaby.apply(lair.cuca().fight(), p) == CucaLullaby.Outcome.FELL, "quem voa cai");
            SupremePowers.tick(p);
            h.assertTrue(!p.getAbilities().flying && flight.getValue() == 0, "sem voo, mesmo de Suprema completa");
            h.assertTrue(p.hasEffect(ModEffects.GROUNDED) && !p.hasEffect(ModEffects.SPELLBOUND), "fica sem voo, mas não adormece");
            h.assertTrue(p.getEffect(ModEffects.GROUNDED).getDuration() >= 100, "por alguns segundos");
            p.removeEffect(ModEffects.GROUNDED);
            SupremePowers.tick(p);
            h.assertTrue(flight.getValue() > 0, "passado o efeito, o voo volta");
            h.succeed();
        });
        ModGameTests.bigTest("lullaby_sleeps_visible_grounded", 100, h -> {
            ServerPlayer p = supreme(h, 0, 3);
            CucaTests.Lair lair = fight(h, p, -1);
            h.assertTrue(CucaLullaby.sees(lair.cuca(), p), "ela vê quem está no meio do salão");
            h.assertTrue(CucaLullaby.apply(lair.cuca().fight(), p) == CucaLullaby.Outcome.SLEPT, "no chão e à vista: adormece");
            h.assertTrue(p.hasEffect(ModEffects.SPELLBOUND), "fica preso");
            h.runAfterDelay(CucaLullaby.STRIKE_DELAY + 3, () -> {
                near(h, lost(p), ST, "e leva o golpe forte em cheio");
                h.succeed();
            });
        });
        ModGameTests.bigTest("lullaby_spares_hidden", 100, h -> {
            ServerPlayer hidden = supreme(h, 0, -11), seen = supreme(h, 4, -11);
            CucaTests.Lair lair = fight(h, seen, -1);
            h.assertFalse(CucaLullaby.sees(lair.cuca(), hidden), "atrás do pilar, ela não vê");
            h.assertTrue(CucaLullaby.apply(lair.cuca().fight(), hidden) == CucaLullaby.Outcome.SPARED, "no chão e escondido: escapa");
            h.assertFalse(hidden.hasEffect(ModEffects.SPELLBOUND) || hidden.hasEffect(ModEffects.GROUNDED), "sem efeito nenhum");
            h.assertTrue(CucaLullaby.apply(lair.cuca().fight(), seen) == CucaLullaby.Outcome.SLEPT, "ao lado do pilar, à vista: adormece");
            h.succeed();
        });
        ModGameTests.bigTest("lullaby_is_announced", 200, h -> {
            ServerPlayer p = supreme(h, 0, 3);
            CucaTests.Lair lair = fight(h, p, -1);
            h.assertTrue(CucaLullaby.WARN_TICKS >= 60, "pelo menos 3 s de aviso");
            CucaLullaby.start(lair.cuca().fight());
            h.assertTrue(lair.cuca().isSinging() && lair.cuca().fight().busy(), "ela para e canta");
            h.runAfterDelay(CucaLullaby.WARN_TICKS - 5, () -> h.assertFalse(p.hasEffect(ModEffects.SPELLBOUND), "antes do canto fechar, nada"));
            h.runAfterDelay(CucaLullaby.WARN_TICKS + 3, () -> {
                h.assertTrue(p.hasEffect(ModEffects.SPELLBOUND), "quando fecha, pega quem ficou à vista");
                h.assertFalse(lair.cuca().isSinging() || lair.cuca().fight().busy(), "e ela volta à luta");
                h.succeed();
            });
        });
    }

    private static void registerFire() {
        ModGameTests.bigTest("fire_pools_burn_the_immune", 100, h -> {
            ServerPlayer p = supreme(h, 0, 2);
            CucaTests.Lair lair = fight(h, p, 0);
            FirePhase fire = (FirePhase) lair.cuca().fight().phase();
            h.assertTrue(fire.burning().size() >= 9, "há poças de fogo (" + fire.burning().size() + " blocos)");
            h.assertTrue(fire.burning().stream().allMatch(b -> lair.cauldron().arena().contains(Vec3.atCenterOf(b))), "todas dentro do salão");
            move(p, fire.burning().iterator().next());
            h.assertTrue(fire.inFire(p), "o jogador está numa poça");
            h.runAfterDelay(CucaFight.HAZARD_INTERVAL + 3, () -> {
                h.assertTrue(lost(p) >= SC && lost(p) <= SC * 2, "a poça queima até quem é imune a fogo (" + lost(p) + ")");
                lair.cuca().fight().enterPhase(1, false);
                h.assertTrue(h.getLevel().getBlockState(p.blockPosition()).is(Blocks.WATER), "no fim da fase o fogo dá lugar à água");
                h.succeed();
            });
        });
        ModGameTests.bigTest("fireball_chases_and_burns", 100, h -> {
            ServerPlayer p = supreme(h, 0, 2), other = supreme(h, 8, 2);
            CucaTests.Lair lair = fight(h, p, 0);
            FirePhase fire = (FirePhase) lair.cuca().fight().phase();
            fire.fireball(lair.cuca().fight(), p);
            h.assertTrue(fire.fireballs() == 1, "uma bola de fogo no ar");
            h.runAfterDelay(45, () -> {
                h.assertTrue(fire.fireballs() == 0, "ela chega ao alvo");
                h.assertTrue(lost(p) >= CM && lost(p) <= CM + SC * 2, "golpe comum (" + lost(p) + ")");
                h.assertTrue(fire.burning().contains(p.blockPosition()), "e deixa fogo onde acerta");
                h.assertTrue(lost(other) == 0f || fire.inFire(other), "quem não era o alvo não leva a bola");
                h.succeed();
            });
        });
        ModGameTests.bigTest("flame_trail_is_strong_on_the_line", 300, h -> {
            ServerPlayer p = supreme(h, 0, 2), aside = supreme(h, 6, 2);
            CucaTests.Lair lair = fight(h, p, 0);
            FirePhase fire = (FirePhase) lair.cuca().fight().phase();
            int pools = fire.burning().size();
            fire.flameTrail(lair.cuca().fight(), p);
            h.runAfterDelay(FirePhase.TRAIL_WARN - 4, () -> h.assertTrue(lost(p) == 0f || fire.inFire(p), "antes de acender, nada"));
            h.runAfterDelay(FirePhase.TRAIL_WARN + 3, () -> {
                h.assertTrue(lost(p) >= ST && lost(p) <= ST + SC * 2, "golpe forte em quem está na linha (" + lost(p) + ")");
                h.assertTrue(lost(aside) == 0f || fire.inFire(aside), "nada em quem está fora dela");
                h.assertTrue(fire.burning().size() > pools, "o rastro fica aceso");
            });
            h.runAfterDelay(FirePhase.TRAIL_WARN + FirePhase.TRAIL_TICKS + 5, () -> {
                h.assertTrue(fire.burning().size() <= pools + 1, "e se apaga depois de 6 s");
                h.succeed();
            });
        });
        ModGameTests.bigTest("overflow_kills_the_grounded", 200, h -> {
            ServerPlayer low = supreme(h, 0, 2), high = supreme(h, 2, 2);
            CucaTests.Lair lair = fight(h, low, 0);
            CucaFight f = lair.cuca().fight();
            h.assertTrue(CucaFight.LETHAL_WARN_TICKS >= 80, "aviso de pelo menos 4 s");
            f.startLethal(false);
            BlockPos top = lair.origin().above().offset(7, 2, 6);
            h.assertTrue(h.getLevel().getBlockState(top).is(Blocks.BASALT) && h.getLevel().getBlockState(top.offset(-2, -2, 0)).is(Blocks.BASALT),
                    "sobem escadas de basalto durante o aviso");
            move(high, top.above());
            h.assertTrue(f.phase().escapes(f, high) && !f.phase().escapes(f, low), "3 blocos acima do chão escapa");
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS - 15, () -> h.assertTrue(lost(low) < PH, "durante o aviso ninguém leva o golpe"));
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS + 3, () -> {
                h.assertTrue(low.isAlive() && lost(low) >= PH, "quem ficou no chão leva o grande golpe, mesmo de Suprema");
                h.assertTrue(lost(high) == 0f, "quem subiu não leva nada (" + lost(high) + ")");
                h.assertTrue(h.getLevel().getBlockState(top).isAir(), "as escadas descem");
                h.succeed();
            });
        });
    }

    private static void registerWater() {
        ModGameTests.bigTest("hall_floods_and_pulls_to_the_centre", 100, h -> {
            ServerPlayer p = supreme(h, 8, 0);
            CucaTests.Lair lair = fight(h, p, 1);
            ServerLevel level = h.getLevel();
            WaterPhase water = (WaterPhase) lair.cuca().fight().phase();
            BlockPos c = lair.origin().above();
            h.assertTrue(level.getBlockState(c.offset(5, 0, 5)).is(Blocks.WATER) && level.getBlockState(c.offset(0, 0, 16)).is(Blocks.WATER)
                    && level.getBlockState(c.offset(13, 0, 13)).is(Blocks.WATER), "o salão e os nichos alagam");
            h.assertTrue(level.getBlockState(c.offset(5, 1, 5)).isAir(), "só até a cintura");
            h.assertFalse(level.getBlockState(c.offset(0, 0, CucaLair.ENTRANCE_Z + 2)).is(Blocks.WATER), "a água não sai do salão");
            h.assertTrue(level.getBlockState(c.offset(8, 0, 0)).is(Blocks.DEEPSLATE_BRICKS), "os pilares ficam");
            h.assertTrue(water.pull(lair.cuca().fight(), p), "a correnteza puxa");
            h.assertTrue(p.getDeltaMovement().x < -0.2 && Math.abs(p.getDeltaMovement().z) < 0.05, "para o centro (" + p.getDeltaMovement() + ")");
            lair.cuca().fight().enterPhase(2, false);
            h.assertTrue(level.getBlockState(c.offset(5, 0, 5)).isAir() || level.getBlockState(c.offset(5, 0, 5)).is(Blocks.MANGROVE_ROOTS),
                    "no fim da fase a água some");
            h.succeed();
        });
        ModGameTests.bigTest("jet_hits_and_pushes", 100, h -> {
            ServerPlayer p = supreme(h, 0, 4), aside = supreme(h, 7, 0);
            CucaTests.Lair lair = fight(h, p, 1);
            move(p, lair.origin().above().offset(0, 1, 4)); // fora da água, para a correnteza não mexer na velocidade
            ((WaterPhase) lair.cuca().fight().phase()).jet(lair.cuca().fight(), p);
            h.runAfterDelay(WaterPhase.JET_WARN + 3, () -> {
                near(h, lost(p), CM, "o jato dá um golpe comum");
                h.assertTrue(p.getDeltaMovement().z > 1.0, "e empurra para longe dela (" + p.getDeltaMovement() + ")");
                h.assertTrue(lost(aside) == 0f, "fora do caminho, nada");
                h.succeed();
            });
        });
        ModGameTests.bigTest("bubble_traps_who_stays", 100, h -> {
            ServerPlayer p = supreme(h, 0, 4), aside = supreme(h, 6, 4);
            CucaTests.Lair lair = fight(h, p, 1);
            ((WaterPhase) lair.cuca().fight().phase()).bubbleTrap(lair.cuca().fight(), p);
            h.runAfterDelay(WaterPhase.TRAP_WARN + 3, () -> {
                near(h, lost(p), ST, "a bolha dá um golpe forte");
                h.assertTrue(p.hasEffect(ModEffects.SPELLBOUND), "e prende");
                h.assertTrue(lost(aside) == 0f && !aside.hasEffect(ModEffects.SPELLBOUND), "quem está fora dela, nada");
                h.succeed();
            });
        });
        ModGameTests.bigTest("high_tide_spares_only_the_bubble", 200, h -> {
            ServerPlayer drowned = supreme(h, 0, 4), safe = supreme(h, 3, 4), wrong = supreme(h, 5, 4);
            CucaTests.Lair lair = fight(h, drowned, 1);
            CucaFight f = lair.cuca().fight();
            WaterPhase water = (WaterPhase) f.phase();
            f.startLethal(false);
            h.assertTrue(water.safeNiche() >= 0 && water.safeNiche() < 4, "um dos nichos tem a bolha de ar");
            water.setSafeNiche(1);
            BlockPos c = lair.origin().above();
            move(safe, c.offset(CucaLair.NICHE_CENTER, 0, CucaLair.NICHE_CENTER));
            move(wrong, c.offset(-CucaLair.NICHE_CENTER, 0, CucaLair.NICHE_CENTER));
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS + 3, () -> {
                h.assertTrue(drowned.isAlive() && lost(drowned) >= PH, "a maré afoga até quem respira debaixo d'água");
                h.assertTrue(wrong.isAlive() && lost(wrong) >= PH, "o nicho errado não salva");
                h.assertTrue(lost(safe) == 0f, "na bolha de ar, nada (" + lost(safe) + ")");
                h.succeed();
            });
        });
    }

    private static void registerMata() {
        ModGameTests.bigTest("roots_hurt_who_touches", 100, h -> {
            ServerPlayer p = supreme(h, 0, 2);
            CucaTests.Lair lair = fight(h, p, 2);
            MataPhase mata = (MataPhase) lair.cuca().fight().phase();
            h.assertTrue(mata.roots().size() >= 6, "há raízes pelo chão (" + mata.roots().size() + ")");
            h.assertTrue(mata.roots().stream().allMatch(b -> lair.cauldron().arena().contains(Vec3.atCenterOf(b))
                    && h.getLevel().getBlockState(b).is(Blocks.MANGROVE_ROOTS)), "todas dentro do salão");
            h.assertFalse(mata.grow(lair.cuca().fight(), p.blockPosition()), "raiz não brota em cima de ninguém");
            move(p, mata.roots().iterator().next().above());
            h.assertTrue(mata.touching(p), "o jogador está em cima de uma raiz");
            h.runAfterDelay(CucaFight.HAZARD_INTERVAL + 3, () -> {
                h.assertTrue(lost(p) >= SC && lost(p) <= SC * 2, "a raiz fere até de Suprema (" + lost(p) + ")");
                lair.cuca().fight().enterPhase(3, false);
                h.assertTrue(lair.cauldron().fightBlocks().isEmpty(), "no fim da fase as raízes somem");
                h.succeed();
            });
        });
        ModGameTests.bigTest("snare_holds_for_the_full_time", 100, h -> {
            ServerPlayer p = supreme(h, 0, 4), aside = supreme(h, 6, 4);
            CucaTests.Lair lair = fight(h, p, 2);
            ((MataPhase) lair.cuca().fight().phase()).snare(lair.cuca().fight(), p);
            h.runAfterDelay(MataPhase.SNARE_WARN + 2, () -> {
                near(h, lost(p), CM, "o laço dá um golpe comum");
                h.assertTrue(p.hasEffect(ModEffects.SPELLBOUND) && p.getEffect(ModEffects.SPELLBOUND).getDuration() >= MataPhase.SNARE_TICKS - 5,
                        "e prende por tempo cheio, mesmo de Suprema");
                h.assertTrue(lost(aside) == 0f && !aside.hasEffect(ModEffects.SPELLBOUND), "quem está longe, nada");
                h.succeed();
            });
        });
        ModGameTests.bigTest("thorns_under_everyones_feet", 100, h -> {
            ServerPlayer stays = supreme(h, 0, 4), leaves = supreme(h, 6, 4);
            CucaTests.Lair lair = fight(h, stays, 2);
            ((MataPhase) lair.cuca().fight().phase()).thorns(lair.cuca().fight());
            move(leaves, lair.origin().above().offset(6, 0, 7));
            h.runAfterDelay(MataPhase.THORN_WARN + 3, () -> {
                near(h, lost(stays), ST, "espinhos: golpe forte em quem ficou");
                h.assertTrue(lost(leaves) == 0f, "quem saiu da marca, nada");
                h.succeed();
            });
        });
        ModGameTests.bigTest("embrace_closes_on_who_stays", 200, h -> {
            ServerPlayer stays = supreme(h, 0, 4), leaves = supreme(h, 6, 4), barely = supreme(h, -6, 4);
            CucaTests.Lair lair = fight(h, stays, 2);
            CucaFight f = lair.cuca().fight();
            f.startLethal(false);
            BlockPos c = lair.origin().above();
            move(leaves, c.offset(6, 0, 9));
            move(barely, c.offset(-6, 0, 6));
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS + 3, () -> {
                h.assertTrue(stays.isAlive() && lost(stays) >= PH, "quem ficou parado leva o grande golpe");
                h.assertTrue(barely.isAlive() && lost(barely) >= PH, "dois blocos não bastam");
                // as raízes do salão nascem em pontos sorteados: se uma cair onde ele parou, arranha, mas o abraço não o pega
                h.assertTrue(!leaves.isDeadOrDying() && lost(leaves) <= SC * 6, "quem saiu dali (5 blocos) escapa do abraço (" + lost(leaves) + ")");
                h.succeed();
            });
        });
    }

    private static void registerAir() {
        ModGameTests.bigTest("wind_swirls_and_song_comes_faster", 100, h -> {
            ServerPlayer p = supreme(h, 8, 0);
            CucaTests.Lair lair = fight(h, p, 3);
            AirPhase air = (AirPhase) lair.cuca().fight().phase();
            h.assertTrue(air.swirl(lair.cuca().fight(), p), "o vento arrasta");
            Vec3 v = p.getDeltaMovement();
            h.assertTrue(Math.abs(v.z) > 0.2 && Math.abs(v.x) < 0.05, "de lado, em volta do centro (" + v + ")");
            h.assertTrue(air.lullabyInterval() < CucaFight.LULLABY_INTERVAL, "a cantiga fica mais frequente");
            h.assertTrue(air.teleportInterval() < CucaFight.TELEPORT_INTERVAL, "e ela some e reaparece mais vezes");
            h.succeed();
        });
        ModGameTests.bigTest("gust_throws_and_wall_crushes", 100, h -> {
            ServerPlayer open = supreme(h, 0, 4), cornered = supreme(h, 0, 16);
            CucaTests.Lair lair = fight(h, open, 3);
            AirPhase air = (AirPhase) lair.cuca().fight().phase();
            air.gust(lair.cuca().fight(), open);
            air.gust(lair.cuca().fight(), cornered);
            h.assertTrue(air.nearWall(lair.cuca().fight(), cornered) && !air.nearWall(lair.cuca().fight(), open), "só um deles está junto da parede");
            h.assertTrue(open.getDeltaMovement().z > 1.0 && open.getDeltaMovement().y > 0.3, "a rajada arremessa para longe dela (" + open.getDeltaMovement() + ")");
            h.runAfterDelay(AirPhase.SLAM_TICKS + 3, () -> {
                near(h, lost(open), CM, "no meio do salão: só o golpe comum");
                near(h, lost(cornered), CM + ST, "contra a parede: comum mais forte");
                h.succeed();
            });
        });
        ModGameTests.bigTest("blink_strikes_from_behind", 100, h -> {
            ServerPlayer p = supreme(h, 6, 6), far = supreme(h, -8, 0);
            CucaTests.Lair lair = fight(h, p, 3);
            ((AirPhase) lair.cuca().fight().phase()).blink(lair.cuca().fight(), p);
            h.assertTrue(lair.cuca().distanceTo(p) <= 2.6, "ela reaparece colada no alvo (" + lair.cuca().distanceTo(p) + ")");
            h.assertTrue(lost(p) == 0f, "o golpe não é na hora");
            h.runAfterDelay(AirPhase.BLINK_WARN + 3, () -> {
                near(h, lost(p), ST, "quem não saiu leva o golpe forte");
                h.assertTrue(lost(far) == 0f, "longe, nada");
                h.succeed();
            });
        });
        ModGameTests.bigTest("eye_of_the_storm_spares_the_centre", 200, h -> {
            ServerPlayer out = supreme(h, 10, 0), in = supreme(h, 2, 2);
            CucaTests.Lair lair = fight(h, out, 3);
            CucaFight f = lair.cuca().fight();
            f.startLethal(false);
            h.assertTrue(((AirPhase) f.phase()).eye(), "o olho do furacão se forma");
            h.runAfterDelay(CucaFight.LETHAL_WARN_TICKS + 3, () -> {
                h.assertTrue(out.isAlive() && lost(out) >= PH, "fora do centro: leva o grande golpe");
                h.assertTrue(lost(in) == 0f, "junto do caldeirão: nada (" + lost(in) + ")");
                h.succeed();
            });
        });
    }
}
