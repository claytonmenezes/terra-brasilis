package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciHat;
import com.terrabrasilis.saci.SaciState;
import com.terrabrasilis.saci.SaciTargeting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import top.theillusivec4.curios.api.CuriosApi;

final class HatTests {
    private HatTests() {}

    static void register() {
        ModGameTests.test("hat_in_head_slot", h -> {
            var head = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "head"));
            h.assertTrue(new ItemStack(ModItems.SACI_HAT.get()).is(head), "gorro deveria estar em curios:head");
            h.succeed();
        });
        ModGameTests.test("hat_equippable_in_helmet_slot", h -> {
            var equippable = new ItemStack(ModItems.SACI_HAT.get()).get(DataComponents.EQUIPPABLE);
            h.assertTrue(equippable != null && equippable.slot() == EquipmentSlot.HEAD, "gorro deveria ir no slot de capacete");
            h.succeed();
        });
        ModGameTests.test("helmet_slot_wearer_is_not_target", h -> {
            ServerPlayer wearer = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(5, 1, 4));
            wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SACI_HAT.get()));
            h.assertTrue(SaciHat.isWearing(wearer), "gorro no slot de capacete conta como usando");
            h.assertFalse(SaciTargeting.isValidTarget(wearer), "com gorro no capacete não é alvo");
            h.succeed();
        });
        ModGameTests.test("wearer_is_not_target", h -> {
            ServerPlayer plain = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(3, 1, 4));
            h.assertTrue(SaciTargeting.isValidTarget(plain), "sem gorro é alvo");
            ServerPlayer wearer = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(5, 1, 4));
            equipHat(h, wearer);
            h.assertFalse(SaciTargeting.isValidTarget(wearer), "com gorro não é alvo");
            h.succeed();
        });
        ModGameTests.test("saci_ignores_wearer", 80, h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 5));
            equipHat(h, p);
            p.getInventory().setSelectedSlot(0);
            p.getInventory().setItem(5, new ItemStack(Items.DIRT, 16));
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.setTarget(p);
            h.runAfterDelay(60, () -> {
                h.assertValueEqual(p.getInventory().getItem(5).getCount(), 16, "inventário intacto");
                h.assertTrue(saci.getState() != SaciState.FLEE, "saci não deveria ter roubado");
                h.succeed();
            });
        });
    }

    /**
     * Equipa o gorro no slot Curios de cabeça. O jogador falso não "entra" no mundo, então os slots são inicializados
     * aqui (reset) como o join faria; chamar antes de qualquer outra consulta Curios a esse jogador.
     */
    static void equipHat(GameTestHelper h, ServerPlayer p) {
        var curios = CuriosApi.getCuriosInventory(p).orElseThrow(() -> new IllegalStateException("jogador sem inventário Curios"));
        curios.reset();
        curios.setEquippedCurio("head", 0, new ItemStack(ModItems.SACI_HAT.get()));
    }
}
