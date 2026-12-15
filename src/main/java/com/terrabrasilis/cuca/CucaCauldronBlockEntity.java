package com.terrabrasilis.cuca;

import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.registry.ModBlockEntities;
import com.terrabrasilis.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * O coração do covil: guarda o estado da Cuca deste covil, faz ela aparecer dormindo quando alguém chega, acorda-a com
 * a Bússola da Cuca, tranca a entrada durante a luta e reinicia tudo (vida cheia, salão limpo) se ninguém sobra lá
 * dentro. Uma luta que estava em curso quando o mundo foi salvo recomeça limpa ao recarregar.
 */
public class CucaCauldronBlockEntity extends BlockEntity {
    /** A Cuca aparece (dormindo) com um jogador a esta distância. */
    public static final double APPEAR_RADIUS = 48;
    /** Ticks sem ninguém lutando no salão até a luta reiniciar. */
    public static final int EMPTY_GRACE_TICKS = 40;
    /** Onde ela dorme, em relação ao caldeirão: quatro blocos ao norte, de frente para a entrada. */
    public static final BlockPos BED = new BlockPos(0, 0, -4);

    private CucaState state = CucaState.SLEEPING;
    private @Nullable UUID cuca;
    private final List<UUID> participants = new ArrayList<>();
    /** Blocos que a luta criou (fogo, água, raízes): saem no reinício e na vitória. */
    private final java.util.Set<BlockPos> fightBlocks = new java.util.LinkedHashSet<>();
    private int emptyTicks;
    /** Carregado do disco no meio de uma luta: o primeiro tick reinicia. */
    private boolean resumed;

    public CucaCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUCA_CAULDRON.get(), pos, state);
    }

    /** O volume do salão em volta deste caldeirão. */
    public AABB arena() {
        return CucaLair.arenaBox(worldPosition);
    }

    public CucaState getState() {
        return state;
    }

    public @Nullable UUID getCuca() {
        return cuca;
    }

    public List<UUID> participants() {
        return participants;
    }

    public java.util.Set<BlockPos> fightBlocks() {
        return fightBlocks;
    }

    private void setState(CucaState next) {
        state = next;
        setChanged();
        if (level instanceof ServerLevel server) CucaArena.track(server, worldPosition, next == CucaState.FIGHTING);
    }

    /** A Cuca viva deste covil, se está carregada. */
    public @Nullable CucaEntity cucaEntity() {
        return cuca != null && level instanceof ServerLevel server && server.getEntity(cuca) instanceof CucaEntity c && c.isAlive() ? c : null;
    }

    /** Quem conta para a luta: vivo, em sobrevivência ou aventura, dentro do salão. */
    public List<ServerPlayer> fighters(ServerLevel level) {
        AABB box = arena();
        List<ServerPlayer> inside = new ArrayList<>();
        for (ServerPlayer p : CurupiraEntity.players(level)) {
            if (p.isAlive() && !p.isRemoved() && !p.isCreative() && !p.isSpectator() && box.contains(p.position())) inside.add(p);
        }
        return inside;
    }

    /** Faz a Cuca aparecer dormindo ao lado do caldeirão, se este covil ainda tem Cuca e nenhuma está viva. */
    public @Nullable CucaEntity spawnSleeping(ServerLevel level) {
        if (state != CucaState.SLEEPING || cucaEntity() != null) return null;
        CucaEntity c = ModEntities.CUCA.get().create(level, EntitySpawnReason.STRUCTURE);
        if (c == null) return null;
        BlockPos bed = worldPosition.offset(BED);
        c.snapTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, 0f, 0f);
        c.setYHeadRot(0f);
        c.setYBodyRot(0f);
        c.setCauldron(worldPosition);
        c.setState(CucaState.SLEEPING);
        cuca = c.getUUID(); // antes de entrar no mundo: o tick dela confere quem o caldeirão reconhece
        level.addFreshEntity(c);
        setChanged();
        return c;
    }

    /**
     * Acorda a Cuca para {@code player}. Só vale com ela dormindo neste covil, fora do Pacífico, e com o jogador
     * contando para a luta (dentro do salão, em sobrevivência ou aventura).
     */
    public boolean awaken(ServerPlayer player) {
        if (!(level instanceof ServerLevel server) || state != CucaState.SLEEPING || server.getDifficulty() == Difficulty.PEACEFUL) return false;
        List<ServerPlayer> fighters = fighters(server);
        if (!fighters.contains(player)) return false;
        CucaEntity c = cucaEntity();
        if (c == null) c = spawnSleeping(server);
        if (c == null) return false;
        participants.clear();
        for (ServerPlayer p : fighters) participants.add(p.getUUID());
        c.awaken(fighters.size());
        c.setTarget(player);
        emptyTicks = 0;
        setEntrance(server, true);
        setState(CucaState.FIGHTING);
        return true;
    }

    /** Tranca (ou abre) o vão da entrada do salão. */
    public void setEntrance(ServerLevel level, boolean sealed) {
        BlockState fill = sealed ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.CAVE_AIR.defaultBlockState();
        for (BlockPos p : entrance()) {
            BlockState now = level.getBlockState(p);
            if (sealed ? now.isAir() || now.canBeReplaced() : now.is(Blocks.CRYING_OBSIDIAN)) level.setBlock(p, fill, 3);
        }
        level.playSound(null, worldPosition.offset(0, 1, CucaLair.ENTRANCE_Z), sealed ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.IRON_DOOR_OPEN,
                SoundSource.BLOCKS, 2f, 0.5f);
    }

    /** As células do vão da entrada (3 de largura, 3 de altura), em coordenadas do mundo. */
    public List<BlockPos> entrance() {
        List<BlockPos> cells = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) cells.add(worldPosition.offset(x, y, CucaLair.ENTRANCE_Z));
        }
        return cells;
    }

    /** A luta cria um bloco no salão (fogo, água, raiz): fica anotado para sair no reinício. Fora do salão, recusa. */
    public boolean placeFightBlock(ServerLevel level, BlockPos pos, BlockState block) {
        if (!arena().contains(Vec3.atCenterOf(pos)) || pos.equals(worldPosition)) return false;
        BlockState now = level.getBlockState(pos);
        if (!now.isAir() && !now.canBeReplaced() && !fightBlocks.contains(pos)) return false;
        level.setBlock(pos, block, 3);
        fightBlocks.add(pos.immutable());
        setChanged();
        return true;
    }

    /** Tira do salão um bloco que a luta criou. */
    public void removeFightBlock(ServerLevel level, BlockPos pos) {
        if (!fightBlocks.remove(pos)) return;
        level.setBlock(pos, Blocks.CAVE_AIR.defaultBlockState(), 3);
        setChanged();
    }

    /** Tira do salão tudo o que a luta criou. */
    public void clearFightBlocks(ServerLevel level) {
        for (BlockPos p : fightBlocks) level.setBlock(p, Blocks.CAVE_AIR.defaultBlockState(), 3);
        fightBlocks.clear();
        setChanged();
    }

    /** Todos mortos ou fora (ou o mundo recarregou no meio): ela volta a dormir de vida cheia e o salão é limpo. */
    public void reset(ServerLevel level) {
        clearFightBlocks(level);
        setEntrance(level, false);
        participants.clear();
        emptyTicks = 0;
        resumed = false;
        CucaEntity c = cucaEntity();
        setState(CucaState.SLEEPING);
        if (c != null) {
            BlockPos bed = worldPosition.offset(BED);
            c.teleportTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5);
            c.sleepAgain();
        } else {
            cuca = null; // a de antes não está carregada: a próxima visita cria outra e a antiga some ao aparecer
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.02);
    }

    /** Ela morreu: este covil não tem mais Cuca. */
    public void onCucaDefeated() {
        if (!(level instanceof ServerLevel server)) return;
        List<ServerPlayer> victors = CucaVictory.victors(server, this);
        clearFightBlocks(server);
        setEntrance(server, false);
        participants.clear();
        cuca = null;
        setState(CucaState.DEFEATED);
        CucaVictory.celebrate(server, this, victors);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState blockState, CucaCauldronBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        if (be.resumed) {
            be.reset(server);
            return;
        }
        if (be.state == CucaState.SLEEPING) {
            if (server.getGameTime() % 20 != 0 || server.getDifficulty() == Difficulty.PEACEFUL || be.cucaEntity() != null) return;
            Vec3 center = Vec3.atCenterOf(pos);
            boolean someone = CurupiraEntity.players(server).stream().anyMatch(p -> p.isAlive() && !p.isSpectator()
                    && p.position().distanceTo(center) <= APPEAR_RADIUS);
            if (someone) be.spawnSleeping(server);
        } else if (be.state == CucaState.FIGHTING) {
            CucaArena.track(server, pos, true);
            CucaEntity c = be.cucaEntity();
            if (c == null || server.getDifficulty() == Difficulty.PEACEFUL) {
                be.reset(server);
                return;
            }
            be.emptyTicks = be.fighters(server).isEmpty() ? be.emptyTicks + 1 : 0;
            if (be.emptyTicks >= EMPTY_GRACE_TICKS) be.reset(server);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel server) CucaArena.track(server, worldPosition, false);
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putString("CucaState", state.name());
        out.storeNullable("Cuca", UUIDUtil.CODEC, cuca);
        out.store("Participants", UUIDUtil.CODEC.listOf(), participants);
        out.store("FightBlocks", BlockPos.CODEC.listOf(), List.copyOf(fightBlocks));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        state = CucaState.byName(in.getStringOr("CucaState", CucaState.SLEEPING.name()));
        cuca = in.read("Cuca", UUIDUtil.CODEC).orElse(null);
        participants.clear();
        participants.addAll(in.read("Participants", UUIDUtil.CODEC.listOf()).orElse(List.of()));
        fightBlocks.clear();
        fightBlocks.addAll(in.read("FightBlocks", BlockPos.CODEC.listOf()).orElse(List.of()));
        resumed = state == CucaState.FIGHTING;
    }
}
