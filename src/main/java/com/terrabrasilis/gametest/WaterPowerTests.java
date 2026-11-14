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
        ModGameTests.test("water_tool_cools_source_lava", h -> {
            h.assertTrue(breakNextToLava(h, water(ModItems.NIOBIUM_STEEL_PICKAXE.get()), Blocks.LAVA.defaultBlockState())
                    .is(Blocks.OBSIDIAN), "lava parada encostada vira obsidiana");
            h.succeed();
        });
        ModGameTests.test("water_tool_cools_flowing_lava", h -> {
            BlockState flowing = Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, 2);
            h.assertTrue(breakNextToLava(h, water(ModItems.NIOBIUM_STEEL_PICKAXE.get()), flowing).is(Blocks.COBBLESTONE),
                    "lava corrente encostada vira pedregulho");
            h.succeed();
        });
        ModGameTests.test("plain_tool_leaves_lava", h -> {
            h.assertTrue(breakNextToLava(h, new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get()), Blocks.LAVA.defaultBlockState())
                    .is(Blocks.LAVA), "picareta sem elemento não mexe na lava");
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
