package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Renderer do Curupira (modelo e animações GeckoLib). */
public class CurupiraRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<CurupiraEntity, R> {
    public CurupiraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.CURUPIRA.get());
    }
}
