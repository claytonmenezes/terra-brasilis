package com.terrabrasilis.boitata;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.entity.PartEntity;
import org.jspecify.annotations.Nullable;

/**
 * Pedaço da hitbox do Boitatá (como as partes do Ender Dragon): a cobra tem ~18 blocos, então a cabeça e cada
 * par de gomos ganham uma caixa própria. Não é salva nem sincronizada à parte; o Boitatá a reposiciona a cada tick
 * e todo dano recebido vai para ele.
 */
public class BoitataPart extends PartEntity<BoitataEntity> {
    private final EntityDimensions size;

    public BoitataPart(BoitataEntity parent, float width, float height) {
        super(parent);
        this.size = EntityDimensions.scalable(width, height);
        refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean isPickable() {
        return !getParent().isLeaving();
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return !isInvulnerableToBase(source) && getParent().hurtServer(level, source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
