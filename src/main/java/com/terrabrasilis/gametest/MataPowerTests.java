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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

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
        ModGameTests.test("replant_oak", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
            h.setBlock(new BlockPos(2, 2, 2), Blocks.OAK_LOG);
            chop(h, new BlockPos(2, 2, 2), mata(ModItems.NIOBIUM_STEEL_AXE.get()));
            h.succeedWhen(() -> h.assertBlockPresent(Blocks.OAK_SAPLING, new BlockPos(2, 2, 2)));
        });
        ModGameTests.test("replant_jungle", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.GRASS_BLOCK);
            h.setBlock(new BlockPos(2, 2, 2), Blocks.JUNGLE_LOG);
            chop(h, new BlockPos(2, 2, 2), mata(ModItems.NIOBIUM_STEEL_AXE.get()));
            h.succeedWhen(() -> h.assertTrue(h.getBlockState(new BlockPos(2, 2, 2)).is(Blocks.JUNGLE_SAPLING),
                    "muda de selva; em cima=" + h.getBlockState(new BlockPos(2, 2, 2)) + " embaixo=" + h.getBlockState(new BlockPos(2, 1, 2))
                            + " canSurvive=" + Blocks.JUNGLE_SAPLING.defaultBlockState().canSurvive(h.getLevel(), h.absolutePos(new BlockPos(2, 2, 2)))));
        });
        ModGameTests.test("replant_only_on_soil_base", h -> {
            h.setBlock(new BlockPos(1, 1, 2), Blocks.STONE);
            h.setBlock(new BlockPos(1, 2, 2), Blocks.OAK_LOG);
            chop(h, new BlockPos(1, 2, 2), mata(ModItems.NIOBIUM_STEEL_AXE.get()));
            h.setBlock(new BlockPos(5, 1, 2), Blocks.DIRT);
            h.setBlock(new BlockPos(5, 2, 2), Blocks.OAK_LOG);
            h.setBlock(new BlockPos(5, 3, 2), Blocks.OAK_LOG);
            chop(h, new BlockPos(5, 3, 2), mata(ModItems.NIOBIUM_STEEL_AXE.get()));
            h.runAfterDelay(3, () -> {
                h.assertBlockPresent(Blocks.AIR, new BlockPos(1, 2, 2));
                h.assertBlockPresent(Blocks.AIR, new BlockPos(5, 3, 2));
                h.succeed();
            });
        });
        ModGameTests.test("plain_axe_no_replant", h -> {
            h.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
            h.setBlock(new BlockPos(2, 2, 2), Blocks.OAK_LOG);
            chop(h, new BlockPos(2, 2, 2), new ItemStack(ModItems.NIOBIUM_STEEL_AXE.get()));
            h.runAfterDelay(3, () -> {
                h.assertBlockPresent(Blocks.AIR, new BlockPos(2, 2, 2));
                h.succeed();
            });
        });
        ModGameTests.test("mata_hoe_bonemeal", h -> {
            h.setBlock(new BlockPos(3, 1, 2), Blocks.FARMLAND);
            h.setBlock(new BlockPos(3, 2, 2), Blocks.WHEAT);
            ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 2, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, mata(ModItems.NIOBIUM_STEEL_HOE.get()));
            h.assertTrue(MataPowers.tryBonemeal(p, h.absolutePos(new BlockPos(2, 1, 2))), "primeiro uso aduba");
            h.assertTrue(h.getBlockState(new BlockPos(3, 2, 2)).getValue(CropBlock.AGE) > 0, "o trigo a 1 bloco cresceu");
            h.assertFalse(MataPowers.tryBonemeal(p, h.absolutePos(new BlockPos(2, 1, 2))), "antes de 3 s não aduba de novo");
            ServerPlayer plain = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(5, 2, 2));
            plain.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NIOBIUM_STEEL_HOE.get()));
            h.assertFalse(MataPowers.tryBonemeal(plain, h.absolutePos(new BlockPos(5, 1, 2))), "enxada comum não aduba");
            h.succeed();
        });
        ModGameTests.test("photosynthesis_per_piece", h -> {
            ServerPlayer sun = dressedPlayer(h, 1, 2);
            ServerPlayer shade = dressedPlayer(h, 5, 2);
            sun.getFoodData().setFoodLevel(10);
            shade.getFoodData().setFoodLevel(10);
            for (int i = 0; i < MataPowers.PHOTO_TICKS / 20; i++) {
                MataPowers.tickArmor(sun, true);
                MataPowers.tickArmor(shade, false);
            }
            h.assertValueEqual(sun.getFoodData().getFoodLevel(), 12, "2 peças ao sol: +1 de fome por peça a cada 20 s");
            h.assertValueEqual(shade.getFoodData().getFoodLevel(), 10, "sem sol: nada");
            h.succeed();
        });
        ModGameTests.test("mata_set_regen_in_sun", h -> {
            ServerPlayer full = dressedPlayer(h, 1, 4);
            ServerPlayer three = dressedPlayer(h, 5, 3);
            MataPowers.tickArmor(full, true);
            MataPowers.tickArmor(three, true);
            h.assertTrue(full.hasEffect(MobEffects.REGENERATION), "set completo ao sol: regeneração");
            h.assertFalse(three.hasEffect(MobEffects.REGENERATION), "3 peças: sem regeneração");
            h.succeed();
        });
        ModGameTests.test("mata_set_poison_immune", h -> {
            Pig full = dressedPig(h, 1, 4);
            Pig three = dressedPig(h, 5, 3);
            full.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            three.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            h.assertFalse(full.hasEffect(MobEffects.POISON), "set completo: imune a veneno");
            h.assertTrue(three.hasEffect(MobEffects.POISON), "3 peças: envenena");
            h.succeed();
        });
        ModGameTests.test("mata_set_no_thorns", h -> {
            Pig full = dressedPig(h, 1, 4);
            Pig three = dressedPig(h, 5, 3);
            var sources = h.getLevel().damageSources();
            full.hurtServer(h.getLevel(), sources.sweetBerryBush(), 2f);
            full.hurtServer(h.getLevel(), sources.cactus(), 2f);
            three.hurtServer(h.getLevel(), sources.cactus(), 2f);
            h.assertValueEqual(full.getHealth(), full.getMaxHealth(), "set completo: espinhos não ferem");
            h.assertTrue(three.getHealth() < three.getMaxHealth(), "3 peças: cacto fere");
            h.succeed();
        });
    }

    /** Peças da mata em ordem: cabeça, peito, pernas, pés. */
    private static void dress(net.minecraft.world.entity.LivingEntity e, int pieces) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        for (int i = 0; i < pieces; i++) e.setItemSlot(slots[i], mata(items[i]));
    }

    static ServerPlayer dressedPlayer(GameTestHelper h, int x, int pieces) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(x, 1, 2));
        dress(p, pieces);
        return p;
    }

    private static Pig dressedPig(GameTestHelper h, int x, int pieces) {
        Pig p = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(x, 1, 2));
        dress(p, pieces);
        return p;
    }

    private static void chop(GameTestHelper h, BlockPos log, ItemStack axe) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, log.east(2));
        p.setItemInHand(InteractionHand.MAIN_HAND, axe);
        p.gameMode.destroyBlock(h.absolutePos(log));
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
