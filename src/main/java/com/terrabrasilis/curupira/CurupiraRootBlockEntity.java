package com.terrabrasilis.curupira;

import com.terrabrasilis.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import com.terrabrasilis.registry.ModEntities;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Lar do Curupira: o dia da última oferenda e o Curupira que mora aqui. */
public class CurupiraRootBlockEntity extends BlockEntity {
    /** Aparece para jogadores a esta distância da Raiz. */
    public static final double APPEAR_RADIUS = 12;
    private long lastOfferingDay = -1;
    private long lastDefeatDay = -1;
    private @Nullable UUID curupira;
    /** As trilhas de pegadas já foram desenhadas (uma vez só, na primeira vez que o chunk fica ativo). */
    private boolean trailsPlaced;

    public CurupiraRootBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURUPIRA_ROOT.get(), pos, state);
    }

    public long getLastOfferingDay() {
        return lastOfferingDay;
    }

    public void setLastOfferingDay(long day) {
        lastOfferingDay = day;
        setChanged();
    }

    public @Nullable UUID getCurupira() {
        return curupira;
    }

    public void setCurupira(@Nullable UUID id) {
        curupira = id;
        setChanged();
    }

    /** Dia de jogo (pelo relógio do Overworld). */
    public static long today(Level level) {
        return level.getOverworldClockTime() / 24000L;
    }

    public long getLastDefeatDay() {
        return lastDefeatDay;
    }

    public void setLastDefeatDay(long day) {
        lastDefeatDay = day;
        setChanged();
    }

    /**
     * Faz o Curupira aparecer no oco se um jogador (sobrevivência/aventura) está a até {@link #APPEAR_RADIUS} blocos,
     * fora do Pacífico, sem outro Curupira vivo desta Raiz e fora do dia de folga depois de uma derrota.
     */
    public @Nullable CurupiraEntity tickAppear(ServerLevel level, List<ServerPlayer> players, Difficulty difficulty) {
        if (difficulty == Difficulty.PEACEFUL || lastDefeatDay == today(level)) return null;
        if (curupira != null && level.getEntity(curupira) instanceof CurupiraEntity alive && alive.isAlive()) return null;
        Vec3 center = Vec3.atCenterOf(worldPosition);
        boolean someone = players.stream().anyMatch(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                && p.level() == level && p.position().distanceTo(center) <= APPEAR_RADIUS);
        if (!someone) return null;
        CurupiraEntity c = ModEntities.CURUPIRA.get().create(level, EntitySpawnReason.EVENT);
        if (c == null) return null;
        c.snapTo(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, level.getRandom().nextFloat() * 360f, 0f);
        c.setRoot(worldPosition);
        c.setState(CurupiraState.WARY);
        level.addFreshEntity(c);
        setCurupira(c.getUUID());
        return c;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CurupiraRootBlockEntity root) {
        if (!(level instanceof ServerLevel server)) return;
        if (server.getGameTime() % 20 == 0) root.tickAppear(server, CurupiraEntity.players(server), server.getDifficulty());
        if (!root.trailsPlaced) {
            HollowTreeFeature.placeTrails(server, pos, RandomSource.create(pos.asLong()));
            root.trailsPlaced = true;
            root.setChanged();
        }
    }

    public boolean trailsPlaced() {
        return trailsPlaced;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("LastOfferingDay", lastOfferingDay);
        out.storeNullable("Curupira", UUIDUtil.CODEC, curupira);
        out.putBoolean("TrailsPlaced", trailsPlaced);
        out.putLong("LastDefeatDay", lastDefeatDay);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        lastOfferingDay = in.getLongOr("LastOfferingDay", -1);
        curupira = in.read("Curupira", UUIDUtil.CODEC).orElse(null);
        trailsPlaced = in.getBooleanOr("TrailsPlaced", false);
        lastDefeatDay = in.getLongOr("LastDefeatDay", -1);
    }
}
