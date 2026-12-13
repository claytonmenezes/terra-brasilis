package com.terrabrasilis.saci.goal;

import com.terrabrasilis.registry.ModSounds;
import com.terrabrasilis.saci.SaciBinding;
import com.terrabrasilis.saci.SaciBinding.HatLocation;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Servo sem dono (ninguém usa o gorro ligado na cabeça): procura o gorro (jogador, chão, contêiner), pega e foge.
 * Sem gorro em lugar nenhum no raio, está livre: ri e some. Suspenso enquanto atordoado pela peneira.
 */
public class SaciRecoverHatGoal extends Goal {
    /** Intervalo (ticks) entre buscas do gorro. */
    private static final int SEARCH_TICKS = 20;
    private static final double SPEED = 1.3, CONTAINER_REACH = 2.0;
    private static final int OPEN_TICKS = 10;
    private final SaciEntity saci;
    private @Nullable HatLocation target;
    /** Buscas vazias seguidas para o Saci se considerar livre (Ruling 9). */
    private static final int EMPTY_SEARCHES_TO_FREE = 3;
    private int lastSearch = Integer.MIN_VALUE / 2;
    private int emptySearches;
    private int repathTimer;
    private int openTimer = -1;
    private @Nullable BlockPos opened;

    public SaciRecoverHatGoal(SaciEntity saci) {
        this.saci = saci;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean active() {
        return saci.getState() == SaciState.SERVANT && saci.captureStun() <= 0 && saci.level() instanceof ServerLevel level
                && saci.servant().owner(level).isEmpty()
                && (saci.servant().lastOwner() == null || SaciBinding.isOnline(level.getServer(), saci.servant().lastOwner()));
    }

    private Optional<HatLocation> search() {
        return SaciBinding.findHat((ServerLevel) saci.level(), saci.position(), saci.getUUID());
    }

    @Override
    public boolean canUse() {
        if (!active() || saci.tickCount - lastSearch < SEARCH_TICKS) return false;
        lastSearch = saci.tickCount;
        Optional<HatLocation> found = search();
        if (found.isEmpty()) {
            if (++emptySearches < EMPTY_SEARCHES_TO_FREE) return false;
            // livre: o gorro sumiu do mundo ao alcance
            emptySearches = 0;
            saci.triggerAnim("action", "laugh");
            saci.playSound(ModSounds.SACI_LAUGH.get(), 1.0f, 1.0f);
            saci.startVanish();
            return false;
        }
        emptySearches = 0;
        target = found.get();
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return active() && target != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        repathTimer = 0;
        openTimer = -1;
    }

    @Override
    public void stop() {
        closeChest();
        target = null;
        saci.getNavigation().stop();
    }

    private Vec3 targetPos() {
        return switch (target) {
            case HatLocation.InPlayer p -> p.player().position();
            case HatLocation.OnGround g -> g.item().position();
            case HatLocation.InContainer c -> Vec3.atCenterOf(c.pos());
            case null -> saci.position();
        };
    }

    private void closeChest() {
        if (opened != null) {
            saci.level().blockEvent(opened, saci.level().getBlockState(opened).getBlock(), 1, 0);
            opened = null;
        }
        openTimer = -1;
    }

    @Override
    public void tick() {
        ServerLevel level = (ServerLevel) saci.level();
        if (saci.tickCount % 10 == 0) { // revalida / reatualiza onde o gorro está
            Optional<HatLocation> found = search();
            if (found.isEmpty()) {
                target = null;
                return;
            }
            if (openTimer < 0) target = found.get();
        }
        Vec3 pos = targetPos();
        saci.getLookControl().setLookAt(pos.x, pos.y, pos.z);
        boolean container = target instanceof HatLocation.InContainer;
        boolean near = container ? saci.position().distanceTo(pos) <= CONTAINER_REACH
                : saci.distanceToSqr(pos) <= SaciEntity.STEAL_REACH * SaciEntity.STEAL_REACH;
        if (!near) {
            if (--repathTimer <= 0 || saci.getNavigation().isDone()) {
                repathTimer = 10;
                saci.getNavigation().moveTo(pos.x, container ? pos.y + 1 : pos.y, pos.z, SPEED);
            }
            return;
        }
        saci.getNavigation().stop();
        if (target instanceof HatLocation.InContainer c) {
            if (openTimer < 0) {
                BlockEntity be = level.getBlockEntity(c.pos());
                if (be instanceof ChestBlockEntity) {
                    level.blockEvent(c.pos(), level.getBlockState(c.pos()).getBlock(), 1, 1);
                    opened = c.pos();
                }
                openTimer = OPEN_TICKS;
            }
            if (--openTimer > 0) return;
        }
        ItemStack hat = take(level);
        closeChest();
        if (hat.isEmpty()) {
            target = null; // alguém chegou antes; a próxima busca decide
            return;
        }
        saci.putHatOn(hat);
    }

    private ItemStack take(ServerLevel level) {
        java.util.UUID id = saci.getUUID();
        switch (target) {
            case HatLocation.InPlayer p -> {
                return SaciBinding.takeHat(p.player(), id);
            }
            case HatLocation.OnGround g -> {
                ItemStack s = g.item().getItem();
                if (g.item().isRemoved() || !SaciBinding.isBoundHat(s, id)) return ItemStack.EMPTY;
                ItemStack one = s.split(1);
                if (s.isEmpty()) g.item().discard();
                return one;
            }
            case HatLocation.InContainer c -> {
                return level.getBlockEntity(c.pos()) instanceof Container cont ? SaciBinding.takeHat(cont, id) : ItemStack.EMPTY;
            }
            case null -> {
                return ItemStack.EMPTY;
            }
        }
    }
}
