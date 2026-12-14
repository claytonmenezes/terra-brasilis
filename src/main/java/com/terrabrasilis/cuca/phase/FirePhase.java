package com.terrabrasilis.cuca.phase;

import com.terrabrasilis.cuca.CucaFight;
import com.terrabrasilis.cuca.CucaMagic;
import com.terrabrasilis.cuca.CucaPhase;
import com.terrabrasilis.elemento.Element;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Fogo (800–600): poças de fogo que queimam até quem é imune, bolas de fogo lentas que perseguem, um rastro de chamas
 * e o Caldeirão transbordando, uma onda que cobre o chão inteiro: só escapa quem estiver 3 blocos acima dele (voando
 * ou nas colunas de basalto que sobem durante o aviso).
 */
public final class FirePhase implements CucaPhase {
    public static final int POOLS = 8;
    public static final double ESCAPE_HEIGHT = 3.0;
    public static final int ORB_LIFE = 140;
    public static final double ORB_SPEED = 0.28;
    public static final double ORB_RADIUS = 1.3;
    public static final int TRAIL_WARN = 20;
    public static final int TRAIL_TICKS = 120;
    public static final int TRAIL_LENGTH = 18;
    public static final double TRAIL_HALF_WIDTH = 1.0;

    private static final class Orb {
        Vec3 pos;
        final UUID target;
        int life = ORB_LIFE;

        Orb(Vec3 pos, UUID target) {
            this.pos = pos;
            this.target = target;
        }
    }

    private final Set<BlockPos> burning = new HashSet<>();
    private final List<Orb> orbs = new ArrayList<>();
    private final List<BlockPos> platforms = new ArrayList<>();

    @Override
    public Element element() {
        return Element.FIRE;
    }

    @Override
    public void start(CucaFight fight) {
        for (int i = 0; i < POOLS; i++) {
            BlockPos spot = fight.randomSpot(4, 15);
            if (spot == null) continue;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) ignite(fight, spot.offset(dx, 0, dz));
            }
        }
    }

    /** Acende o chão em {@code pos}; daí em diante quem pisa ali queima. */
    public boolean ignite(CucaFight fight, BlockPos pos) {
        if (!fight.place(pos, Blocks.FIRE.defaultBlockState())) return false;
        burning.add(pos.immutable());
        return true;
    }

    public Set<BlockPos> burning() {
        return burning;
    }

    public boolean inFire(ServerPlayer player) {
        return burning.contains(player.blockPosition());
    }

    @Override
    public void tick(CucaFight fight) {
        if (fight.age() % CucaFight.HAZARD_INTERVAL == 0) {
            for (BlockPos pos : burning) {
                if (!fight.level().getBlockState(pos).is(Blocks.FIRE)) fight.place(pos, Blocks.FIRE.defaultBlockState()); // o fogo se apaga sozinho
            }
            for (ServerPlayer p : fight.fighters()) {
                if (inFire(p)) CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.SCORCH);
            }
        }
        tickOrbs(fight);
    }

    @Override
    public void attack(CucaFight fight, ServerPlayer target, boolean second) {
        if (second) {
            flameTrail(fight, target);
        } else {
            fireball(fight, target);
            fight.schedule(15, null, () -> fireball(fight, target));
        }
    }

    /** Uma bola de fogo lenta que persegue {@code target}: golpe comum e fogo onde acerta. */
    public void fireball(CucaFight fight, ServerPlayer target) {
        orbs.add(new Orb(fight.cuca().getEyePosition(), target.getUUID()));
        fight.sound(SoundEvents.BLAZE_SHOOT, 1.5f, 0.7f);
    }

    public int fireballs() {
        return orbs.size();
    }

    private void tickOrbs(CucaFight fight) {
        if (orbs.isEmpty()) return;
        List<ServerPlayer> fighters = fight.fighters();
        for (Iterator<Orb> it = orbs.iterator(); it.hasNext();) {
            Orb orb = it.next();
            ServerPlayer target = fighters.stream().filter(p -> p.getUUID().equals(orb.target)).findFirst().orElse(null);
            if (target == null || --orb.life <= 0) {
                it.remove();
                continue;
            }
            Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(orb.pos);
            if (to.length() <= ORB_RADIUS) {
                CucaMagic.hit(target, fight.cuca(), CucaMagic.Strength.COMMON);
                ignite(fight, target.blockPosition());
                fight.fx(ParticleTypes.LAVA, orb.pos, 12, 0.3, 0.3, 0.0);
                it.remove();
                continue;
            }
            orb.pos = orb.pos.add(to.normalize().scale(ORB_SPEED));
            fight.fx(ParticleTypes.FLAME, orb.pos, 4, 0.12, 0.12, 0.0);
            fight.fx(ParticleTypes.SMOKE, orb.pos, 1, 0.1, 0.1, 0.0);
        }
    }

    /** Um rastro de chamas dela até a parede, na direção de {@code target}: golpe forte em quem está na linha quando acende. */
    public void flameTrail(CucaFight fight, ServerPlayer target) {
        Vec3 from = new Vec3(fight.cuca().getX(), fight.floorY(), fight.cuca().getZ());
        Vec3 dir = CucaFight.flat(target.position().subtract(from));
        if (dir.lengthSqr() < 1e-6) return;
        Vec3 step = dir.normalize();
        Vec3 to = from.add(step.scale(TRAIL_LENGTH));
        fight.sound(SoundEvents.FIRECHARGE_USE, 1.5f, 0.6f);
        fight.schedule(TRAIL_WARN, left -> {
            for (int d = 1; d <= TRAIL_LENGTH; d++) fight.fx(ParticleTypes.SMALL_FLAME, from.add(step.scale(d)).add(0, 0.2, 0), 1, 0.15, 0.05, 0.0);
        }, () -> lightTrail(fight, from, to, step));
    }

    private void lightTrail(CucaFight fight, Vec3 from, Vec3 to, Vec3 step) {
        List<BlockPos> lit = new ArrayList<>();
        for (int d = 1; d <= TRAIL_LENGTH; d++) {
            BlockPos pos = BlockPos.containing(from.add(step.scale(d)));
            if (!burning.contains(pos) && ignite(fight, pos)) lit.add(pos);
        }
        for (ServerPlayer p : fight.fighters()) {
            Vec3 feet = new Vec3(p.getX(), fight.floorY(), p.getZ());
            if (p.getY() < fight.floorY() + 2 && CucaFight.segmentDistance(feet, from, to) <= TRAIL_HALF_WIDTH) {
                CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.STRONG);
            }
        }
        fight.sound(SoundEvents.GENERIC_BURN, 1.5f, 0.8f);
        fight.schedule(TRAIL_TICKS, null, () -> {
            for (BlockPos pos : lit) {
                burning.remove(pos);
                fight.remove(pos);
            }
        });
    }

    @Override
    public void lethalWarn(CucaFight fight) {
        // quatro escadas de basalto sobem: três colunas, de 1, 2 e 3 blocos
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int i = 0; i < 3; i++) {
                    for (int y = 0; y <= i; y++) {
                        BlockPos pos = fight.cauldron().offset(sx * (5 + i), y, sz * 6);
                        if (fight.place(pos, Blocks.BASALT.defaultBlockState())) platforms.add(pos);
                    }
                }
            }
        }
    }

    @Override
    public void lethalTick(CucaFight fight, int ticksLeft) {
        double radius = 1.5 + (CucaFight.LETHAL_WARN_TICKS - ticksLeft) * 15.0 / CucaFight.LETHAL_WARN_TICKS;
        Vec3 center = fight.center();
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8 + ticksLeft * 0.1;
            fight.fx(ParticleTypes.FLAME, center.add(Math.cos(a) * radius, 0.2, Math.sin(a) * radius), 1, 0.1, 0.05, 0.0);
        }
        fight.fx(ParticleTypes.LAVA, center.add(0, 1.2, 0), 2, 0.4, 0.2, 0.0);
        if (ticksLeft % 20 == 0) fight.sound(SoundEvents.LAVA_POP, 2f, 0.6f);
    }

    @Override
    public boolean escapes(CucaFight fight, ServerPlayer player) {
        return player.getY() >= fight.floorY() + ESCAPE_HEIGHT - 0.05;
    }

    @Override
    public void lethalEnd(CucaFight fight) {
        fight.fx(ParticleTypes.FLAME, fight.center().add(0, 0.6, 0), 900, 9, 0.5, 0.03);
        fight.fx(ParticleTypes.LAVA, fight.center().add(0, 0.6, 0), 120, 9, 0.3, 0.0);
        fight.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.6f);
        for (BlockPos pos : platforms) fight.remove(pos);
        platforms.clear();
    }

    @Override
    public void end(CucaFight fight) {
        orbs.clear();
        burning.clear();
        platforms.clear();
    }
}
