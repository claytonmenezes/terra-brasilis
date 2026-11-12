package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.terrabrasilis.registry.ModItems;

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

    /** O jogador está online (lista do servidor ou jogador extra de teste)? */
    public static boolean isOnline(MinecraftServer server, UUID playerId) {
        if (server.getPlayerList().getPlayer(playerId) != null) return true;
        for (ServerPlayer p : new ArrayList<>(EXTRA_PLAYERS)) {
            if (!p.isRemoved() && p.getUUID().equals(playerId)) return true;
        }
        return false;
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

    /** Onde o gorro ligado está, quando não está na cabeça de ninguém. */
    public sealed interface HatLocation {
        record InPlayer(ServerPlayer player) implements HatLocation {}

        record OnGround(ItemEntity item) implements HatLocation {}

        record InContainer(BlockPos pos) implements HatLocation {}
    }

    /** É o gorro ligado a {@code saciId}? */
    public static boolean isBoundHat(ItemStack stack, UUID saciId) {
        return stack.is(ModItems.SACI_HAT.get()) && boundSaci(stack).filter(saciId::equals).isPresent();
    }

    /**
     * Slots Curios que não são a cabeça não são varridos: o gorro só é marcado como {@code curios:head}.
     * Procura (raio {@link #SEARCH_RADIUS}) o gorro ligado a {@code saciId} fora da cabeça: jogadores
     * (inventário/mão secundária; gorro na cabeça ou em Curios é "vestido" e não conta), depois chão, depois contêineres.
     */
    public static Optional<HatLocation> findHat(ServerLevel level, Vec3 center, UUID saciId) {
        double r2 = (double) SEARCH_RADIUS * SEARCH_RADIUS;
        Set<ServerPlayer> players = new LinkedHashSet<>(level.players());
        players.addAll(level.getServer().getPlayerList().getPlayers());
        players.addAll(EXTRA_PLAYERS);
        for (ServerPlayer p : players) {
            if (p.isRemoved() || p.level() != level || p.distanceToSqr(center) > r2) continue;
            if (!carriedHat(p, saciId).isEmpty()) return Optional.of(new HatLocation.InPlayer(p));
        }
        double d = SEARCH_RADIUS;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class,
                new AABB(center.x - d, center.y - d, center.z - d, center.x + d, center.y + d, center.z + d),
                e -> e.isAlive() && isBoundHat(e.getItem(), saciId))) {
            if (item.distanceToSqr(center) <= r2) return Optional.of(new HatLocation.OnGround(item));
        }
        int minX = Math.floorDiv((int) Math.floor(center.x) - SEARCH_RADIUS, 16), maxX = Math.floorDiv((int) Math.floor(center.x) + SEARCH_RADIUS, 16);
        int minZ = Math.floorDiv((int) Math.floor(center.z) - SEARCH_RADIUS, 16), maxZ = Math.floorDiv((int) Math.floor(center.z) + SEARCH_RADIUS, 16);
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
                    if (be instanceof Container c && !be.isRemoved() && Vec3.atCenterOf(be.getBlockPos()).distanceToSqr(center) <= r2
                            && !containerHat(c, saciId).isEmpty()) {
                        return Optional.of(new HatLocation.InContainer(be.getBlockPos().immutable()));
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** O gorro ligado que o jogador carrega fora da cabeça (ou EMPTY). */
    private static ItemStack carriedHat(Player p, UUID saciId) {
        ItemStack worn = SaciHat.wornHat(p);
        net.minecraft.world.entity.player.Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s != worn && isBoundHat(s, saciId)) return s;
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack containerHat(Container c, UUID saciId) {
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (isBoundHat(s, saciId)) return s;
        }
        return ItemStack.EMPTY;
    }

    /** Tira só o gorro ligado do inventário do jogador (nunca da cabeça). Devolve o gorro (1) ou EMPTY. */
    public static ItemStack takeHat(Player p, UUID saciId) {
        ItemStack found = carriedHat(p, saciId);
        return found.isEmpty() ? ItemStack.EMPTY : found.split(1);
    }

    /** Tira só o gorro ligado do contêiner. Devolve o gorro (1) ou EMPTY. */
    public static ItemStack takeHat(Container c, UUID saciId) {
        ItemStack found = containerHat(c, saciId);
        if (found.isEmpty()) return ItemStack.EMPTY;
        ItemStack out = found.split(1);
        c.setChanged();
        return out;
    }
}
