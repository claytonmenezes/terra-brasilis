package com.terrabrasilis.iara;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.WaterPowers;
import com.terrabrasilis.registry.ModAttachments;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * O encanto da Iara, por jogador: a barra (0–1) enche enquanto ela canta por perto; cheia, o servidor puxa o jogador
 * até ela, e a 2 blocos ela o agarra (ver {@link IaraEntity#grab}).
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class IaraCharm {
    public static final int RANGE = 24;
    public static final int FILL_TICKS = 200;
    public static final int FILL_TICKS_FULL_SET = 400;
    public static final double GRAB_DISTANCE = 2.0;
    public static final int RELEASE_HITS = 3;
    public static final int NAUSEA_TICKS = 300;
    /** Velocidade da puxada, em blocos por tick (passo de caminhada). */
    public static final double PULL_SPEED = 0.2;

    /** Quem está agarrado por qual Iara (só no servidor; o agarrão não é salvo). */
    private static final Map<UUID, IaraEntity> GRABS = new HashMap<>();

    /**
     * Jogadores de teste (fora da lista do servidor), visíveis só para a Iara em que foram registrados — os testes
     * rodam lado a lado, a ~13 blocos, e não podem enxergar os jogadores uns dos outros.
     */
    private static final Map<IaraEntity, Set<ServerPlayer>> EXTRA_PLAYERS = new WeakHashMap<>();

    private IaraCharm() {}

    public static void registerExtraPlayer(IaraEntity iara, ServerPlayer player) {
        EXTRA_PLAYERS.computeIfAbsent(iara, k -> Collections.newSetFromMap(new WeakHashMap<>())).add(player);
    }

    /** Jogadores do nível a até {@code radius} da Iara (inclui os de teste). */
    public static List<ServerPlayer> playersNear(IaraEntity iara, double radius) {
        double r2 = radius * radius;
        List<ServerPlayer> out = new ArrayList<>();
        if (!(iara.level() instanceof net.minecraft.server.level.ServerLevel level)) return out;
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(iara) <= r2) out.add(p);
        for (ServerPlayer p : new ArrayList<>(EXTRA_PLAYERS.getOrDefault(iara, Set.of()))) {
            if (!p.isRemoved() && p.level() == level && p.distanceToSqr(iara) <= r2 && !out.contains(p)) out.add(p);
        }
        return out;
    }

    /** Pés ou cabeça dentro da água (direto no mundo; não depende do tick do jogador). */
    public static boolean inWater(Player p) {
        return p.level().getFluidState(p.blockPosition()).is(FluidTags.WATER)
                || p.level().getFluidState(BlockPos.containing(p.getEyePosition())).is(FluidTags.WATER);
    }

    public static float get(Player player) {
        return player.getData(ModAttachments.IARA_CHARM);
    }

    public static void set(Player player, float value) {
        float v = Math.max(0f, Math.min(1f, value));
        if (v != get(player)) player.setData(ModAttachments.IARA_CHARM, v);
    }

    public static boolean isCharmed(Player player) {
        return get(player) >= 1f;
    }

    public static boolean isGrabbed(Player player) {
        IaraEntity iara = GRABS.get(player.getUUID());
        return iara != null && !iara.isRemoved() && iara.getGrabbed() == player;
    }

    static void registerGrab(ServerPlayer player, IaraEntity iara) {
        GRABS.put(player.getUUID(), iara);
    }

    static void unregisterGrab(ServerPlayer player, IaraEntity iara) {
        GRABS.remove(player.getUUID(), iara);
    }

    /** Sobrevivência/aventura e vivo: pode ser encantado. */
    static boolean canBeCharmed(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    /** Um tick do canto para os jogadores próximos: enche, segura ou esvazia a barra; puxa ou agarra quem está encantado. */
    public static void tickSong(IaraEntity iara, List<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            boolean inRange = canBeCharmed(p) && p.level() == iara.level() && p.distanceTo(iara) <= RANGE;
            if (!inRange) {
                drain(p);
                continue;
            }
            if (!iara.isSinging()) continue; // sem canto a barra fica onde está
            int fill = WaterPowers.hasFullWaterSet(p) ? FILL_TICKS_FULL_SET : FILL_TICKS;
            set(p, get(p) + 1f / fill);
            if (isCharmed(p) && iara.getGrabbed() == null) {
                if (p.distanceTo(iara) <= GRAB_DISTANCE) iara.grab(p);
                else pull(p, iara.position());
            }
        }
    }

    private static void drain(Player p) {
        if (get(p) > 0) set(p, get(p) - 2f / FILL_TICKS);
    }

    /** Puxa o jogador na horizontal até o alvo, em passo de caminhada (o cliente é quem move: syncVelocity). */
    static void pull(ServerPlayer p, Vec3 target) {
        Vec3 d = target.subtract(p.position());
        Vec3 h = new Vec3(d.x, 0, d.z);
        if (h.lengthSqr() < 1e-4) return;
        h = h.normalize().scale(PULL_SPEED);
        p.setDeltaMovement(h.x, p.getDeltaMovement().y, h.z);
        p.syncVelocity = true;
    }

    /** Segura o agarrado junto da Iara, sem deixar subir, e tira 1 de ar extra por tick debaixo d'água. */
    static void hold(ServerPlayer p, IaraEntity iara) {
        Vec3 d = iara.position().subtract(p.position());
        double vy = Math.min(d.y * 0.3, 0.0) - 0.02;
        Vec3 v = new Vec3(d.x * 0.3, vy, d.z * 0.3);
        if (v.horizontalDistanceSqr() > 0.16) {
            double k = 0.4 / Math.sqrt(v.horizontalDistanceSqr());
            v = new Vec3(v.x * k, v.y, v.z * k);
        }
        p.setDeltaMovement(v);
        p.syncVelocity = true;
        if (p.level().getFluidState(BlockPos.containing(p.getEyePosition())).is(FluidTags.WATER)) {
            p.setAirSupply(p.getAirSupply() - 1);
        }
    }

    /** Levar dano quebra o encanto de quem ainda anda até ela (agarrado não se solta assim). */
    @SubscribeEvent
    static void onDamaged(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && !isGrabbed(p) && get(p) > 0) set(p, 0f);
    }

    /** Longe de qualquer Iara, a barra esvazia. */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || get(p) <= 0) return;
        if (p.level().getEntitiesOfClass(IaraEntity.class, p.getBoundingBox().inflate(RANGE)).isEmpty()) drain(p);
    }

    static @Nullable IaraEntity grabberOf(Player player) {
        return GRABS.get(player.getUUID());
    }
}
