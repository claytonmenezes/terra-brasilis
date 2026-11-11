package com.terrabrasilis.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Desenha o Gorro do Saci (slot Curios "head") preso à cabeça. Usa o mesmo caminho do vanilla para itens no
 * slot de capacete (como uma abóbora): o modelo 3D do item ({@code models/item/saci_hat_in_hand.json},
 * contexto {@code HEAD}) posicionado pelo {@link CustomHeadLayer}. Assim o gorro fica igual nos dois slots;
 * com um capacete equipado, ele é aumentado para ficar por cima.
 */
public class SaciHatCurioRenderer implements ICurioRenderer {
    /** Capacete = cabeça + 1 px de cada lado (10/8); um pouco mais para o gorro ficar por fora. */
    private static final float HELMET_SCALE = 1.2f;
    private final ItemStackRenderState itemState = new ItemStackRenderState();

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack, SubmitNodeCollector collector, int light,
            S renderState, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yRot, float xRot) {
        M model = parent.getModel();
        if (!(model instanceof HeadedModel headed)) {
            return;
        }
        context.getItemModelResolver().updateForLiving(itemState, stack, ItemDisplayContext.HEAD, slotContext.entity());
        if (itemState.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        model.root().translateAndRotate(poseStack);
        headed.translateToHead(poseStack);
        if (!slotContext.entity().getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            // há um capacete: aumenta o gorro a partir do pescoço para ele ficar por cima, cobrindo o capacete
            poseStack.scale(HELMET_SCALE, HELMET_SCALE, HELMET_SCALE);
        }
        CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
        itemState.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
