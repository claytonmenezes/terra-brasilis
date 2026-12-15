package com.terrabrasilis.cuca;

import com.terrabrasilis.TerraBrasilis;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jspecify.annotations.Nullable;

/**
 * As regras do salão enquanto a luta corre: não se quebra nem se coloca bloco lá dentro (nem com balde ou explosão) e
 * quem está lutando não sai por teleporte. Os caldeirões com luta em curso se registram aqui.
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class CucaArena {
    private static final Map<ServerLevel, Set<BlockPos>> ACTIVE = Collections.synchronizedMap(new WeakHashMap<>());

    private CucaArena() {}

    static void track(ServerLevel level, BlockPos cauldron, boolean fighting) {
        Set<BlockPos> set = ACTIVE.computeIfAbsent(level, l -> new HashSet<>());
        if (fighting) set.add(cauldron.immutable());
        else set.remove(cauldron);
    }

    /** O caldeirão com luta em curso cujo salão contém este ponto. */
    public static @Nullable CucaCauldronBlockEntity fightAt(Level level, Vec3 point) {
        if (!(level instanceof ServerLevel server)) return null;
        Set<BlockPos> set = ACTIVE.get(server);
        if (set == null || set.isEmpty()) return null;
        for (BlockPos pos : Set.copyOf(set)) {
            if (!server.isLoaded(pos) || !(server.getBlockEntity(pos) instanceof CucaCauldronBlockEntity be) || be.getState() != CucaState.FIGHTING) {
                set.remove(pos);
            } else if (be.arena().contains(point)) {
                return be;
            }
        }
        return null;
    }

    public static @Nullable CucaCauldronBlockEntity fightAt(Level level, BlockPos pos) {
        return fightAt(level, Vec3.atCenterOf(pos));
    }

    @SubscribeEvent
    static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (event.getLevel() instanceof Level level && fightAt(level, event.getPos()) != null) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level && event.getEntity() instanceof ServerPlayer && fightAt(level, event.getPos()) != null) {
            event.setCanceled(true);
        }
    }

    /** Baldes não passam pelo evento de colocar bloco. */
    @SubscribeEvent
    static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() instanceof BucketItem && fightAt(event.getLevel(), event.getEntity().position()) != null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onExplosion(ExplosionEvent.Detonate event) {
        event.getAffectedBlocks().removeIf(pos -> fightAt(event.getLevel(), pos) != null);
    }

    /** Pérola, fruta do coro e /tp de jogador: quem está lutando não sai do salão (nem a Cuca). */
    @SubscribeEvent
    static void onTeleport(EntityTeleportEvent event) {
        if (event instanceof EntityTeleportEvent.TeleportCommand && !(event.getEntity() instanceof ServerPlayer)) return;
        Entity entity = event.getEntity();
        CucaCauldronBlockEntity fight = fightAt(entity.level(), entity.position());
        if (fight == null) return;
        boolean bound = entity instanceof CucaEntity || (entity instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator());
        if (bound && !fight.arena().contains(new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()))) event.setCanceled(true);
    }
}
