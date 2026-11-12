package com.terrabrasilis.boitata;

import com.terrabrasilis.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Cuspe do Boitatá: bola de fogo pequena que incendeia quem acerta, mas não o bloco (ele protege a mata). */
public class BoitataFireball extends SmallFireball {
    public static final double SPEED = 0.6;

    public BoitataFireball(EntityType<? extends BoitataFireball> type, Level level) {
        super(type, level);
    }

    /** Cria a bola de fogo saindo da cabeça do dono, em direção ao alvo. */
    public static BoitataFireball shoot(LivingEntity owner, LivingEntity target) {
        BoitataFireball ball = new BoitataFireball(ModEntities.BOITATA_FIREBALL.get(), owner.level());
        ball.setOwner(owner);
        ball.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
        Vec3 dir = new Vec3(target.getX() - owner.getX(), target.getY(0.5) - owner.getEyeY(), target.getZ() - owner.getZ());
        ball.setDeltaMovement(dir.normalize().scale(SPEED));
        owner.level().addFreshEntity(ball);
        return ball;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // não incendeia o bloco atingido
    }
}
