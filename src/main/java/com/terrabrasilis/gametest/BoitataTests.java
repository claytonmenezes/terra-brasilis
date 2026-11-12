package com.terrabrasilis.gametest;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.boitata.BoitataFireball;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.block.Blocks;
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
        ModGameTests.test("boitata_body_hitbox", 40, h -> {
            // a cobra tem ~18 blocos: o rabo também tem hitbox, e bater nele machuca o Boitatá
            BoitataEntity b = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(5, 1, 5));
            h.succeedWhen(() -> {
                var parts = b.getParts();
                var tail = (com.terrabrasilis.boitata.BoitataPart) parts[parts.length - 1];
                h.assertTrue(tail.distanceTo(b) > 13, "o rabo deveria ficar a ~14 blocos da cabeça, está a " + tail.distanceTo(b));
                h.assertTrue(h.getLevel().getEntityOrPart(tail.getId()) == tail, "o servidor acha a parte pelo id");
                float before = b.getHealth();
                tail.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 10f);
                h.assertTrue(b.getHealth() < before, "bater no rabo deveria tirar vida do Boitatá");
            });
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
        ModGameTests.test("boitata_spits_when_far", 100, h -> {
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
            BoitataEntity b = h.spawn(ModEntities.BOITATA.get(), new BlockPos(1, 1, 1));
            b.setTarget(target(h, new BlockPos(6, 1, 6)));
            h.succeedWhen(() -> h.assertTrue(!h.getLevel().getEntitiesOfClass(BoitataFireball.class,
                    new AABB(h.absolutePos(BlockPos.ZERO)).inflate(16), f -> f.getOwner() == b).isEmpty(), "deveria cuspir fogo"));
        });
        ModGameTests.test("boitata_trail_spares_forest", h -> {
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
            h.setBlock(new BlockPos(2, 1, 3), Blocks.OAK_LOG);
            BoitataEntity nearLog = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(2, 1, 2));
            nearLog.leaveFireTrail();
            h.assertFalse(h.getBlockState(new BlockPos(2, 1, 2)).is(Blocks.FIRE), "não põe fogo encostado no tronco");
            BoitataEntity clear = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(6, 1, 6));
            clear.leaveFireTrail();
            h.assertTrue(h.getBlockState(new BlockPos(6, 1, 6)).is(Blocks.FIRE), "em chão limpo deixa fogo");
            h.succeed();
        });
        ModGameTests.test("boitata_trail_spares_canopy", h -> {
            // o fogo do jogo se espalha até 4 blocos para cima: copa baixa ao lado não pode ficar com fogo embaixo
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
            h.setBlock(new BlockPos(4, 4, 3), Blocks.OAK_LEAVES);
            BoitataEntity underCanopy = h.spawnWithNoFreeWill(ModEntities.BOITATA.get(), new BlockPos(3, 1, 3));
            underCanopy.leaveFireTrail();
            h.assertFalse(h.getBlockState(new BlockPos(3, 1, 3)).is(Blocks.FIRE), "não põe fogo debaixo da copa");
            h.succeed();
        });
        ModGameTests.test("boitata_lunge_ignites", 100, h -> {
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(7, 0, 7))) h.setBlock(p, Blocks.STONE);
            BoitataEntity b = h.spawn(ModEntities.BOITATA.get(), new BlockPos(2, 1, 2));
            Pig pig = target(h, new BlockPos(4, 1, 2));
            b.setTarget(pig);
            h.succeedWhen(() -> {
                h.assertTrue(pig.getHealth() < pig.getMaxHealth(), "o bote deveria machucar");
                h.assertTrue(pig.isOnFire(), "o bote deveria incendiar");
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

    private static Pig target(GameTestHelper h, BlockPos pos) {
        Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, pos);
        return pig;
    }

    private static int eyes(GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(3, 1, 3))).inflate(4)).stream()
                .filter(e -> e.getItem().is(ModItems.BOITATA_EYE.get())).mapToInt(e -> e.getItem().getCount()).sum();
    }
}
