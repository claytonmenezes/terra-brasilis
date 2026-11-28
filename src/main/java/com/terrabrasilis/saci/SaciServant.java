package com.terrabrasilis.saci;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import com.terrabrasilis.registry.ModSounds;
import com.terrabrasilis.saci.goal.SaciGatherGoal;
import net.minecraft.world.item.ItemStack;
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
    private final List<ItemStack> carried = new ArrayList<>();
    private long nextMischiefAt;
    private int lastCheck = Integer.MIN_VALUE / 2;

    public SaciServant(SaciEntity saci) {
        this.saci = saci;
    }

    public SaciCommand command() {
        return command;
    }

    /** "Fica aqui" fixa o ponto onde o Saci está no momento da ordem. Saindo do "Junta", larga o que carrega. */
    public void setCommand(SaciCommand command) {
        if (command == SaciCommand.STAY && this.command != SaciCommand.STAY) stayPos = saci.blockPosition();
        if (command != SaciCommand.GATHER) leaveGather();
        this.command = command;
    }

    private void leaveGather() {
        if (command == SaciCommand.GATHER && !carried.isEmpty() && saci.level() instanceof ServerLevel level) dropCarried(level);
    }

    /** Quem deu a ordem é o dono agora (evita que a reavaliação a cada 20 ticks volte o comando a FOLLOW). */
    public void recordOwner(ServerPlayer player) {
        owner = player;
        lastOwner = player.getUUID();
        lastCheck = saci.tickCount;
    }

    /** Itens que o Saci está carregando (Junta as coisas). */
    public List<ItemStack> carried() {
        return carried;
    }

    /** Cabe (inteiro ou em parte) no que o Saci já carrega? */
    public boolean canCarry(ItemStack stack) {
        if (carried.size() < SaciGatherGoal.MAX_STACKS) return true;
        for (ItemStack c : carried) {
            if (c.getCount() < c.getMaxStackSize() && ItemStack.isSameItemSameComponents(c, stack)) return true;
        }
        return false;
    }

    /** Pega o item do chão: junta aos stacks iguais e abre stack novo até o limite. O que não couber fica no chão. */
    public void pickUp(ItemEntity entity) {
        ItemStack rest = entity.getItem().copy();
        for (ItemStack c : carried) {
            if (rest.isEmpty()) break;
            if (c.getCount() < c.getMaxStackSize() && ItemStack.isSameItemSameComponents(c, rest)) {
                int moved = Math.min(rest.getCount(), c.getMaxStackSize() - c.getCount());
                c.grow(moved);
                rest.shrink(moved);
            }
        }
        while (!rest.isEmpty() && carried.size() < SaciGatherGoal.MAX_STACKS) {
            carried.add(rest.split(rest.getMaxStackSize()));
        }
        if (rest.isEmpty()) entity.discard();
        else entity.setItem(rest);
    }

    /** Solta tudo o que carrega na posição do Saci (sumiço, garrafa, ausência, morte). */
    public void dropCarried(ServerLevel level) {
        Vec3 p = saci.position();
        for (ItemStack s : carried) {
            if (!s.isEmpty()) level.addFreshEntity(new ItemEntity(level, p.x, p.y + 0.3, p.z, s.copy()));
        }
        carried.clear();
    }

    /** Larga tudo aos pés do dono (a até 1 bloco dele). */
    public void deliverCarried(ServerLevel level, ServerPlayer owner) {
        for (ItemStack s : carried) {
            if (s.isEmpty()) continue;
            double a = saci.getRandom().nextDouble() * Math.PI * 2, r = saci.getRandom().nextDouble();
            ItemEntity drop = new ItemEntity(level, owner.getX() + Math.cos(a) * r, owner.getY() + 0.3, owner.getZ() + Math.sin(a) * r, s.copy(), 0, 0.1, 0);
            drop.setPickUpDelay(20);
            level.addFreshEntity(drop);
        }
        carried.clear();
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
        leaveGather();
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

    public long nextMischiefAt() {
        return nextMischiefAt;
    }

    public void setNextMischiefAt(long gameTime) {
        nextMischiefAt = gameTime;
    }

    /** Travessura com o dono: 1x por dia de jogo, com o dono (de gorro) a até 8 blocos. Sorteia troca, tocha ou só rir. */
    public void tickMischief(ServerLevel level) {
        long now = level.getGameTime();
        if (nextMischiefAt == 0) {
            nextMischiefAt = scheduleFrom(now);
            return;
        }
        if (now < nextMischiefAt) return;
        ServerPlayer p = owner(level).orElse(null);
        if (p == null || p.level() != level || p.distanceToSqr(saci) > SaciMischief.RANGE * SaciMischief.RANGE) return;
        var random = saci.getRandom();
        switch (random.nextInt(3)) {
            case 0 -> SaciMischief.swapHotbar(p, random);
            case 1 -> SaciMischief.snuffTorch(level, saci.blockPosition(), random);
            default -> { }
        }
        saci.triggerAnim("main", "laugh");
        saci.playSound(ModSounds.SACI_LAUGH.get(), 0.8f, 1.2f);
        saci.playSound(ModSounds.SACI_WHISTLE.get(), 0.6f, 1.0f);
        nextMischiefAt = scheduleFrom(now);
    }

    private long scheduleFrom(long now) {
        int half = SaciMischief.INTERVAL / 2;
        return now + half + saci.getRandom().nextInt(SaciMischief.INTERVAL + 1);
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

    /** O dono da última reavaliação, sem reavaliar (para leitura: balão do Jade). */
    public @Nullable ServerPlayer cachedOwner() {
        return owner != null && !owner.isRemoved() ? owner : null;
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
        out.putLong("NextMischiefAt", nextMischiefAt);
        if (lastOwner != null) out.store("LastOwner", UUIDUtil.CODEC, lastOwner);
        if (!carried.isEmpty()) out.store("Carried", ItemStack.CODEC.listOf(), List.copyOf(carried));
    }

    public void load(ValueInput in) {
        command = SaciCommand.byName(in.getStringOr("Command", "STAY"));
        stayPos = in.read("StayPos", BlockPos.CODEC).orElse(saci.blockPosition());
        lastOwner = in.read("LastOwner", UUIDUtil.CODEC).orElse(null);
        awayUntil = in.getLongOr("AwayUntil", 0L);
        prankTarget = in.read("PrankTarget", UUIDUtil.CODEC).orElse(null);
        prankStartedAt = in.getLongOr("PrankStartedAt", 0L);
        nextMischiefAt = in.getLongOr("NextMischiefAt", 0L);
        carried.clear();
        in.read("Carried", ItemStack.CODEC.listOf()).ifPresent(carried::addAll);
        owner = null;
        lastCheck = Integer.MIN_VALUE / 2;
    }
}
