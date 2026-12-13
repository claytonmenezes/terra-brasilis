package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.FirePowers;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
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
        ModGameTests.test("fire_bonus_vs_air_creature", h -> {
            float fire = AirPowerTests.hitLoss(h, EntityTypes.PHANTOM, 1, fire(ModItems.NIOBIUM_STEEL_SWORD.get()));
            float plain = AirPowerTests.hitLoss(h, EntityTypes.PHANTOM, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(plain > 0 && Math.abs(fire - plain * FirePowers.AIR_CREATURE_BONUS) < 0.05f,
                    "contra phantom: " + fire + " deveria ser 1,5× " + plain);
            h.succeed();
        });
        ModGameTests.test("fire_pickaxe_smelts_iron", h -> {
            int ingots = TopazTests.mine(h, Blocks.IRON_ORE.defaultBlockState(), fire(ModItems.NIOBIUM_STEEL_PICKAXE.get()),
                    new BlockPos(2, 2, 2), Items.IRON_INGOT);
            h.assertValueEqual(ingots, 1, "picareta de fogo deveria dropar lingote de ferro");
            h.succeed();
        });
        ModGameTests.test("fire_axe_smelts_log", h -> {
            int charcoal = TopazTests.mine(h, Blocks.OAK_LOG.defaultBlockState(), fire(ModItems.NIOBIUM_STEEL_AXE.get()),
                    new BlockPos(2, 2, 2), Items.CHARCOAL);
            h.assertValueEqual(charcoal, 1, "machado de fogo deveria dropar carvão vegetal");
            h.succeed();
        });
        ModGameTests.test("silk_touch_disables_smelting", h -> {
            ItemStack pick = fire(ModItems.NIOBIUM_STEEL_PICKAXE.get());
            pick.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
            h.assertValueEqual(TopazTests.mine(h, Blocks.IRON_ORE.defaultBlockState(), pick, new BlockPos(2, 2, 2), Items.IRON_ORE), 1,
                    "com Toque Suave o minério sai inteiro");
            h.succeed();
        });
        ModGameTests.test("plain_pickaxe_no_smelt", h -> {
            h.assertValueEqual(TopazTests.mine(h, Blocks.IRON_ORE.defaultBlockState(), new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get()),
                    new BlockPos(2, 2, 2), Items.RAW_IRON), 1, "picareta sem elemento dropa ferro bruto");
            h.succeed();
        });
        ModGameTests.test("fire_armor_reduces_per_piece", h -> {
            float plain = damageTaken(h, 1, 0, h.getLevel().damageSources().inFire(), 10f);
            float fire2 = damageTaken(h, 4, 2, h.getLevel().damageSources().inFire(), 10f);
            h.assertTrue(plain > 0, "sem elemento o fogo machuca");
            h.assertTrue(Math.abs(fire2 - plain * 0.6f) < 0.01f, "2 peças de fogo: 60% do dano (" + fire2 + " vs " + plain + ")");
            h.succeed();
        });
        ModGameTests.test("fire_armor_full_set_immune", h -> {
            h.assertValueEqual(damageTaken(h, 1, 4, h.getLevel().damageSources().inFire(), 10f), 0f, "set completo: imune a fogo");
            h.assertValueEqual(damageTaken(h, 4, 4, h.getLevel().damageSources().lava(), 10f), 0f, "set completo: imune a lava");
            h.succeed();
        });
        ModGameTests.test("fire_armor_ignores_other_damage", h -> {
            float plain = damageTaken(h, 1, 0, h.getLevel().damageSources().generic(), 4f);
            float fire = damageTaken(h, 4, 4, h.getLevel().damageSources().generic(), 4f);
            h.assertTrue(Math.abs(plain - fire) < 0.001f, "dano comum igual com ou sem fogo (" + fire + " vs " + plain + ")");
            h.succeed();
        });
    }

    /**
     * Zumbi (sem IA) vestindo armadura de aço de nióbio, as {@code fireCount} primeiras peças de fogo (mínimo 2 peças),
     * que recebe {@code amount} do dano dado. O jogador falso do GameTest não pode receber dano (sem conexão).
     */
    private static float damageTaken(GameTestHelper h, int x, int fireCount, DamageSource source, float amount) {
        Zombie p = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(x, 1, 2));
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        int pieces = Math.max(fireCount, 2);
        for (int i = 0; i < pieces; i++) {
            ItemStack stack = new ItemStack(items[i]);
            p.setItemSlot(slots[i], i < fireCount ? ElementTests.fire(stack) : stack);
        }
        float before = p.getHealth();
        p.hurtServer(h.getLevel(), source, amount);
        return before - p.getHealth();
    }

    private static ItemStack fire(Item item) {
        return ElementTests.fire(new ItemStack(item));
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
