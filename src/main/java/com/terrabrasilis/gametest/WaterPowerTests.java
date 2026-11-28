package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.LavaCrustBlock;
import com.terrabrasilis.registry.ModBlocks;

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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.neoforged.neoforge.common.NeoForgeMod;
import com.terrabrasilis.elemento.WaterPowers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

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
        ModGameTests.test("water_tool_leaves_lava", h -> {
            h.assertTrue(breakNextToLava(h, water(ModItems.NIOBIUM_STEEL_PICKAXE.get()), Blocks.LAVA.defaultBlockState())
                    .is(Blocks.LAVA), "ferramenta de água não esfria a lava (quem esfria são as botas)");
            h.succeed();
        });
        ModGameTests.test("water_boots_crust_lava", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
            z.setItemSlot(EquipmentSlot.FEET, water(ModItems.NIOBIUM_STEEL_BOOTS.get()));
            BlockPos near = new BlockPos(3, 0, 3), covered = new BlockPos(1, 0, 6), flowing = new BlockPos(1, 0, 1),
                    far = new BlockPos(5, 0, 3);
            for (BlockPos p : new BlockPos[] {near, covered, far}) h.setBlock(p, Blocks.LAVA);
            h.setBlock(flowing, Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, 2));
            h.setBlock(covered.above(), Blocks.STONE);
            z.setOnGround(true);
            WaterPowers.tickBoots(z);
            h.assertTrue(h.getBlockState(near).is(ModBlocks.LAVA_CRUST.get()), "lava parada a 2 blocos, com ar em cima, vira crosta");
            h.assertTrue(h.getBlockState(covered).is(Blocks.LAVA), "lava coberta fica");
            h.assertTrue(h.getBlockState(flowing).getBlock() == Blocks.LAVA, "lava corrente fica");
            h.assertTrue(h.getBlockState(far).is(Blocks.LAVA), "lava a 4 blocos fica (raio 3)");
            h.succeed();
        });
        ModGameTests.test("plain_boots_leave_lava", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
            z.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.NIOBIUM_STEEL_BOOTS.get()));
            h.setBlock(new BlockPos(3, 0, 3), Blocks.LAVA);
            z.setOnGround(true);
            WaterPowers.tickBoots(z);
            h.assertTrue(h.getBlockState(new BlockPos(3, 0, 3)).is(Blocks.LAVA), "botas sem elemento não mexem na lava");
            h.succeed();
        });
        ModGameTests.test("water_boots_keep_crust", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
            z.setItemSlot(EquipmentSlot.FEET, water(ModItems.NIOBIUM_STEEL_BOOTS.get()));
            h.setBlock(new BlockPos(2, 0, 3), ModBlocks.LAVA_CRUST.get().defaultBlockState().setValue(LavaCrustBlock.AGE, 3));
            z.setOnGround(true);
            WaterPowers.tickBoots(z);
            h.assertValueEqual(h.getBlockState(new BlockPos(2, 0, 3)).getValue(LavaCrustBlock.AGE), 0,
                    "com as botas perto a crosta não racha");
            h.succeed();
        });
        ModGameTests.test("lava_crust_melts_back", 1200, h -> {
            BlockPos pos = new BlockPos(2, 0, 2);
            h.setBlock(pos, ModBlocks.LAVA_CRUST.get());
            h.succeedWhen(() -> h.assertTrue(h.getBlockState(pos).is(Blocks.LAVA), "a crosta racha e volta a ser lava"));
        });
        ModGameTests.test("lava_crust_breaks_to_lava", h -> {
            BlockPos pos = new BlockPos(2, 0, 2);
            h.setBlock(pos, ModBlocks.LAVA_CRUST.get());
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            p.gameMode.destroyBlock(h.absolutePos(pos));
            h.assertTrue(h.getBlockState(pos).is(Blocks.LAVA), "quebrada, a crosta volta a ser lava");
            h.assertValueEqual(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(h.absolutePos(BlockPos.ZERO)).inflate(8)).size(), 0, "não dropa nada");
            h.succeed();
        });
        ModGameTests.test("water_set_keeps_air", h -> {
            for (int x : new int[] {1, 5}) for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(x, y, 2), Blocks.WATER);
            // porco: se afoga de verdade (o zumbi debaixo d'água vira afogado e não perde fôlego)
            Pig full = armoredPig(h, 1, 4);
            Pig plain = armoredPig(h, 5, 0);
            for (int i = 0; i < 20; i++) {
                full.baseTick();
                plain.baseTick();
            }
            h.assertValueEqual(full.getAirSupply(), full.getMaxAirSupply(), "set completo: o fôlego não cai");
            h.assertTrue(plain.getAirSupply() < plain.getMaxAirSupply(), "sem o set o fôlego cai; ar=" + plain.getAirSupply());
            h.succeed();
        });
        ModGameTests.test("water_tool_no_submerged_penalty", h -> {
            BlockState stone = Blocks.STONE.defaultBlockState();
            float land = miner(h, 1, false, water(ModItems.NIOBIUM_STEEL_PICKAXE.get())).getDestroySpeed(stone);
            float under = miner(h, 4, true, water(ModItems.NIOBIUM_STEEL_PICKAXE.get())).getDestroySpeed(stone);
            float plainUnder = miner(h, 7, true, new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get())).getDestroySpeed(stone);
            h.assertTrue(Math.abs(land - under) < 0.01f, "picareta de água: submersa " + under + " deveria ser igual a terra firme " + land);
            h.assertTrue(plainUnder < land, "picareta sem elemento submersa é mais lenta: " + plainUnder + " vs " + land);
            h.succeed();
        });
        ModGameTests.test("water_armor_attributes", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
            double swimBase = z.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED);
            z.setItemSlot(EquipmentSlot.HEAD, water(ModItems.NIOBIUM_STEEL_HELMET.get()));
            z.setItemSlot(EquipmentSlot.FEET, water(ModItems.NIOBIUM_STEEL_BOOTS.get()));
            h.runAfterDelay(2, () -> {
                h.assertTrue(Math.abs(z.getAttributeValue(NeoForgeMod.SWIM_SPEED) - swimBase * 1.5) < 0.001,
                        "2 peças: nado ×1,5, está " + z.getAttributeValue(NeoForgeMod.SWIM_SPEED));
                h.assertTrue(Math.abs(z.getAttributeValue(Attributes.OXYGEN_BONUS) - 2.0) < 0.001,
                        "2 peças: fôlego +2, está " + z.getAttributeValue(Attributes.OXYGEN_BONUS));
                z.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                z.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
                h.runAfterDelay(2, () -> {
                    h.assertTrue(Math.abs(z.getAttributeValue(NeoForgeMod.SWIM_SPEED) - swimBase) < 0.001, "sem peças: nado normal");
                    h.assertTrue(z.getAttributeValue(Attributes.OXYGEN_BONUS) < 0.001, "sem peças: fôlego normal");
                    h.succeed();
                });
            });
        });
        ModGameTests.test("water_set_no_drowning", h -> {
            Zombie full = armored(h, 1, 4);
            Zombie three = armored(h, 5, 3);
            full.hurtServer(h.getLevel(), h.getLevel().damageSources().drown(), 4f);
            three.hurtServer(h.getLevel(), h.getLevel().damageSources().drown(), 4f);
            h.assertValueEqual(full.getHealth(), full.getMaxHealth(), "set completo não se afoga");
            h.assertTrue(three.getHealth() < three.getMaxHealth(), "3 peças ainda se afogam");
            h.succeed();
        });
        ModGameTests.test("water_set_night_vision", h -> {
            for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(2, y, 2), Blocks.WATER);
            Zombie under = armored(h, 2, 4);
            under.baseTick();
            Zombie dry = armored(h, 6, 4);
            dry.baseTick();
            WaterPowers.tickArmor(under);
            WaterPowers.tickArmor(dry);
            h.assertTrue(under.hasEffect(MobEffects.NIGHT_VISION), "set completo com a cabeça na água enxerga (visão noturna)");
            h.assertFalse(dry.hasEffect(MobEffects.NIGHT_VISION), "fora d'água não ganha visão noturna");
            h.succeed();
        });
    }

    /** Porco parado com {@code pieces} peças de água (cabeça, peito, pernas, pés). */
    private static Pig armoredPig(GameTestHelper h, int x, int pieces) {
        Pig p = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(x, 1, 2));
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        for (int i = 0; i < pieces; i++) p.setItemSlot(slots[i], water(items[i]));
        return p;
    }

    /** Zumbi parado com {@code pieces} peças de água (cabeça, peito, pernas, pés); o jogador falso não leva dano nem efeito. */
    private static Zombie armored(GameTestHelper h, int x, int pieces) {
        Zombie p = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(x, 1, 2));
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        for (int i = 0; i < pieces; i++) p.setItemSlot(slots[i], water(items[i]));
        return p;
    }

    /** Pedra em (2,2,2) com a lava em (3,2,2); o jogador quebra a pedra e devolve o bloco onde estava a lava. */
    private static BlockState breakNextToLava(GameTestHelper h, ItemStack tool, BlockState lava) {
        BlockPos stone = new BlockPos(2, 2, 2), lavaPos = new BlockPos(3, 2, 2);
        h.setBlock(stone.below(), Blocks.STONE);
        h.setBlock(lavaPos.below(), Blocks.STONE);
        h.setBlock(stone, Blocks.STONE);
        h.setBlock(lavaPos, lava);
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 2, 2));
        p.setItemInHand(InteractionHand.MAIN_HAND, tool);
        p.gameMode.destroyBlock(h.absolutePos(stone));
        return h.getBlockState(lavaPos);
    }

    /** Jogador com a ferramenta: em terra firme (no chão) ou com a cabeça na água e sem pé no chão. */
    private static ServerPlayer miner(GameTestHelper h, int x, boolean submerged, ItemStack tool) {
        if (submerged) for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(x, y, 2), Blocks.WATER);
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(x, submerged ? 2 : 1, 2));
        p.setItemInHand(InteractionHand.MAIN_HAND, tool);
        p.setOnGround(!submerged);
        p.baseTick(); // atualiza "olhos na água"
        p.setOnGround(!submerged);
        return p;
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
