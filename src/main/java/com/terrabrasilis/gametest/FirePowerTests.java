package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

final class FirePowerTests {
    private FirePowerTests() {}

    static void register() {
        ModGameTests.test("fire_weapon_ignites", h -> {
            h.assertTrue(hitPig(h, ModItems.NIOBIUM_STEEL_SWORD.get(), true, 1), "espada de fogo deveria incendiar o porco");
            h.assertFalse(hitPig(h, ModItems.NIOBIUM_STEEL_SWORD.get(), false, 3), "espada sem elemento não incendeia");
            h.assertTrue(hitPig(h, ModItems.NIOBIUM_STEEL_MACHETE.get(), true, 5), "facão de fogo deveria incendiar o porco");
            h.succeed();
        });
    }

    /** Um jogador com a arma (de fogo ou não) ataca um porco; devolve se o porco pegou fogo. */
    private static boolean hitPig(GameTestHelper h, Item weapon, boolean fire, int x) {
        Pig pig = h.spawn(EntityTypes.PIG, new BlockPos(x, 1, 2));
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(x, 1, 4));
        ItemStack stack = new ItemStack(weapon);
        p.setItemInHand(InteractionHand.MAIN_HAND, fire ? ElementTests.fire(stack) : stack);
        p.attack(pig);
        return pig.isOnFire();
    }
}
