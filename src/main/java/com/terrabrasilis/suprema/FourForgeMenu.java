package com.terrabrasilis.suprema;

import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Tela da Forja dos Quatro: entradas 0–3 (fogo, água, mata, ar), 4 (catalisador), saída 5, inventário 6–41.
 * A saída é só uma prévia até ser retirada; retirar consome uma unidade de cada entrada.
 */
public class FourForgeMenu extends AbstractContainerMenu {
    /** Posição (x, y) de cada entrada e da saída na tela de 176×166. */
    public static final int[][] SLOT_POS = {{26, 17}, {62, 17}, {26, 53}, {62, 53}, {44, 35}, {134, 35}};
    private static final int INV_START = 6, INV_END = 42;

    private final ContainerLevelAccess access;
    private final ResultContainer result = new ResultContainer();
    private final SimpleContainer input = new SimpleContainer(5) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };

    public FourForgeMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public FourForgeMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.FOUR_FORGE.get(), id);
        this.access = access;
        for (int i = 0; i < 5; i++) {
            final int slot = i;
            addSlot(new Slot(input, i, SLOT_POS[i][0], SLOT_POS[i][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return FourForge.accepts(slot, stack);
                }
            });
        }
        addSlot(new Slot(result, 0, SLOT_POS[5][0], SLOT_POS[5][1]) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                for (int i = 0; i < 5; i++) input.removeItem(i, 1);
                access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1f, 0.8f));
                super.onTake(player, stack);
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == input) {
            List<ItemStack> four = new ArrayList<>(4);
            for (int i = 0; i < 4; i++) four.add(input.getItem(i));
            result.setItem(0, FourForge.result(four, input.getItem(FourForge.CATALYST_SLOT)));
            broadcastChanges();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index == FourForge.RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, before);
        } else if (index < FourForge.RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, false)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            for (int i = 0; i < 5 && !moved; i++) {
                if (FourForge.accepts(i, stack)) moved = moveItemStackTo(stack, i, i + 1, false);
            }
            if (!moved) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, input));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.FOUR_FORGE.get());
    }
}
