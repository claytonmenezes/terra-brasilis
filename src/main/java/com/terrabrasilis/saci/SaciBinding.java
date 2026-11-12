package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Liga o gorro a um Saci (componente {@code bound_saci}) e acha o jogador que o usa na cabeça. */
public final class SaciBinding {
    /** Raio (blocos) em que o gorro "sente" o Saci. */
    public static final int SEARCH_RADIUS = 32;

    private static final Set<ServerPlayer> EXTRA_PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());

    private SaciBinding() {}

    /** Somente para GameTests: jogadores falsos não conseguem entrar na lista do servidor; aqui eles passam a contar como donos. */
    public static void registerExtraPlayer(ServerPlayer player) {
        EXTRA_PLAYERS.add(player);
    }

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
        Optional<ServerPlayer> found = findOwner(server.getPlayerList().getPlayers(), saciId);
        return found.isPresent() ? found : findOwner(new ArrayList<>(EXTRA_PLAYERS), saciId);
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
