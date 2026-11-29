package com.terrabrasilis.curupira;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.MataPowers;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModItems;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Barra de ira do Curupira, por jogador (0–1, sincronizada só com o próprio jogador para o HUD). Quem chega de mãos
 * vazias perto dele enche a barra em 10 s; longe, esvazia; cheia, começa a luta. Bater nele ou cortar árvore perto
 * enche na hora; a oferenda acalma todos.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class CurupiraWrath {
    public static final int FILL_TICKS = 200;
    public static final double FILL_RADIUS = 12;
    public static final double DRAIN_RADIUS = 16;
    /** Atitude hostil a esta distância de um Curupira desconfiado começa a luta. */
    public static final double PROVOKE_RADIUS = 16;

    private CurupiraWrath() {}

    public static float get(Player player) {
        return player.getData(ModAttachments.CURUPIRA_WRATH);
    }

    public static void set(Player player, float value) {
        float v = Math.max(0f, Math.min(1f, value));
        if (v < 1e-4f) v = 0f; // resto de ponto flutuante ao esvaziar
        if (v != get(player)) player.setData(ModAttachments.CURUPIRA_WRATH, v);
    }

    /** Um tick do Curupira desconfiado sobre os jogadores por perto. */
    public static void tick(CurupiraEntity c, List<ServerPlayer> players) {
        if (c.getState() != CurupiraState.WARY) return;
        for (ServerPlayer p : players) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double dist = p.distanceTo(c);
            float bar = get(p);
            if (dist <= FILL_RADIUS && !p.getMainHandItem().is(ModItems.OFFERING_BASKET.get())) {
                int ticks = MataPowers.hasFullMataSet(p) ? FILL_TICKS * 2 : FILL_TICKS;
                bar += 1f / ticks;
                if (bar >= 1f - 1e-4f) {
                    c.startFight(p, players);
                    return;
                }
                set(p, bar);
            } else if (dist > DRAIN_RADIUS && bar > 0f) {
                set(p, bar - 1f / FILL_TICKS);
            }
        }
    }

    /** Atitude hostil: a luta começa na hora, mirando em quem provocou. */
    public static void provoke(CurupiraEntity c, @Nullable ServerPlayer culprit) {
        if (c.getState() == CurupiraState.WARY && c.level() instanceof ServerLevel level) {
            c.startFight(culprit, CurupiraEntity.players(level));
        }
    }

    /** Zera a barra dos jogadores perto do Curupira (oferenda, começo da luta). */
    public static void calmAround(CurupiraEntity c, List<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            if (p.distanceTo(c) <= DRAIN_RADIUS * 2) set(p, 0f);
        }
    }

    /** Cortar tronco ou folha perto de um Curupira desconfiado começa a luta. */
    @SubscribeEvent
    static void onBlockBroken(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!event.getState().is(BlockTags.LOGS) && !event.getState().is(BlockTags.LEAVES)) return;
        for (CurupiraEntity c : level.getEntitiesOfClass(CurupiraEntity.class, new AABB(event.getPos()).inflate(PROVOKE_RADIUS))) {
            provoke(c, player);
        }
    }

    /** Sem nenhum Curupira por perto, a barra que sobrou esvazia. */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || get(player) <= 0f) return;
        if (player.level().getEntitiesOfClass(CurupiraEntity.class, player.getBoundingBox().inflate(DRAIN_RADIUS * 2)).isEmpty()) {
            set(player, get(player) - 1f / FILL_TICKS);
        }
    }
}
