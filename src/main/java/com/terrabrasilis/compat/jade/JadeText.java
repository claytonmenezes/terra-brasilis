package com.terrabrasilis.compat.jade;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Texto dos balões do Jade (funções puras, sem a API do Jade — testáveis por GameTest). */
public final class JadeText {
    private static final String P = "jade.terrabrasilis.";

    private JadeText() {}

    /** Saci: dono (ou "fora do jogo"), comando e item roubado, a partir de {@link SaciJadeData}. */
    public static List<Component> saciLines(CompoundTag tag, HolderLookup.Provider registries) {
        List<Component> lines = new ArrayList<>();
        tag.getString(SaciJadeData.OWNER).ifPresentOrElse(
                name -> lines.add(Component.translatable(P + "saci.owner", name)),
                () -> {
                    if (tag.getBooleanOr(SaciJadeData.OWNER_KNOWN, false)) lines.add(Component.translatable(P + "saci.owner_offline"));
                });
        tag.getString(SaciJadeData.COMMAND).ifPresent(command ->
                lines.add(Component.translatable(P + "saci.command", Component.translatable("saci.command.terrabrasilis." + command))));
        tag.read(SaciJadeData.STOLEN, ItemStack.CODEC, registries.createSerializationContext(NbtOps.INSTANCE))
                .filter(stack -> !stack.isEmpty())
                .ifPresent(stack -> lines.add(Component.translatable(P + "saci.stolen", stack.getCount(), stack.getHoverName())));
        return lines;
    }
}
