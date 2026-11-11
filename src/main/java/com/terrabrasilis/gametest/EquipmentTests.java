package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;

final class EquipmentTests {
    private EquipmentTests() {}

    static void register() {
        ModGameTests.test("sword_damage_is_6_5", h -> {
            double dmg = total(stack(ModItems.NIOBIUM_STEEL_SWORD), Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, 1.0);
            h.assertTrue(Math.abs(dmg - 6.5) < 1e-6, "dano da espada deveria ser 6.5, é " + dmg);
            h.succeed();
        });
        ModGameTests.test("tool_durability_is_750", h -> {
            for (var tool : List.of(ModItems.NIOBIUM_STEEL_SWORD, ModItems.NIOBIUM_STEEL_AXE, ModItems.NIOBIUM_STEEL_PICKAXE,
                    ModItems.NIOBIUM_STEEL_SHOVEL, ModItems.NIOBIUM_STEEL_HOE)) {
                h.assertValueEqual(stack(tool).getMaxDamage(), 750, "durabilidade de " + tool.getId());
            }
            h.succeed();
        });
        ModGameTests.test("pickaxe_cannot_mine_obsidian", h -> {
            ItemStack pick = stack(ModItems.NIOBIUM_STEEL_PICKAXE);
            h.assertFalse(pick.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), "não deveria minerar obsidiana");
            h.assertTrue(pick.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()), "deveria minerar diamante");
            h.succeed();
        });
        ModGameTests.test("armor_totals_17", h -> {
            int[] expected = {2, 7, 6, 2};
            var pieces = List.of(ModItems.NIOBIUM_STEEL_HELMET, ModItems.NIOBIUM_STEEL_CHESTPLATE,
                    ModItems.NIOBIUM_STEEL_LEGGINGS, ModItems.NIOBIUM_STEEL_BOOTS);
            var slots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
            double sum = 0;
            for (int i = 0; i < 4; i++) {
                ItemStack s = stack(pieces.get(i));
                double armor = total(s, Attributes.ARMOR, slots.get(i), 0);
                double toughness = total(s, Attributes.ARMOR_TOUGHNESS, slots.get(i), 0);
                h.assertValueEqual((int) armor, expected[i], "armadura de " + pieces.get(i).getId());
                h.assertTrue(Math.abs(toughness - 1.0) < 1e-6, "toughness de " + pieces.get(i).getId() + " = " + toughness);
                sum += armor;
            }
            h.assertValueEqual((int) sum, 17, "armadura total do set");
            h.succeed();
        });
        ModGameTests.test("armor_durability", h -> {
            h.assertValueEqual(stack(ModItems.NIOBIUM_STEEL_HELMET).getMaxDamage(), 11 * 24, "capacete");
            h.assertValueEqual(stack(ModItems.NIOBIUM_STEEL_CHESTPLATE).getMaxDamage(), 16 * 24, "peitoral");
            h.assertValueEqual(stack(ModItems.NIOBIUM_STEEL_LEGGINGS).getMaxDamage(), 15 * 24, "calças");
            h.assertValueEqual(stack(ModItems.NIOBIUM_STEEL_BOOTS).getMaxDamage(), 13 * 24, "botas");
            h.succeed();
        });
        ModGameTests.test("all_tagged_upgradeable", h -> {
            for (var item : ModItems.NIOBIUM_STEEL_EQUIPMENT) {
                h.assertTrue(stack(item).is(ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL), item.getId() + " sem tag upgradeable");
            }
            h.succeed();
        });
        ModGameTests.test("repairs_with_steel_ingot", h -> {
            ItemStack ingot = stack(ModItems.NIOBIUM_STEEL_INGOT);
            h.assertTrue(stack(ModItems.NIOBIUM_STEEL_SWORD).isValidRepairItem(ingot), "espada repara com lingote de aço");
            h.assertTrue(stack(ModItems.NIOBIUM_STEEL_HELMET).isValidRepairItem(ingot), "capacete repara com lingote de aço");
            h.succeed();
        });
    }

    static ItemStack stack(DeferredItem<? extends Item> item) {
        return new ItemStack(item.get());
    }

    /** Valor final do atributo: base + soma dos modificadores ADD_VALUE do item no slot. */
    static double total(ItemStack stack, Holder<Attribute> attribute, EquipmentSlot slot, double base) {
        double[] sum = {base};
        stack.forEachModifier(slot, (attr, mod) -> {
            if (attr.value() == attribute.value() && mod.operation() == AttributeModifier.Operation.ADD_VALUE) {
                sum[0] += mod.amount();
            }
        });
        return sum[0];
    }
}
