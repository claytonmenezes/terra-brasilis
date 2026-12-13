package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.saci.SaciEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Renderer do Saci: sem o gorro (tomado pela peneira), os ossos do gorro não são desenhados. */
public class SaciRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<SaciEntity, R> {
    private static final DataTicket<Boolean> HATLESS = DataTicket.create("terrabrasilis_saci_hatless", Boolean.class);

    public SaciRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.SACI.get());
        // modelo em proporção de jogador (30 px de altura) desenhado a 75% → cabe na caixa de 1,4 bloco
        withScale(0.75f);
        // olhos e brasa do cachimbo brilham no escuro (textures/entity/saci_glowmask.png)
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void captureDefaultRenderState(SaciEntity saci, Void data, R state, float partialTick) {
        super.captureDefaultRenderState(saci, data, state, partialTick);
        GuideSceneClock.apply(saci, state);
        state.addGeckolibData(HATLESS, !saci.hasHat());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> info, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(info, snapshots);
        if (info.getOrDefaultGeckolibData(HATLESS, false)) {
            snapshots.ifPresent("hat", bone -> bone.skipRender(true).skipChildrenRender(true));
        }
    }
}
