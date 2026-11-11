package com.terrabrasilis.saci;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.OptionalInt;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Regras do roubo: um stack inteiro de um slot aleatório do inventário principal, nunca o da mão. */
public final class StealLogic {
    private StealLogic() {}

    /**
     * Slots elegíveis: 0..{@link Inventory#INVENTORY_SIZE}-1 (inventário principal + hotbar), não vazios, exceto o
     * slot selecionado. Armadura, mão secundária e slots Curios ficam fora por construção.
     */
    public static OptionalInt pickSlot(Inventory inv, RandomSource rng) {
        IntArrayList eligible = new IntArrayList();
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (i != inv.getSelectedSlot() && !inv.getItem(i).isEmpty()) eligible.add(i);
        }
        return eligible.isEmpty() ? OptionalInt.empty() : OptionalInt.of(eligible.getInt(rng.nextInt(eligible.size())));
    }

    /** Remove e retorna o stack inteiro de um slot elegível, ou {@link ItemStack#EMPTY} se não houver. */
    public static ItemStack steal(Player player, RandomSource rng) {
        Inventory inv = player.getInventory();
        OptionalInt slot = pickSlot(inv, rng);
        if (slot.isEmpty()) return ItemStack.EMPTY;
        return inv.removeItem(slot.getAsInt(), inv.getItem(slot.getAsInt()).getCount());
    }
}
