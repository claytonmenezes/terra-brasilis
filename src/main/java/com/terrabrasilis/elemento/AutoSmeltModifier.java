package com.terrabrasilis.elemento;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.terrabrasilis.registry.ModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Ferramentas de fogo fundem os drops: cada item com receita de fornalha vira o resultado dela
 * (minério de ferro → lingote, areia → vidro, tronco → carvão vegetal). Toque Suave desliga a fundição.
 */
public class AutoSmeltModifier extends LootModifier {
    public static final MapCodec<AutoSmeltModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, AutoSmeltModifier::new));

    public AutoSmeltModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getOptional(LootContextParams.TOOL) instanceof ItemStack tool) || !isFireTool(tool) || hasSilkTouch(tool)) {
            return loot;
        }
        ServerLevel level = context.getLevel();
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>(loot.size());
        for (ItemStack drop : loot) {
            SingleRecipeInput input = new SingleRecipeInput(drop);
            ItemStack smelted = level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
            out.add(smelted.isEmpty() ? drop : smelted.copyWithCount(smelted.getCount() * drop.getCount()));
        }
        return out;
    }

    static boolean isFireTool(ItemStack tool) {
        List<Item> tools = List.of(ModItems.NIOBIUM_STEEL_PICKAXE.get(), ModItems.NIOBIUM_STEEL_SHOVEL.get(),
                ModItems.NIOBIUM_STEEL_AXE.get(), ModItems.NIOBIUM_STEEL_HOE.get(), ModItems.NIOBIUM_STEEL_MACHETE.get());
        return Elements.is(tool, Element.FIRE) && tools.contains(tool.getItem());
    }

    private static boolean hasSilkTouch(ItemStack tool) {
        return tool.getEnchantments().keySet().stream().anyMatch(e -> e.is(Enchantments.SILK_TOUCH));
    }

    @Override
    public MapCodec<? extends AutoSmeltModifier> codec() {
        return CODEC;
    }
}
