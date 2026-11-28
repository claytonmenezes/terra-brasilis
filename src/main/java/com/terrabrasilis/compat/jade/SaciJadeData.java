package com.terrabrasilis.compat.jade;

import com.terrabrasilis.saci.SaciEntity;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import com.terrabrasilis.saci.SaciBinding;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;

/** Dados do Saci que só o servidor sabe, enviados ao balão do Jade (sem a API do Jade — testável por GameTest). */
public final class SaciJadeData {
    /** Nome do dono, só se ele está no jogo. */
    public static final String OWNER = "Owner";
    /** O Saci é servo de alguém (mesmo que o dono esteja fora do jogo). */
    public static final String OWNER_KNOWN = "OwnerKnown";
    /** Comando atual do servo, nome do enum em minúsculas. */
    public static final String COMMAND = "Command";
    /** Item roubado (só se tiver). */
    public static final String STOLEN = "Stolen";

    private SaciJadeData() {}

    public static void write(CompoundTag tag, SaciEntity saci, ServerLevel level) {
        if (saci.isServant()) {
            // o dono é o último a usar o gorro ligado (lastOwner), mesmo que agora esteja sem ele na cabeça
            UUID ownerId = saci.servant().lastOwner();
            if (ownerId != null) {
                tag.putBoolean(OWNER_KNOWN, true);
                SaciBinding.onlinePlayer(level.getServer(), ownerId)
                        .ifPresent(owner -> tag.putString(OWNER, owner.getName().getString()));
            }
            tag.putString(COMMAND, saci.servant().command().name().toLowerCase(Locale.ROOT));
        }
        ItemStack stolen = saci.getStolenItem();
        if (!stolen.isEmpty()) {
            tag.store(STOLEN, ItemStack.CODEC, level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stolen);
        }
    }
}
