package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.cuca.CucaEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Renderer da Cuca (GeckoLib). Olhos, goela e a brasa do cajado brilham no escuro. */
public class CucaRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<CucaEntity, R> {
    public CucaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.CUCA.get());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void captureDefaultRenderState(CucaEntity cuca, Void data, R state, float partialTick) {
        super.captureDefaultRenderState(cuca, data, state, partialTick);
        GuideSceneClock.apply(cuca, state);
    }
}
