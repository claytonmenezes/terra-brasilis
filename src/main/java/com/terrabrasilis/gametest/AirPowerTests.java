package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Poderes do elemento ar: armas. */
final class AirPowerTests {
    private AirPowerTests() {}

    static void register() {
        ModGameTests.test("air_weapon_launches", h -> {
            Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
            measureRise(h, pig, rise -> h.assertTrue(rise >= 3.0 && rise <= 5.0,
                    "porco golpeado com espada do ar deveria subir entre 3 e 5 blocos, subiu " + rise));
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(pig);
        });
        ModGameTests.test("air_weapon_no_launch_on_bosses", h -> {
            Mob curupira = h.spawnWithNoFreeWill(ModEntities.CURUPIRA.get(), new BlockPos(2, 1, 2));
            measureRise(h, curupira, rise -> h.assertTrue(rise <= 0.5,
                    "chefe golpeado com espada do ar não sobe mais de 0,5 bloco, subiu " + rise));
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(curupira);
        });
        ModGameTests.test("air_bonus_vs_mata_creature", h -> {
            float air = hitLoss(h, EntityTypes.BOGGED, 1, air(ModItems.NIOBIUM_STEEL_SWORD.get()));
            float plain = hitLoss(h, EntityTypes.BOGGED, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(plain > 0 && Math.abs(air - plain * AirPowers.MATA_CREATURE_BONUS) < 0.05f,
                    "contra bogged: " + air + " deveria ser 1,5× " + plain);
            h.succeed();
        });
        ModGameTests.test("air_no_bonus_vs_zombie", h -> {
            float air = hitLoss(h, EntityTypes.ZOMBIE, 1, air(ModItems.NIOBIUM_STEEL_SWORD.get()));
            float plain = hitLoss(h, EntityTypes.ZOMBIE, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(plain > 0 && Math.abs(air - plain) < 0.05f, "contra zumbi: " + air + " deveria ser igual a " + plain);
            h.succeed();
        });
        ModGameTests.test("launch_applies_to_players", h -> {
            ServerPlayer victim = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            EmbeddedChannel channel = (EmbeddedChannel) victim.connection.getConnection().channel();
            channel.outboundMessages().clear();
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(victim);
            // quem move o jogador é o cliente: o arremesso tem de chegar a ele num pacote de velocidade
            double up = channel.outboundMessages().stream()
                    .filter(m -> m instanceof ClientboundSetEntityMotionPacket p && p.id() == victim.getId())
                    .mapToDouble(m -> ((ClientboundSetEntityMotionPacket) m).movement().y)
                    .max().orElse(Double.NaN);
            h.assertTrue(up >= AirPowers.LAUNCH_VELOCITY - 1e-3,
                    "o jogador golpeado deveria receber velocidade para cima " + AirPowers.LAUNCH_VELOCITY + ", recebeu " + up);
            h.succeed();
        });
    }

    /** Acompanha a altura do alvo por 40 ticks e entrega a maior subida (em blocos) para a verificação. */
    private static void measureRise(GameTestHelper h, LivingEntity target, java.util.function.DoubleConsumer check) {
        double start = target.getY();
        double[] max = {start};
        h.onEachTick(() -> max[0] = Math.max(max[0], target.getY()));
        h.runAfterDelay(40, () -> {
            check.accept(max[0] - start);
            h.succeed();
        });
    }

    static ItemStack air(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.ELEMENT.get(), Element.AIR);
        return stack;
    }

    /** Vida que um mob (sem vontade própria) perde com um golpe da arma dada. */
    static float hitLoss(GameTestHelper h, EntityType<? extends Mob> type, int x, ItemStack weapon) {
        Mob mob = h.spawnWithNoFreeWill(type, new BlockPos(x, 1, 2));
        float before = mob.getHealth();
        MataPowerTests.attacker(h, x, weapon).attack(mob);
        return before - mob.getHealth();
    }
}
