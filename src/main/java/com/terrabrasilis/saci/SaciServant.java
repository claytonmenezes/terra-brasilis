package com.terrabrasilis.saci;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Estado do Saci servo: comando atual, ponto de "Fica aqui" e dono (quem usa o gorro ligado na cabeça). */
public final class SaciServant {
    /** Intervalo (ticks) entre buscas do dono. */
    public static final int OWNER_CHECK_TICKS = 20;

    private final SaciEntity saci;
    private SaciCommand command = SaciCommand.STAY;
    private BlockPos stayPos = BlockPos.ZERO;
    private @Nullable UUID lastOwner;
    private @Nullable ServerPlayer owner;
    private long awayUntil;
    private @Nullable UUID prankTarget;
    private long prankStartedAt;
    private int lastCheck = Integer.MIN_VALUE / 2;

    public SaciServant(SaciEntity saci) {
        this.saci = saci;
    }

    public SaciCommand command() {
        return command;
    }

    /** "Fica aqui" fixa o ponto onde o Saci está no momento da ordem. */
    public void setCommand(SaciCommand command) {
        if (command == SaciCommand.STAY && this.command != SaciCommand.STAY) stayPos = saci.blockPosition();
        this.command = command;
    }

    /** Alvo do Apronta (vazio fora do comando PRANK). */
    public Optional<UUID> prankTarget() {
        return Optional.ofNullable(prankTarget);
    }

    /** Tick de jogo em que o Apronta começou. */
    public long prankStartedAt() {
        return prankStartedAt;
    }

    /** Começa a aprontar com o mob {@code target}. */
    public void startPrank(UUID target, long gameTime) {
        prankTarget = target;
        prankStartedAt = gameTime;
        command = SaciCommand.PRANK;
    }

    /** Último dono conhecido (null se nunca teve). */
    public @Nullable UUID lastOwner() {
        return lastOwner;
    }

    /** Lembra o último dono (usado ao carregar e em testes). */
    public void setLastOwner(@Nullable UUID id) {
        lastOwner = id;
    }

    /** Tick de jogo em que a ausência termina. */
    public long awayUntil() {
        return awayUntil;
    }

    public void setAwayUntil(long gameTime) {
        awayUntil = gameTime;
    }

    public void setStayPos(BlockPos pos) {
        stayPos = pos;
    }

    public BlockPos stayPos() {
        return stayPos;
    }

    /** Vira servo parado no ponto atual. */
    void startAt(BlockPos pos) {
        command = SaciCommand.STAY;
        stayPos = pos;
        owner = null;
        lastCheck = Integer.MIN_VALUE / 2;
    }

    /** O dono, reavaliado a cada {@link #OWNER_CHECK_TICKS} ticks. Um dono diferente do anterior volta o comando a FOLLOW. */
    public Optional<ServerPlayer> owner(ServerLevel level) {
        if (saci.tickCount - lastCheck >= OWNER_CHECK_TICKS) {
            lastCheck = saci.tickCount;
            owner = SaciBinding.findOwner(level.getServer(), saci.getUUID()).orElse(null);
            if (owner != null && !owner.getUUID().equals(lastOwner)) {
                lastOwner = owner.getUUID();
                command = SaciCommand.FOLLOW;
            }
        }
        return Optional.ofNullable(owner).filter(p -> !p.isRemoved());
    }

    public void save(ValueOutput out) {
        out.putString("Command", command.name());
        out.store("StayPos", BlockPos.CODEC, stayPos);
        out.putLong("AwayUntil", awayUntil);
        if (prankTarget != null) out.store("PrankTarget", UUIDUtil.CODEC, prankTarget);
        out.putLong("PrankStartedAt", prankStartedAt);
        if (lastOwner != null) out.store("LastOwner", UUIDUtil.CODEC, lastOwner);
    }

    public void load(ValueInput in) {
        command = SaciCommand.byName(in.getStringOr("Command", "STAY"));
        stayPos = in.read("StayPos", BlockPos.CODEC).orElse(saci.blockPosition());
        lastOwner = in.read("LastOwner", UUIDUtil.CODEC).orElse(null);
        awayUntil = in.getLongOr("AwayUntil", 0L);
        prankTarget = in.read("PrankTarget", UUIDUtil.CODEC).orElse(null);
        prankStartedAt = in.getLongOr("PrankStartedAt", 0L);
        owner = null;
        lastCheck = Integer.MIN_VALUE / 2;
    }
}
