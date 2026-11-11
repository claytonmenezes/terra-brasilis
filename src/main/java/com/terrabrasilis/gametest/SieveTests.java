package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SieveProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class SieveTests {
    private SieveTests() {}

    static void register() {
        ModGameTests.test("sieve_captures_saci", 60, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 5));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            saci.setNoAi(true);
            SieveProjectile sieve = new SieveProjectile(ModEntities.SIEVE.get(), h.getLevel());
            Vec3 start = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 2, 2)));
            sieve.setPos(start.x, start.y, start.z);
            sieve.shoot(0, 0, 1, 1.0f, 0f);
            h.getLevel().addFreshEntity(sieve);
            h.succeedWhen(() -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, Items.DIRT), 16, "terra devolvida");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 1, "um gorro (sem duplicar)");
                h.assertFalse(saci.isAlive(), "saci capturado deveria sumir");
                h.assertFalse(saci.hasHat(), "capturado, o saci fica sem o gorro na cabeça");
            });
        });
        ModGameTests.test("sieve_miss_drops_itself", 60, h -> {
            h.setBlock(new BlockPos(4, 2, 6), Blocks.STONE);
            SieveProjectile sieve = new SieveProjectile(ModEntities.SIEVE.get(), h.getLevel());
            Vec3 start = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 2, 2)));
            sieve.setPos(start.x, start.y + 0.3, start.z);
            sieve.shoot(0, 0, 1, 1.0f, 0f);
            h.getLevel().addFreshEntity(sieve);
            h.succeedWhen(() -> h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SIEVE.get()), 1, "peneira no chão"));
        });
        ModGameTests.test("sieve_recipe", h -> {
            var s = Items.STICK;
            var t = Items.STRING;
            ItemStack out = RecipeTests.craft(h, 3, 3, s, t, s, t, t, t, s, t, s).orElse(ItemStack.EMPTY);
            h.assertTrue(out.is(ModItems.SIEVE.get()), "receita da peneira, gerou " + out);
            h.succeed();
        });
    }
}
