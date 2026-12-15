package com.terrabrasilis.cuca.phase;

import com.terrabrasilis.cuca.CucaFight;
import com.terrabrasilis.cuca.CucaLair;
import com.terrabrasilis.cuca.CucaMagic;
import com.terrabrasilis.cuca.CucaPhase;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Água (600–400): o salão alaga até a cintura e a correnteza puxa para o centro; jatos que empurram, bolhas que prendem
 * e a Maré cheia, que afoga até quem respira debaixo d'água: só escapa quem estiver na bolha de ar de um dos nichos.
 */
public final class WaterPhase implements CucaPhase {
    public static final int CURRENT_INTERVAL = 15;
    public static final double CURRENT_PULL = 0.3;
    public static final int JET_WARN = 15;
    public static final double JET_LENGTH = 16;
    public static final double JET_HALF_WIDTH = 1.5;
    public static final double JET_PUSH = 1.4;
    public static final int TRAP_WARN = 30;
    public static final double TRAP_RADIUS = 2.0;
    public static final int TRAP_TICKS = 60;
    public static final double BUBBLE_RADIUS = 3.0;

    private int safeNiche = -1;

    @Override
    public Element element() {
        return Element.WATER;
    }

    @Override
    public void start(CucaFight fight) {
        int r = CucaLair.ARENA_RADIUS;
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (CucaLair.insideArena(x, z)) fight.place(fight.cauldron().offset(x, 0, z), Blocks.WATER.defaultBlockState());
            }
        }
        for (int i = 0; i < 4; i++) {
            BlockPos n = CucaLair.nicheCenter(i);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) fight.place(fight.cauldron().offset(n.getX() + dx, 0, n.getZ() + dz), Blocks.WATER.defaultBlockState());
            }
        }
        fight.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5f, 0.5f);
    }

    @Override
    public void tick(CucaFight fight) {
        if (fight.age() % CURRENT_INTERVAL != 0) return;
        for (ServerPlayer p : fight.fighters()) {
            if (p.getY() < fight.floorY() + 1) pull(fight, p);
        }
    }

    /** A correnteza: um puxão em direção ao centro do salão. */
    public boolean pull(CucaFight fight, ServerPlayer player) {
        Vec3 to = CucaFight.flat(fight.center().subtract(player.position()));
        if (to.length() < 3) return false;
        CucaFight.shove(player, to.normalize().scale(CURRENT_PULL));
        return true;
    }

    @Override
    public void attack(CucaFight fight, ServerPlayer target, boolean second) {
        if (second) bubbleTrap(fight, target);
        else jet(fight, target);
    }

    /** Um jato dela na direção de {@code target}: golpe comum e empurrão em quem está no caminho. */
    public void jet(CucaFight fight, ServerPlayer target) {
        Vec3 from = fight.cuca().position().add(0, 1.6, 0);
        Vec3 aim = target.position().add(0, 0.9, 0).subtract(from);
        if (aim.lengthSqr() < 1e-6) return;
        Vec3 step = aim.normalize();
        Vec3 to = from.add(step.scale(JET_LENGTH));
        fight.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 2f, 1.4f);
        fight.schedule(JET_WARN, left -> {
            for (int d = 1; d <= JET_LENGTH; d += 2) fight.fx(ParticleTypes.BUBBLE_POP, from.add(step.scale(d)), 1, 0.1, 0.1, 0.0);
        }, () -> {
            for (int d = 1; d <= JET_LENGTH; d++) fight.fx(ParticleTypes.SPLASH, from.add(step.scale(d)), 12, 0.3, 0.3, 0.1);
            fight.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2f, 1.2f);
            Vec3 push = CucaFight.flat(step).normalize().scale(JET_PUSH).add(0, 0.3, 0);
            for (ServerPlayer p : fight.fighters()) {
                if (CucaFight.segmentDistance(p.position().add(0, 0.9, 0), from, to) <= JET_HALF_WIDTH) {
                    CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.COMMON);
                    CucaFight.shove(p, push);
                }
            }
        });
    }

    /** Uma bolha se fecha onde {@code target} está: golpe forte e 3 s preso para quem não saiu de lá. */
    public void bubbleTrap(CucaFight fight, ServerPlayer target) {
        Vec3 at = target.position();
        fight.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 2f, 0.8f);
        fight.schedule(TRAP_WARN, left -> {
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5 + left * 0.3;
                fight.fx(ParticleTypes.BUBBLE_POP, at.add(Math.cos(a) * TRAP_RADIUS, 0.2 + (left % 10) * 0.2, Math.sin(a) * TRAP_RADIUS), 1, 0, 0, 0.0);
            }
        }, () -> {
            fight.fx(ParticleTypes.SPLASH, at.add(0, 1, 0), 80, 1.0, 1.0, 0.2);
            for (ServerPlayer p : fight.fighters()) {
                if (p.position().distanceTo(at) <= TRAP_RADIUS) {
                    CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.STRONG);
                    p.addEffect(new MobEffectInstance(ModEffects.SPELLBOUND, TRAP_TICKS, 0));
                }
            }
        });
    }

    public int safeNiche() {
        return safeNiche;
    }

    public void setSafeNiche(int niche) {
        safeNiche = niche;
    }

    /** O centro da bolha de ar do nicho seguro. */
    public Vec3 safeSpot(CucaFight fight) {
        BlockPos n = CucaLair.nicheCenter(safeNiche);
        return new Vec3(fight.cauldron().getX() + n.getX() + 0.5, fight.floorY() + 1, fight.cauldron().getZ() + n.getZ() + 0.5);
    }

    @Override
    public void lethalWarn(CucaFight fight) {
        safeNiche = fight.cuca().getRandom().nextInt(4);
    }

    @Override
    public void lethalTick(CucaFight fight, int ticksLeft) {
        Vec3 bubble = safeSpot(fight);
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI / 7 + ticksLeft * 0.15, y = Math.sin(ticksLeft * 0.2 + i) * 1.2;
            fight.fx(ParticleTypes.END_ROD, bubble.add(Math.cos(a) * BUBBLE_RADIUS, 0.6 + y, Math.sin(a) * BUBBLE_RADIUS), 1, 0, 0, 0.0);
        }
        double rise = (CucaFight.LETHAL_WARN_TICKS - ticksLeft) * (CucaLair.ARENA_HEIGHT - 1.0) / CucaFight.LETHAL_WARN_TICKS;
        fight.fx(ParticleTypes.FALLING_WATER, fight.center().add(0, CucaLair.ARENA_HEIGHT - 1.5, 0), 30, 9, 0.2, 0.0);
        fight.fx(ParticleTypes.BUBBLE_POP, fight.center().add(0, 1 + rise, 0), 40, 9, 0.1, 0.0);
        if (ticksLeft % 20 == 0) fight.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 2.5f, 0.5f);
    }

    @Override
    public boolean escapes(CucaFight fight, ServerPlayer player) {
        return safeNiche >= 0 && CucaFight.horizontalDistance(player.position(), safeSpot(fight)) <= BUBBLE_RADIUS;
    }

    @Override
    public void lethalEnd(CucaFight fight) {
        fight.fx(ParticleTypes.SPLASH, fight.center().add(0, 4, 0), 1500, 9, 3.5, 0.3);
        fight.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3f, 0.4f);
        safeNiche = -1;
    }

    @Override
    public void end(CucaFight fight) {
        safeNiche = -1;
    }
}
