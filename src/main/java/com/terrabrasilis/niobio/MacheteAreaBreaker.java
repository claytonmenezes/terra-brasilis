package com.terrabrasilis.niobio;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** Facão: ao quebrar vegetação, corta também a vegetação num cubo 3×3×3 ao redor. */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class MacheteAreaBreaker {
    private MacheteAreaBreaker() {}

    @SubscribeEvent
    static void onBreak(BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        ItemStack tool = player.getMainHandItem();
        if (!tool.is(ModItems.NIOBIUM_STEEL_MACHETE.get()) || player.isShiftKeyDown()) return;
        if (!event.getState().is(ModTags.Blocks.MACHETE_CUTTABLE)) return;
        breakAround(level, event.getPos(), player, tool);
    }

    /**
     * Quebra os blocos de {@code terrabrasilis:machete_cuttable} no cubo 3×3×3 ao redor de {@code origin} (exceto a origem),
     * gastando 1 de durabilidade por bloco extra. Guarda 1 de durabilidade para o bloco central (quebrado pelo vanilla).
     * @return quantos blocos extras foram quebrados
     */
    public static int breakAround(ServerLevel level, BlockPos origin, ServerPlayer player, ItemStack machete) {
        int budget = machete.isDamageableItem() ? machete.getMaxDamage() - machete.getDamageValue() - 1 : Integer.MAX_VALUE;
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
            if (broken >= budget) break;
            if (pos.equals(origin) || !level.getBlockState(pos).is(ModTags.Blocks.MACHETE_CUTTABLE)) continue;
            if (level.destroyBlock(pos.immutable(), true, player)) {
                broken++;
                machete.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
        }
        return broken;
    }
}
