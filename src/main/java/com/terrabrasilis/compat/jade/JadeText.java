package com.terrabrasilis.compat.jade;

import com.terrabrasilis.iara.IaraState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Texto dos balões do Jade (funções puras, sem a API do Jade — testáveis por GameTest). */
public final class JadeText {
    private static final String P = "jade.terrabrasilis.";

    private JadeText() {}

    /** Iara: o que ela está fazendo (sentada: cantando ou penteando). */
    public static Component iaraState(IaraState state, boolean singing) {
        String key = switch (state) {
            case SEATED -> singing ? "singing" : "combing";
            case FIGHTING -> "fighting";
            case GRABBING -> "grabbing";
            case RETURNING -> "returning";
            case LEAVING -> "leaving";
        };
        return Component.translatable(P + "iara." + key);
    }

    /** Iara: o encantamento de quem olha, em %; nulo sem encantamento. */
    public static @Nullable Component iaraCharm(float charm) {
        if (charm <= 0f) return null;
        return Component.translatable(P + "iara.charm", Math.round(charm * 100f));
    }

    /** Boitatá: "Voltando para a terra" quando está indo embora; nulo senão. */
    public static @Nullable Component boitataLeaving(boolean leaving) {
        return leaving ? Component.translatable(P + "boitata.leaving") : null;
    }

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
