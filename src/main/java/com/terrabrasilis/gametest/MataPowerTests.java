package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.MataPowers;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Poderes do elemento mata. */
final class MataPowerTests {
    private MataPowerTests() {}

    static void register() {
        ModGameTests.test("mata_weapon_roots", h -> {
            Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 2));
            attacker(h, 1, mata(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(pig);
            h.assertTrue(pig.hasEffect(ModEffects.ROOTED), "espada da mata enraíza");
            h.assertTrue(pig.getEffect(ModEffects.ROOTED).getDuration() <= MataPowers.ROOT_TICKS, "por 1 s");
            Pig plain = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(6, 1, 2));
            attacker(h, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(plain);
            h.assertFalse(plain.hasEffect(ModEffects.ROOTED), "espada comum não enraíza");
            h.succeed();
        });
        ModGameTests.test("rooted_cannot_move", h -> {
            Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
            MataPowers.root(pig, 40);
            h.assertTrue(pig.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) < 1e-6, "sem andar");
            h.assertTrue(pig.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH) < 1e-6, "sem pular");
            h.succeed();
        });
        ModGameTests.test("mata_bonus_vs_water_creature", h -> {
            float mata = hitLoss(h, EntityTypes.DROWNED, 1, true);
            float plain = hitLoss(h, EntityTypes.DROWNED, 6, false);
            h.assertTrue(plain > 0 && Math.abs(mata - plain * MataPowers.WATER_CREATURE_BONUS) < 0.05f,
                    "contra afogado: " + mata + " deveria ser 1,5× " + plain);
            h.succeed();
        });
        ModGameTests.test("mata_no_bonus_vs_zombie", h -> {
            float mata = hitLoss(h, EntityTypes.ZOMBIE, 1, true);
            float plain = hitLoss(h, EntityTypes.ZOMBIE, 6, false);
            h.assertTrue(plain > 0 && Math.abs(mata - plain) < 0.05f, "contra zumbi: " + mata + " deveria ser igual a " + plain);
            h.succeed();
        });
        ModGameTests.test("root_not_on_bosses", h -> {
            IaraTests.dusk(h);
            Mob iara = h.spawnWithNoFreeWill(ModEntities.IARA.get(), new BlockPos(1, 1, 2));
            attacker(h, 1, mata(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(iara);
            h.assertFalse(iara.hasEffect(ModEffects.ROOTED), "chefe não é enraizado");
            h.assertTrue(iara.hasEffect(MobEffects.SLOWNESS) && iara.getEffect(MobEffects.SLOWNESS).getAmplifier() == 0, "chefe: só Lentidão I");
            ServerPlayer victim = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(6, 1, 2));
            attacker(h, 6, mata(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(victim);
            h.assertTrue(victim.hasEffect(ModEffects.ROOTED), "jogador é enraizado");
            h.succeed();
        });
    }

    static ItemStack mata(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.ELEMENT.get(), Element.MATA);
        return stack;
    }

    static ServerPlayer attacker(GameTestHelper h, int x, ItemStack weapon) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(x, 1, 4));
        p.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        return p;
    }

    private static float hitLoss(GameTestHelper h, EntityType<? extends Mob> type, int x, boolean mata) {
        Mob mob = h.spawnWithNoFreeWill(type, new BlockPos(x, 1, 2));
        float before = mob.getHealth();
        Item sword = ModItems.NIOBIUM_STEEL_SWORD.get();
        attacker(h, x, mata ? mata(sword) : new ItemStack(sword)).attack(mob);
        return before - mob.getHealth();
    }
}
