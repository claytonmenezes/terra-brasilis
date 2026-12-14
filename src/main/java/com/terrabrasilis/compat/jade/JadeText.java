package com.terrabrasilis.compat.jade;

import com.terrabrasilis.curupira.CurupiraState;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.elemento.LavaCrustBlock;
import com.terrabrasilis.iara.IaraState;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.LivingEntity;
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

    /**
     * Curupira: o que ele está fazendo (desconfiado mostra a barra de ira de quem olha, em %) e se aceita oferenda hoje
     * (só enquanto não está lutando nem indo embora).
     */
    public static List<Component> curupiraLines(CurupiraState state, float wrathOfViewer, boolean offeredToday) {
        List<Component> lines = new ArrayList<>();
        switch (state) {
            case HIDDEN, WARY -> lines.add(wrathOfViewer > 0f
                    ? Component.translatable(P + "curupira.wary", Math.round(wrathOfViewer * 100f))
                    : Component.translatable(P + "curupira.watching"));
            case FIGHTING -> lines.add(Component.translatable(P + "curupira.fighting"));
            case LEAVING -> lines.add(Component.translatable(P + "curupira.leaving"));
        }
        if (state == CurupiraState.WARY || state == CurupiraState.HIDDEN) {
            lines.add(Component.translatable(P + (offeredToday ? "curupira.offered_today" : "curupira.accepts_offering")));
        }
        return lines;
    }

    /** Cuca: dormindo (e como acordá-la) ou a fase da luta; cantando, o aviso de se esconder. */
    public static List<Component> cucaLines(com.terrabrasilis.cuca.CucaState state, com.terrabrasilis.elemento.Element phase, boolean singing) {
        List<Component> lines = new ArrayList<>();
        switch (state) {
            case SLEEPING -> lines.add(Component.translatable(P + "cuca.sleeping"));
            case FIGHTING -> {
                lines.add(Component.translatable(P + "cuca.phase." + phase.getSerializedName()));
                if (singing) lines.add(Component.translatable(P + "cuca.singing"));
            }
            case DEFEATED -> { }
        }
        return lines;
    }

    /** Matinta: o que ela está fazendo; lutando, avisa do preparo do assobio (a hora de bater nela). */
    public static List<Component> matintaLines(com.terrabrasilis.matinta.MatintaState state, boolean windingUp) {
        List<Component> lines = new ArrayList<>();
        switch (state) {
            case PERCHED -> lines.add(Component.translatable(P + "matinta.perched"));
            case COLLECTING -> lines.add(Component.translatable(P + "matinta.collecting"));
            case FIGHTING -> {
                lines.add(Component.translatable(P + "matinta.fighting"));
                if (windingUp) lines.add(Component.translatable(P + "matinta.winding_up"));
            }
            case LEAVING -> lines.add(Component.translatable(P + "matinta.leaving"));
        }
        return lines;
    }

    /** Pegada do Curupira: ensina a lenda. */
    public static Component footprint() {
        return Component.translatable(P + "footprint");
    }

    /** Crosta de Lava: estágio (idade + 1) de 4; no último, o aviso de que vai virar lava. */
    public static List<Component> crustLines(int age) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(P + "crust.stage", age + 1));
        if (age >= LavaCrustBlock.MAX_AGE) lines.add(Component.translatable(P + "crust.melting"));
        return lines;
    }

    /** Armadura infusionada: uma linha por elemento vestido ("Fogo 2/4", "Água 4/4 (set completo)"). */
    public static List<Component> armorLines(LivingEntity entity) {
        List<Component> lines = new ArrayList<>();
        if (com.terrabrasilis.suprema.SupremePowers.hasFullSet(entity)) {
            lines.add(Component.translatable(P + "armor.supreme").withStyle(ChatFormatting.LIGHT_PURPLE));
            return lines;
        }
        for (Element element : Element.values()) {
            int pieces = Elements.countWorn(entity, element);
            if (pieces <= 0) continue;
            Component name = Component.translatable(P + "element." + element.getSerializedName())
                    .withStyle(switch (element) {
                        case FIRE -> ChatFormatting.GOLD;
                        case WATER -> ChatFormatting.AQUA;
                        case MATA -> ChatFormatting.GREEN;
                        case AIR -> ChatFormatting.AQUA;
                    });
            lines.add(pieces >= 4 ? Component.translatable(P + "armor.full", name)
                    : Component.translatable(P + "armor.pieces", name, pieces));
        }
        return lines;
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
