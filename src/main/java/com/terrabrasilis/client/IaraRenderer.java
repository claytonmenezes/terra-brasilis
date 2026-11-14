package com.terrabrasilis.client;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Renderer da Iara (modelo e animações GeckoLib escolhidos pelo estado). */
public class IaraRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<IaraEntity, R> {
    public IaraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.IARA.get());
    }
}
