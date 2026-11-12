package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModDataComponents;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Liga o gorro a um Saci (componente {@code bound_saci}) e acha o jogador que o usa na cabeça. */
public final class SaciBinding {
    /** Raio (blocos) em que o gorro "sente" o Saci. */
    public static final int SEARCH_RADIUS = 32;

    private SaciBinding() {}

    public static Optional<UUID> boundSaci(ItemStack hat) {
        return Optional.ofNullable(hat.get(ModDataComponents.BOUND_SACI.get()));
    }

    public static void bind(ItemStack hat, UUID saciId) {
        hat.set(ModDataComponents.BOUND_SACI.get(), saciId);
    }

    public static void unbind(ItemStack hat) {
        hat.remove(ModDataComponents.BOUND_SACI.get());
    }

    /** Jogador online (qualquer dimensão) cujo gorro na cabeça está ligado a {@code saciId}. */
    public static Optional<ServerPlayer> findOwner(MinecraftServer server, UUID saciId) {
        return findOwner(server.getPlayerList().getPlayers(), saciId);
    }

    /** Como {@link #findOwner(MinecraftServer, UUID)}, sobre uma lista de jogadores dada. */
    public static Optional<ServerPlayer> findOwner(Iterable<ServerPlayer> players, UUID saciId) {
        for (ServerPlayer player : players) {
            if (boundSaci(SaciHat.wornHat(player)).filter(saciId::equals).isPresent()) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }
}
