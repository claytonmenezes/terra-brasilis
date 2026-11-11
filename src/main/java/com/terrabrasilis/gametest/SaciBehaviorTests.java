package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import com.terrabrasilis.saci.SaciTargeting;
import com.terrabrasilis.saci.StealLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;

final class SaciBehaviorTests {
    private static final BlockPos PLAYER_POS = new BlockPos(4, 1, 5);

    private SaciBehaviorTests() {}

    static void register() {
        ModGameTests.test("steal_never_takes_selected", h -> {
            Player p = h.makeMockPlayer(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(0);
            p.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 5));
            h.assertTrue(StealLogic.pickSlot(p.getInventory(), RandomSource.create(1)).isEmpty(), "não deveria escolher o slot da mão");
            h.succeed();
        });
        ModGameTests.test("steal_never_takes_armor_or_offhand", h -> {
            Player p = h.makeMockPlayer(GameType.SURVIVAL);
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            h.assertTrue(StealLogic.pickSlot(p.getInventory(), RandomSource.create(1)).isEmpty(), "armadura e mão secundária são intocáveis");
            h.succeed();
        });
        ModGameTests.test("steal_takes_whole_stack", h -> {
            Player p = h.makeMockPlayer(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(0);
            p.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 64));
            ItemStack stolen = StealLogic.steal(p, RandomSource.create(1));
            h.assertTrue(stolen.is(Items.COBBLESTONE) && stolen.getCount() == 64, "deveria roubar o stack inteiro, roubou " + stolen);
            h.assertTrue(p.getInventory().getItem(9).isEmpty(), "slot 9 deveria ficar vazio");
            h.succeed();
        });
        ModGameTests.test("saci_ignores_creative", h -> {
            h.assertFalse(SaciTargeting.isValidTarget(h.makeMockPlayer(GameType.CREATIVE)), "criativo não é alvo");
            h.assertFalse(SaciTargeting.isValidTarget(h.makeMockPlayer(GameType.SPECTATOR)), "espectador não é alvo");
            h.assertTrue(SaciTargeting.isValidTarget(h.makeMockPlayer(GameType.SURVIVAL)), "sobrevivência é alvo");
            h.succeed();
        });
        ModGameTests.test("saci_steals_and_flees", 120, h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, PLAYER_POS);
            p.getInventory().setSelectedSlot(0);
            p.getInventory().setItem(5, new ItemStack(Items.DIRT, 16));
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 3));
            saci.setTarget(p);
            h.succeedWhen(() -> {
                h.assertValueEqual(saci.getState(), SaciState.FLEE, "estado");
                h.assertTrue(saci.getStolenItem().is(Items.DIRT) && saci.getStolenItem().getCount() == 16, "item roubado");
                h.assertFalse(p.getInventory().contains(new ItemStack(Items.DIRT)), "jogador ainda tem a terra");
            });
        });
        ModGameTests.test("saci_laughs_when_nothing_stealable", 120, h -> {
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, PLAYER_POS);
            p.getInventory().setSelectedSlot(0);
            p.getInventory().setItem(0, new ItemStack(Items.DIRT, 16));
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 3));
            saci.setTarget(p);
            h.succeedWhen(() -> {
                h.assertValueEqual(saci.getState(), SaciState.VANISH, "estado");
                h.assertTrue(saci.getStolenItem().isEmpty(), "não deveria ter roubado nada");
                h.assertValueEqual(p.getInventory().getItem(0).getCount(), 16, "item da mão intacto");
            });
        });
        ModGameTests.test("saci_vanishes_with_item", SaciEntity.FLEE_TICKS + SaciEntity.VANISH_TICKS + 60, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            saci.setState(SaciState.FLEE);
            h.runAfterDelay(SaciEntity.FLEE_TICKS + SaciEntity.VANISH_TICKS + 5, () -> {
                h.assertFalse(saci.isAlive(), "saci deveria ter sumido");
                h.assertTrue(itemEntities(h, Items.DIRT) == 0, "item deveria ter sumido junto");
                h.succeed();
            });
        });
        ModGameTests.test("saci_drops_on_player_kill", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            Player killer = h.makeMockPlayer(GameType.SURVIVAL);
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(killer), 100f);
            assertLoot(h);
        });
        ModGameTests.test("saci_drops_on_non_player_death", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 100f);
            assertLoot(h);
        });
        ModGameTests.test("saci_stolen_item_survives_save_load", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            saci.setState(SaciState.FLEE);
            var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
            saci.saveWithoutId(out);
            SaciEntity copy = new SaciEntity(ModEntities.SACI.get(), h.getLevel());
            copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
            h.assertTrue(copy.getStolenItem().is(Items.DIRT) && copy.getStolenItem().getCount() == 16, "item roubado após recarregar");
            h.assertValueEqual(copy.getState(), SaciState.FLEE, "estado após recarregar");
            h.succeed();
        });
        ModGameTests.test("saci_flees_when_hurt_before_steal", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 1f);
            h.assertValueEqual(saci.getState(), SaciState.FLEE, "estado após apanhar");
            h.assertTrue(saci.getStolenItem().isEmpty(), "não deveria ter item");
            h.succeed();
        });
    }

    private static void assertLoot(GameTestHelper h) {
        h.succeedWhen(() -> {
            h.assertValueEqual(itemEntities(h, Items.DIRT), 16, "terra devolvida");
            h.assertValueEqual(itemEntities(h, ModItems.SACI_HAT.get()), 1, "gorro dropado");
        });
    }

    static int itemEntities(GameTestHelper h, Item item) {
        AABB box = new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(8, 8, 8);
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, box).stream()
                .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }
}
