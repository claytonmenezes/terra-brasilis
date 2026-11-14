package com.terrabrasilis.gametest;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

final class WaterPowerTests {
    private WaterPowerTests() {}

    static void register() {
        ModGameTests.test("water_weapon_soaks", h -> {
            Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 2));
            pig.igniteForSeconds(5);
            attacker(h, 1, water(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(pig);
            h.assertFalse(pig.isOnFire(), "espada de água apaga o fogo do alvo");
            h.assertTrue(pig.hasEffect(MobEffects.SLOWNESS) && pig.getEffect(MobEffects.SLOWNESS).getAmplifier() == 0,
                    "espada de água dá Lentidão I");
            Pig plain = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(6, 1, 2));
            attacker(h, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(plain);
            h.assertFalse(plain.hasEffect(MobEffects.SLOWNESS), "espada sem elemento não dá Lentidão");
            h.succeed();
        });
        ModGameTests.test("water_weapon_bonus_vs_fire", h -> {
            float water = hitLoss(h, EntityTypes.BLAZE, 1, true);
            float plain = hitLoss(h, EntityTypes.BLAZE, 6, false);
            h.assertTrue(plain > 0 && Math.abs(water - plain * 1.5f) < 0.05f, "contra Blaze: " + water + " deveria ser 1,5× " + plain);
            h.succeed();
        });
        ModGameTests.test("water_weapon_no_bonus_vs_zombie", h -> {
            float water = hitLoss(h, EntityTypes.ZOMBIE, 1, true);
            float plain = hitLoss(h, EntityTypes.ZOMBIE, 6, false);
            h.assertTrue(plain > 0 && Math.abs(water - plain) < 0.05f, "contra zumbi: " + water + " deveria ser igual a " + plain);
            h.succeed();
        });
        ModGameTests.test("water_weapon_bonus_hits_boitata_part", h -> {
            float water = partLoss(h, 1, true);
            float plain = partLoss(h, 6, false);
            h.assertTrue(plain > 0 && Math.abs(water - plain * 1.5f) < 0.05f, "gomo do Boitatá: " + water + " deveria ser 1,5× " + plain);
            h.succeed();
        });
    }

    static ItemStack water(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.ELEMENT.get(), Element.WATER);
        return stack;
    }

    private static ServerPlayer attacker(GameTestHelper h, int x, ItemStack weapon) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(x, 1, 4));
        p.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        return p;
    }

    private static float hitLoss(GameTestHelper h, EntityType<? extends Mob> type, int x, boolean water) {
        Mob mob = h.spawnWithNoFreeWill(type, new BlockPos(x, 1, 2));
        float before = mob.getHealth();
        Item sword = ModItems.NIOBIUM_STEEL_SWORD.get();
        attacker(h, x, water ? water(sword) : new ItemStack(sword)).attack(mob);
        return before - mob.getHealth();
    }

    private static float partLoss(GameTestHelper h, int x, boolean water) {
        BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(x, 1, 2));
        Entity part = b.getParts()[0];
        float before = b.getHealth();
        Item sword = ModItems.NIOBIUM_STEEL_SWORD.get();
        attacker(h, x, water ? water(sword) : new ItemStack(sword)).attack(part);
        return before - ((LivingEntity) b).getHealth();
    }
}
