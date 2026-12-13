package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.geckolib.renderer.base.GeoRenderState;
import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Renderer do Curupira (GeckoLib). Cabelo de fogo brilha; camuflado entre as folhas, fica quase transparente. */
public class CurupiraRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<CurupiraEntity, R> {
    /** Transparência camuflado (0–255). */
    private static final int CAMOUFLAGE_ALPHA = 38;

    public CurupiraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.CURUPIRA.get());
        // cabelo de fogo e olhos brilham no escuro (textures/entity/curupira_glowmask.png)
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public int getRenderColor(CurupiraEntity curupira, Void relatedObject, float partialTick) {
        int color = super.getRenderColor(curupira, relatedObject, partialTick);
        return curupira.isCamouflaged() ? ARGB.color(CAMOUFLAGE_ALPHA, color) : color;
    }

    @Override
    public RenderType getRenderType(R state, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    public void captureDefaultRenderState(CurupiraEntity curupira, Void data, R state, float partialTick) {
        super.captureDefaultRenderState(curupira, data, state, partialTick);
        GuideSceneClock.apply(curupira, state);
    }
}
