package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.matinta.MatintaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer da Matinta Pereira: dois modelos GeckoLib escolhidos pelo estado — o pássaro escuro (pousada e indo embora)
 * e a velha encurvada com asas (cobrando e lutando). As animações das duas formas ficam no mesmo arquivo
 * ({@code matinta.animation.json}), com nomes próprios para cada forma.
 */
public class MatintaRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<MatintaEntity, R> {
    private static final DataTicket<Boolean> BIRD = DataTicket.create("terrabrasilis_matinta_bird", Boolean.class);
    private static final Identifier BIRD_MODEL = TerraBrasilis.id("entity/matinta_bird");
    private static final Identifier CRONE_MODEL = TerraBrasilis.id("entity/matinta_crone");
    private static final Identifier BIRD_TEXTURE = TerraBrasilis.id("textures/entity/matinta_bird.png");
    private static final Identifier CRONE_TEXTURE = TerraBrasilis.id("textures/entity/matinta_crone.png");

    public MatintaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<MatintaEntity>(TerraBrasilis.id("matinta")) {
            @Override
            public Identifier getModelResource(GeoRenderState state) {
                return state.getOrDefaultGeckolibData(BIRD, false) ? BIRD_MODEL : CRONE_MODEL;
            }

            @Override
            public Identifier getTextureResource(GeoRenderState state) {
                return state.getOrDefaultGeckolibData(BIRD, false) ? BIRD_TEXTURE : CRONE_TEXTURE;
            }
        });
        // os olhos brilham no escuro (textures/entity/matinta_*_glowmask.png)
        withRenderLayer(new com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void captureDefaultRenderState(MatintaEntity matinta, Void relatedObject, R state, float partialTick) {
        super.captureDefaultRenderState(matinta, relatedObject, state, partialTick);
        GuideSceneClock.apply(matinta, state);
        state.addGeckolibData(BIRD, matinta.getState().isBird());
    }
}
