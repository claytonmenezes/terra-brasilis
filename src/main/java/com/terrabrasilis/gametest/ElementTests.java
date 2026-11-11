package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

final class ElementTests {
    private ElementTests() {}

    static void register() {
        ModGameTests.test("element_component_roundtrip", h -> {
            ItemStack stack = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            stack.set(ModDataComponents.ELEMENT.get(), Element.FIRE);
            h.assertTrue(Elements.is(stack, Element.FIRE), "espada marcada deveria ser de fogo");
            h.assertTrue(Elements.get(new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get())) == null, "espada sem marca não tem elemento");
            h.succeed();
        });
        ModGameTests.test("element_counts_worn_armor", h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            p.setItemSlot(EquipmentSlot.HEAD, fire(new ItemStack(ModItems.NIOBIUM_STEEL_HELMET.get())));
            p.setItemSlot(EquipmentSlot.CHEST, fire(new ItemStack(ModItems.NIOBIUM_STEEL_CHESTPLATE.get())));
            p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.NIOBIUM_STEEL_LEGGINGS.get()));
            h.assertValueEqual(Elements.countWorn(p, Element.FIRE), 2, "peças de fogo vestidas");
            h.succeed();
        });
    }

    static ItemStack fire(ItemStack stack) {
        stack.set(ModDataComponents.ELEMENT.get(), Element.FIRE);
        return stack;
    }
}
