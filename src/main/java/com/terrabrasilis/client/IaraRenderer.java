package com.terrabrasilis.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;

/**
 * Renderer da Iara (modelo e animações GeckoLib escolhidos pelo estado). Nadando, o corpo inteiro deita de bruços
 * e acompanha a inclinação do nado, como o jogador nadando — rotação no osso raiz da animação não aparece no jogo.
 */
public class IaraRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<IaraEntity, R> {
    private static final DataTicket<Float> SWIM_AMOUNT = DataTicket.create("terrabrasilis_iara_swim", Float.class);
    private static final DataTicket<Float> SWIM_PITCH = DataTicket.create("terrabrasilis_iara_pitch", Float.class);
    /** Altura (em blocos) do eixo em volta do qual ela deita: o meio do corpo. */
    private static final float TILT_PIVOT = 0.7f;

    public IaraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ModEntities.IARA.get());
        // modelo de ~33 px de altura desenhado a 80% → ~1,65 bloco, próximo da caixa de 1,4
        withScale(0.8f);
    }

    @Override
    public void captureDefaultRenderState(IaraEntity iara, Void relatedObject, R state, float partialTick) {
        super.captureDefaultRenderState(iara, relatedObject, state, partialTick);
        state.addGeckolibData(SWIM_AMOUNT, iara.getSwimAmount(partialTick));
        state.addGeckolibData(SWIM_PITCH, Mth.lerp(partialTick, iara.xRotO, iara.getXRot()));
    }

    @Override
    protected void applyRotations(RenderPassInfo<R> renderPassInfo, PoseStack poseStack, float nativeScale) {
        super.applyRotations(renderPassInfo, poseStack, nativeScale);
        R state = renderPassInfo.renderState();
        float swim = state.getOrDefaultGeckolibData(SWIM_AMOUNT, 0f);
        if (swim <= 0f) return;
        float pitch = state.getOrDefaultGeckolibData(SWIM_PITCH, 0f);
        // como o jogador nadando: −90° deita de bruços com a cabeça para a frente; xRot negativo = subindo
        poseStack.translate(0, TILT_PIVOT, 0);
        poseStack.rotateDegrees(Axis.XP, swim * (-90f - pitch));
        poseStack.translate(0, -TILT_PIVOT, 0);
    }
}
