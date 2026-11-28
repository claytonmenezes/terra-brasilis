package com.terrabrasilis.iara;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/** Faz a Iara surgir numa pedra da margem, perto de quem está num rio ao entardecer. */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class IaraSpawner {
    public static final int CHECK_INTERVAL = 600;
    public static final float CHANCE = 0.05f;
    public static final int MIN_DIST = 20, MAX_DIST = 40;
    public static final int EXCLUSION_RADIUS = 64;
    /** Quantos blocos a busca desce em cada coluna a partir do topo. */
    static final int COLUMN_DEPTH = 16;

    private IaraSpawner() {}

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % CHECK_INTERVAL != 0) return;
        ServerLevel level = p.level();
        if (level.dimension() != Level.OVERWORLD) return;
        trySpawn(p, level.getBiome(p.blockPosition()).is(BiomeTags.IS_RIVER), level.getOverworldClockTime(),
                level.getDifficulty(), level.getRandom(), false);
    }

    /** Uma tentativa: condições, sorte (5%), nenhuma outra Iara perto, uma margem a 20–40 blocos. */
    public static @Nullable IaraEntity trySpawn(ServerPlayer player, boolean inRiver, long dayTime, Difficulty difficulty,
                                                RandomSource rng, boolean ignoreChance) {
        if (!conditionsMet(player, inRiver, dayTime, difficulty)) return null;
        if (!ignoreChance && rng.nextFloat() >= CHANCE) return null;
        ServerLevel level = player.level();
        if (otherIaraNear(level, player.blockPosition())) return null;
        BlockPos bank = findBank(level, player.blockPosition(), player, rng);
        return bank == null ? null : spawnAt(level, bank);
    }

    /** Sobrevivência/aventura, num rio, do entardecer à meia-noite, fora do Pacífico. */
    public static boolean conditionsMet(ServerPlayer player, boolean inRiver, long dayTime, Difficulty difficulty) {
        long t = Math.floorMod(dayTime, 24000L);
        return inRiver && difficulty != Difficulty.PEACEFUL && IaraCharm.canBeCharmed(player)
                && t >= IaraEntity.DUSK && t < IaraEntity.MIDNIGHT;
    }

    public static boolean otherIaraNear(ServerLevel level, BlockPos pos) {
        return !level.getEntitiesOfClass(IaraEntity.class, new AABB(pos).inflate(EXCLUSION_RADIUS)).isEmpty();
    }

    /**
     * Margem: {@code pos} é onde ela senta — livre (e sem água), com o espaço de cima livre, sobre um bloco firme
     * que tem água encostada de lado.
     */
    public static boolean isBank(Level level, BlockPos pos) {
        BlockPos rock = pos.below();
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return false;
        if (!level.getBlockState(rock).isFaceSturdy(level, rock, Direction.UP) || !level.getFluidState(rock).isEmpty()) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(rock.relative(d)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Procura uma margem a 20–40 blocos do centro (só em chunks carregados), de preferência fora da vista. */
    public static @Nullable BlockPos findBank(ServerLevel level, BlockPos center, @Nullable ServerPlayer viewer, RandomSource rng) {
        List<BlockPos> hidden = new ArrayList<>(), visible = new ArrayList<>();
        int min2 = MIN_DIST * MIN_DIST, max2 = MAX_DIST * MAX_DIST;
        for (int dx = -MAX_DIST; dx <= MAX_DIST; dx++) {
            for (int dz = -MAX_DIST; dz <= MAX_DIST; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 < min2 || d2 > max2) continue;
                int x = center.getX() + dx, z = center.getZ() + dz;
                if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
                // desce a partir do topo: pontes, saliências (e o teto das arenas de teste) podem cobrir a margem
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int y = top; y > top - COLUMN_DEPTH && y > level.getMinY(); y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!isBank(level, pos)) continue;
                    (viewer != null && sees(level, viewer, pos) ? visible : hidden).add(pos);
                    break;
                }
            }
        }
        List<BlockPos> pick = hidden.isEmpty() ? visible : hidden;
        return pick.isEmpty() ? null : pick.get(rng.nextInt(pick.size()));
    }

    private static boolean sees(ServerLevel level, ServerPlayer viewer, BlockPos pos) {
        Vec3 to = Vec3.atCenterOf(pos);
        return level.clip(new ClipContext(viewer.getEyePosition(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer))
                .getType() == HitResult.Type.MISS;
    }

    /** Cria a Iara sentada na pedra (a pedra vira a casa dela), virada para a água. */
    public static @Nullable IaraEntity spawnAt(ServerLevel level, BlockPos bank) {
        IaraEntity iara = ModEntities.IARA.get().create(level, EntitySpawnReason.EVENT);
        if (iara == null) return null;
        float yaw = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(bank.below().relative(d)).is(FluidTags.WATER)) yaw = d.toYRot();
        }
        iara.snapTo(bank.getX() + 0.5, bank.getY(), bank.getZ() + 0.5, yaw, 0);
        iara.setYHeadRot(yaw);
        iara.setYBodyRot(yaw);
        iara.setHome(bank);
        iara.setState(IaraState.SEATED);
        level.addFreshEntity(iara);
        return iara;
    }
}
