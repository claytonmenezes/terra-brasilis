package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.cuca.CucaEntity;
import com.terrabrasilis.cuca.CucaState;
import com.terrabrasilis.elemento.Element;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer da Cuca (GeckoLib). Dormindo, os olhos estão fechados e nada brilha (cuca.png); lutando, a textura é a da
 * fase (cuca_fire/water/mata/air.png): olhos, goela, pulseiras e a brasa do cajado acendem na cor do elemento, e a
 * máscara de brilho de cada textura (…_glowmask.png) acompanha.
 */
public class CucaRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<CucaEntity, R> {
    /** Nome do elemento da fase, ou vazio quando ela dorme. */
    private static final DataTicket<String> PHASE = DataTicket.create("terrabrasilis_cuca_phase", String.class);
    private static final Map<String, Identifier> PHASE_TEXTURES = new HashMap<>();

    static {
        for (Element e : Element.values()) {
            PHASE_TEXTURES.put(e.getSerializedName(), TerraBrasilis.id("textures/entity/cuca_" + e.getSerializedName() + ".png"));
        }
    }

    public CucaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<CucaEntity>(TerraBrasilis.id("cuca")) {
            @Override
            public Identifier getTextureResource(GeoRenderState state) {
                Identifier phase = PHASE_TEXTURES.get(state.getOrDefaultGeckolibData(PHASE, ""));
                return phase == null ? super.getTextureResource(state) : phase;
            }
        });
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void captureDefaultRenderState(CucaEntity cuca, Void data, R state, float partialTick) {
        super.captureDefaultRenderState(cuca, data, state, partialTick);
        GuideSceneClock.apply(cuca, state);
        state.addGeckolibData(PHASE, cuca.getState() == CucaState.FIGHTING ? cuca.phase().getSerializedName() : "");
    }

    /** A morte dela é a animação "death": nada de tombar de lado como bicho comum. */
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }
}
