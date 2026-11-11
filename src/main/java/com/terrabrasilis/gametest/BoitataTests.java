package com.terrabrasilis.gametest;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

final class BoitataTests {
    private BoitataTests() {}

    static void register() {
        ModGameTests.test("boitata_attributes", h -> {
            BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            h.assertValueEqual(b.getMaxHealth(), 150f, "vida do Boitatá (metade do Wither)");
            h.assertTrue(b.fireImmune(), "Boitatá é imune a fogo");
            h.succeed();
        });
        ModGameTests.test("boitata_drops_eyes", h -> {
            BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(5, 1, 5));
            b.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 1000f);
            h.succeedWhen(() -> {
                int eyes = eyes(h);
                h.assertTrue(eyes >= 1 && eyes <= 2, "deveria dropar 1 a 2 olhos, dropou " + eyes);
            });
        });
        ModGameTests.test("boitata_leaves_at_dawn", 60, h -> {
            BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            b.checkDawn(true);
            h.assertTrue(b.isLeaving(), "ao amanhecer começa a afundar");
            h.succeedWhen(() -> {
                h.assertTrue(b.isRemoved(), "deveria sumir");
                h.assertValueEqual(eyes(h), 0, "sumindo não dropa olho");
            });
        });
        ModGameTests.test("boitata_enraged_below_half", h -> {
            BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            h.assertFalse(b.isEnraged(), "com vida cheia não está furioso");
            b.setHealth(74f);
            h.assertTrue(b.isEnraged(), "abaixo de 50% fica furioso");
            h.succeed();
        });
    }

    private static int eyes(GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(3, 1, 3))).inflate(4)).stream()
                .filter(e -> e.getItem().is(ModItems.BOITATA_EYE.get())).mapToInt(e -> e.getItem().getCount()).sum();
    }
}
