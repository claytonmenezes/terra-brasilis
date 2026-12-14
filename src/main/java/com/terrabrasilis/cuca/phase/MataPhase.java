package com.terrabrasilis.cuca.phase;

import com.terrabrasilis.cuca.CucaFight;
import com.terrabrasilis.cuca.CucaMagic;
import com.terrabrasilis.cuca.CucaPhase;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModEffects;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Mata (400–200): raízes espinhentas crescem pelo chão e ferem quem encosta; um laço de raízes que prende por tempo
 * cheio, espinhos que brotam sob os pés de todos e o Abraço da mata, que se fecha sobre o ponto onde cada um estava
 * quando o aviso começou: só escapa quem saiu dali.
 */
public final class MataPhase implements CucaPhase {
    public static final int CLUSTERS = 12;
    public static final int SNARE_WARN = 20;
    public static final double SNARE_RADIUS = 1.5;
    /** Preso por 4 s: a Suprema não encurta. */
    public static final int SNARE_TICKS = 80;
    public static final int THORN_WARN = 15;
    public static final double THORN_RADIUS = 1.0;
    public static final double ESCAPE_DISTANCE = 4.0;

    private final Set<BlockPos> roots = new HashSet<>();
    private final Map<UUID, Vec3> marks = new HashMap<>();

    @Override
    public Element element() {
        return Element.MATA;
    }

    @Override
    public void start(CucaFight fight) {
        for (int i = 0; i < CLUSTERS; i++) {
            BlockPos spot = fight.randomSpot(4, 15);
            if (spot == null) continue;
            Direction dir = Direction.from2DDataValue(fight.cuca().getRandom().nextInt(4));
            int length = 2 + fight.cuca().getRandom().nextInt(2);
            for (int k = 0; k < length; k++) grow(fight, spot.relative(dir, k));
        }
        fight.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.5f, 0.5f);
    }

    /** Uma raiz brota em {@code pos}, se ninguém está ali. */
    public boolean grow(CucaFight fight, BlockPos pos) {
        AABB cell = new AABB(pos).inflate(0.4);
        if (fight.cuca().getBoundingBox().intersects(cell)) return false;
        for (ServerPlayer p : fight.fighters()) {
            if (p.getBoundingBox().intersects(cell)) return false;
        }
        if (!fight.place(pos, Blocks.MANGROVE_ROOTS.defaultBlockState())) return false;
        roots.add(pos.immutable());
        return true;
    }

    public Set<BlockPos> roots() {
        return roots;
    }

    /** Encostado numa raiz (de lado ou em cima). */
    public boolean touching(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(0.25, 0.1, 0.25);
        for (BlockPos pos : roots) {
            if (box.intersects(new AABB(pos))) return true;
        }
        return false;
    }

    @Override
    public void tick(CucaFight fight) {
        if (fight.age() % CucaFight.HAZARD_INTERVAL != 0) return;
        for (ServerPlayer p : fight.fighters()) {
            if (touching(p)) CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.SCORCH);
        }
    }

    @Override
    public void attack(CucaFight fight, ServerPlayer target, boolean second) {
        if (second) thorns(fight);
        else snare(fight, target);
    }

    /** Raízes sobem onde {@code target} está: golpe comum e 4 s preso para quem não saiu. */
    public void snare(CucaFight fight, ServerPlayer target) {
        Vec3 at = target.position();
        fight.sound(SoundEvents.ROOTED_DIRT_BREAK, 2f, 0.8f);
        fight.schedule(SNARE_WARN, left -> fight.fx(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()),
                at.add(0, 0.2, 0), 6, SNARE_RADIUS * 0.6, 0.1, 0.0), () -> {
            fight.fx(ParticleTypes.COMPOSTER, at.add(0, 0.8, 0), 40, 0.8, 0.8, 0.0);
            for (ServerPlayer p : fight.fighters()) {
                if (p.position().distanceTo(at) <= SNARE_RADIUS) {
                    CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.COMMON);
                    p.addEffect(new MobEffectInstance(ModEffects.SPELLBOUND, SNARE_TICKS, 0));
                    CucaFight.shove(p, Vec3.ZERO);
                }
            }
        });
    }

    /** Espinhos brotam sob os pés de cada um: golpe forte em quem ainda está em cima de uma das marcas. */
    public void thorns(CucaFight fight) {
        List<Vec3> spots = new ArrayList<>();
        for (ServerPlayer p : fight.fighters()) spots.add(new Vec3(p.getX(), Math.max(fight.floorY(), Math.min(p.getY(), fight.floorY() + 1)), p.getZ()));
        fight.sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5f, 1.4f);
        fight.schedule(THORN_WARN, left -> {
            for (Vec3 at : spots) fight.fx(ParticleTypes.CRIT, at.add(0, 0.1, 0), 4, THORN_RADIUS * 0.5, 0.05, 0.0);
        }, () -> {
            fight.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2f, 0.7f);
            for (Vec3 at : spots) fight.fx(ParticleTypes.SWEEP_ATTACK, at.add(0, 0.6, 0), 3, 0.4, 0.3, 0.0);
            for (ServerPlayer p : fight.fighters()) {
                for (Vec3 at : spots) {
                    if (Math.abs(p.getY() - at.y) <= 1.5 && CucaFight.horizontalDistance(p.position(), at) <= THORN_RADIUS) {
                        CucaMagic.hit(p, fight.cuca(), CucaMagic.Strength.STRONG);
                        break; // um golpe só, mesmo em cima de duas marcas
                    }
                }
            }
        });
    }

    public Map<UUID, Vec3> marks() {
        return marks;
    }

    @Override
    public void lethalWarn(CucaFight fight) {
        marks.clear();
        for (ServerPlayer p : fight.fighters()) marks.put(p.getUUID(), p.position());
    }

    @Override
    public void lethalTick(CucaFight fight, int ticksLeft) {
        double radius = 0.5 + ESCAPE_DISTANCE * ticksLeft / CucaFight.LETHAL_WARN_TICKS;
        for (Vec3 at : marks.values()) {
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4 + ticksLeft * 0.2;
                fight.fx(ParticleTypes.COMPOSTER, at.add(Math.cos(a) * radius, 0.3, Math.sin(a) * radius), 1, 0, 0.1, 0.0);
            }
        }
        if (ticksLeft % 20 == 0) fight.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.5f, 0.4f);
    }

    @Override
    public boolean escapes(CucaFight fight, ServerPlayer player) {
        Vec3 mark = marks.get(player.getUUID());
        return mark == null || player.position().distanceTo(mark) >= ESCAPE_DISTANCE;
    }

    @Override
    public void lethalEnd(CucaFight fight) {
        for (Vec3 at : marks.values()) {
            fight.fx(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), at.add(0, 1, 0), 120, 1.2, 1.0, 0.0);
        }
        fight.sound(SoundEvents.EVOKER_FANGS_ATTACK, 3f, 0.4f);
        marks.clear();
    }

    @Override
    public void end(CucaFight fight) {
        roots.clear();
        marks.clear();
    }
}
