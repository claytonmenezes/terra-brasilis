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
        // modelo de ~33 px de altura desenhado a 80% → ~1,65 bloco, próximo da caixa de 1,4
        withScale(0.8f);
    }
}
