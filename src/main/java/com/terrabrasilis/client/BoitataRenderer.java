package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.AABB;

/** Renderer do Boitatá: olhos, rachaduras e chamas brilham no escuro ({@code textures/entity/boitata_glowmask.png}). */
public class BoitataRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<BoitataEntity, R> {
    /** Escala do modelo: 2× deixa a serpente com ~18 blocos e o corpo grosso como um tronco. */
    public static final float SCALE = 2.0f;
    /** O corpo se estende muito além da caixa de colisão: amplia a caixa de recorte para o rabo não sumir. */
    private static final double CULL_MARGIN = 18.0;

    public BoitataRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.BOITATA.get());
        withScale(SCALE);
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    protected AABB getBoundingBoxForCulling(BoitataEntity entity, float partialTick) {
        return super.getBoundingBoxForCulling(entity, partialTick).inflate(CULL_MARGIN);
    }

    @Override
    public void captureDefaultRenderState(BoitataEntity boitata, Void data, R state, float partialTick) {
        super.captureDefaultRenderState(boitata, data, state, partialTick);
        GuideSceneClock.apply(boitata, state);
    }
}
