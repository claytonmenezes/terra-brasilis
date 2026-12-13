package com.terrabrasilis.boitata.goal;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.boitata.BoitataFireball;
import java.util.EnumSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** De longe (> 4 blocos) e com o alvo à vista: ergue a cabeça e cospe fogo a cada 3 s (1,5 s enfurecido). */
public class BoitataSpitGoal extends Goal {
    public static final int SPIT_INTERVAL = 60;
    public static final int SPIT_INTERVAL_ENRAGED = 30;
    public static final double MIN_DISTANCE = 4.0;

    private final BoitataEntity boitata;
    private int cooldown;

    public BoitataSpitGoal(BoitataEntity boitata) {
        this.boitata = boitata;
        setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = boitata.getTarget();
        return target != null && target.isAlive() && !boitata.isLeaving()
                && boitata.distanceTo(target) > MIN_DISTANCE && boitata.hasLineOfSight(target);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = boitata.getTarget();
        if (target == null) return;
        boitata.getLookControl().setLookAt(target, 30f, 30f);
        if (--cooldown > 0) return;
        cooldown = boitata.isEnraged() ? SPIT_INTERVAL_ENRAGED : SPIT_INTERVAL;
        boitata.triggerAnim("action", "raise_spit");
        boitata.playSound(SoundEvents.BLAZE_SHOOT, 1.0f, 0.6f);
        BoitataFireball.shoot(boitata, target);
    }
}
