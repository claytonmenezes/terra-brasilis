package com.terrabrasilis.suprema;

import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.registry.ModItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * A regra da Forja dos Quatro: as quatro versões elementais da mesma peça de Aço de Nióbio mais um Coração dos Quatro
 * viram a peça suprema. Função pura, sem mundo: o menu só a consulta.
 */
public final class FourForge {
    /** O elemento de cada entrada (0–3). A entrada 4 é o catalisador e a 5 é a saída. */
    public static final List<Element> ORDER = List.of(Element.FIRE, Element.WATER, Element.MATA, Element.AIR);
    public static final int CATALYST_SLOT = 4;
    public static final int RESULT_SLOT = 5;

    private FourForge() {}

    /** Elmo 0, peitoral 1, calças 2, botas 3; -1 se não é uma peça de armadura de Aço de Nióbio. */
    public static int pieceIndex(ItemStack stack) {
        for (int i = 0; i < ModItems.NIOBIUM_STEEL_ARMOR.size(); i++) {
            if (stack.is(ModItems.NIOBIUM_STEEL_ARMOR.get(i).get())) return i;
        }
        return -1;
    }

    /** A entrada {@code slot} aceita este item? (peça infundida do elemento da entrada, ou o catalisador) */
    public static boolean accepts(int slot, ItemStack stack) {
        if (slot == CATALYST_SLOT) return stack.is(ModItems.HEART_OF_THE_FOUR.get());
        if (slot < 0 || slot >= ORDER.size()) return false;
        return pieceIndex(stack) >= 0 && Elements.is(stack, ORDER.get(slot));
    }

    /**
     * A peça suprema que estas entradas formam, ou vazio. {@code four} segue {@link #ORDER}; as quatro têm de ser o
     * mesmo tipo de peça. Herda o maior nível de cada encantamento; desgaste e nomes se perdem.
     */
    public static ItemStack result(List<ItemStack> four, ItemStack catalyst) {
        if (four.size() != ORDER.size() || !accepts(CATALYST_SLOT, catalyst)) return ItemStack.EMPTY;
        int piece = -1;
        for (int i = 0; i < four.size(); i++) {
            if (!accepts(i, four.get(i))) return ItemStack.EMPTY;
            int index = pieceIndex(four.get(i));
            if (piece >= 0 && index != piece) return ItemStack.EMPTY;
            piece = index;
        }
        ItemStack out = new ItemStack(ModItems.SUPREME_ARMOR.get(piece).get());
        EnchantmentHelper.setEnchantments(out, mergeEnchantments(four));
        return out;
    }

    /** O maior nível de cada encantamento entre as peças. */
    public static ItemEnchantments mergeEnchantments(List<ItemStack> stacks) {
        ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (ItemStack stack : stacks) {
            ItemEnchantments own = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            for (var enchantment : own.keySet()) merged.upgrade(enchantment, own.getLevel(enchantment));
        }
        return merged.toImmutable();
    }
}
