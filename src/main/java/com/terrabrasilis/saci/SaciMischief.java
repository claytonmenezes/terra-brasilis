package com.terrabrasilis.saci;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Travessuras inofensivas do Saci com o dono: troca de itens da hotbar, tocha apagada, ou só uma risada. */
public final class SaciMischief {
    /** Ticks entre travessuras (um dia de jogo). */
    public static final int INTERVAL = 24000;
    /** Distância máxima do dono e da tocha. */
    public static final int RANGE = 8;

    private SaciMischief() {}

    /** Troca dois slots da hotbar (0-8), ao menos um não vazio. Falso se a hotbar está vazia. */
    public static boolean swapHotbar(Player player, RandomSource random) {
        Inventory inv = player.getInventory();
        List<Integer> filled = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (!inv.getItem(i).isEmpty()) filled.add(i);
        if (filled.isEmpty()) return false;
        int a = filled.get(random.nextInt(filled.size()));
        int b = random.nextInt(8);
        if (b >= a) b++;
        ItemStack first = inv.getItem(a);
        ItemStack second = inv.getItem(b);
        inv.setItem(a, second);
        inv.setItem(b, first);
        return true;
    }

    /** Apaga (quebra, dropando o item) uma tocha a até {@link #RANGE} blocos de {@code center}. */
    public static boolean snuffTorch(ServerLevel level, BlockPos center, RandomSource random) {
        List<BlockPos> torches = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -RANGE, -RANGE), center.offset(RANGE, RANGE, RANGE))) {
            if (pos.distSqr(center) > RANGE * RANGE) continue;
            if (isTorch(level.getBlockState(pos))) torches.add(pos.immutable());
        }
        if (torches.isEmpty()) return false;
        return level.destroyBlock(torches.get(random.nextInt(torches.size())), true);
    }

    private static boolean isTorch(BlockState state) {
        return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH)
                || state.is(Blocks.COPPER_TORCH) || state.is(Blocks.COPPER_WALL_TORCH);
    }
}
