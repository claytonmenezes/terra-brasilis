package com.terrabrasilis.gametest;

import com.terrabrasilis.niobio.MacheteAreaBreaker;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

final class MacheteTests {
    private static final BlockPos CENTER = new BlockPos(3, 3, 3);

    private MacheteTests() {}

    static void register() {
        ModGameTests.test("machete_stats", h -> {
            ItemStack m = new ItemStack(ModItems.NIOBIUM_STEEL_MACHETE.get());
            double dmg = EquipmentTests.total(m, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, 1.0);
            double spd = EquipmentTests.total(m, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND, 4.0);
            h.assertTrue(Math.abs(dmg - 5.5) < 1e-6, "dano do facão deveria ser 5.5, é " + dmg);
            h.assertTrue(Math.abs(spd - 2.0) < 1e-6, "velocidade do facão deveria ser 2.0, é " + spd);
            h.assertTrue(m.is(com.terrabrasilis.registry.ModTags.Items.UPGRADEABLE_NIOBIUM_STEEL), "facão sem tag upgradeable");
            h.succeed();
        });
        ModGameTests.test("machete_breaks_leaves_area", h -> {
            fillCube(h, Blocks.OAK_LEAVES);
            ServerPlayer p = holder(h, new ItemStack(ModItems.NIOBIUM_STEEL_MACHETE.get()), false);
            p.gameMode.destroyBlock(h.absolutePos(CENTER));
            h.assertValueEqual(countInCube(h, Blocks.OAK_LEAVES), 0, "folhas restantes no cubo 3x3x3");
            h.assertValueEqual(p.getMainHandItem().getDamageValue(), 27, "durabilidade gasta (1 centro + 26 extras)");
            h.succeed();
        });
        ModGameTests.test("machete_ignores_non_tag_blocks", h -> {
            fillCube(h, Blocks.STONE);
            h.setBlock(CENTER, Blocks.OAK_LEAVES);
            ServerPlayer p = holder(h, new ItemStack(ModItems.NIOBIUM_STEEL_MACHETE.get()), false);
            int extra = MacheteAreaBreaker.breakAround(h.getLevel(), h.absolutePos(CENTER), p, p.getMainHandItem());
            h.assertValueEqual(extra, 0, "blocos extras quebrados");
            h.assertValueEqual(countInCube(h, Blocks.STONE), 26, "pedras intactas");
            h.succeed();
        });
        ModGameTests.test("machete_shift_breaks_one", h -> {
            fillCube(h, Blocks.OAK_LEAVES);
            ServerPlayer p = holder(h, new ItemStack(ModItems.NIOBIUM_STEEL_MACHETE.get()), true);
            p.gameMode.destroyBlock(h.absolutePos(CENTER));
            h.assertValueEqual(countInCube(h, Blocks.OAK_LEAVES), 26, "agachado só quebra o centro");
            h.succeed();
        });
        ModGameTests.test("machete_stops_when_tool_breaks", h -> {
            fillCube(h, Blocks.OAK_LEAVES);
            ItemStack m = new ItemStack(ModItems.NIOBIUM_STEEL_MACHETE.get());
            m.setDamageValue(m.getMaxDamage() - 3);
            ServerPlayer p = holder(h, m, false);
            p.gameMode.destroyBlock(h.absolutePos(CENTER));
            int broken = 27 - countInCube(h, Blocks.OAK_LEAVES);
            h.assertTrue(broken <= 3 && broken >= 1, "deveria quebrar no máximo 3 blocos, quebrou " + broken);
            h.assertTrue(p.getMainHandItem().isEmpty(), "facão deveria ter quebrado");
            h.succeed();
        });
    }

    private static ServerPlayer holder(GameTestHelper h, ItemStack machete, boolean shift) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 1));
        p.setItemInHand(InteractionHand.MAIN_HAND, machete);
        p.setShiftKeyDown(shift);
        return p;
    }

    private static void fillCube(GameTestHelper h, Block block) {
        BlockPos.betweenClosed(CENTER.offset(-1, -1, -1), CENTER.offset(1, 1, 1)).forEach(pos -> h.setBlock(pos, block));
    }

    private static int countInCube(GameTestHelper h, Block block) {
        int n = 0;
        for (BlockPos pos : BlockPos.betweenClosed(CENTER.offset(-1, -1, -1), CENTER.offset(1, 1, 1))) {
            if (h.getBlockState(pos).is(block)) n++;
        }
        return n;
    }
}
