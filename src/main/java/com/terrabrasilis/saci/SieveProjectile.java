package com.terrabrasilis.saci;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Peneira arremessada: se acertar o Saci, captura-o; senão cai no chão como item. */
public class SieveProjectile extends ThrowableItemProjectile {
    public SieveProjectile(EntityType<? extends SieveProjectile> type, Level level) {
        super(type, level);
    }

    public SieveProjectile(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.SIEVE.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SIEVE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        if (result instanceof EntityHitResult hit && hit.getEntity() instanceof SaciEntity saci && saci.isAlive() && !saci.isServant()) {
            saci.capture(server);
        } else {
            spawnAtLocation(server, new ItemStack(ModItems.SIEVE.get()));
        }
        discard();
    }
}
