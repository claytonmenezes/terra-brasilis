package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Renderer do Boitatá: olhos, rachaduras e chamas brilham no escuro ({@code textures/entity/boitata_glowmask.png}). */
public class BoitataRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<BoitataEntity, R> {
    public BoitataRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.BOITATA.get());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
