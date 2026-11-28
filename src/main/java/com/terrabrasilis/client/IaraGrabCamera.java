package com.terrabrasilis.client;

import com.terrabrasilis.iara.IaraEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Agarrado pela Iara, a câmera vai sozinha para a terceira pessoa (vista de trás, o F5) para o jogador ver quem o
 * puxa para o fundo; solto, volta à câmera que ele usava. Se ele mudar a câmera durante o agarrão, a escolha dele fica.
 */
public final class IaraGrabCamera {
    /** Raio de busca da Iara que agarra (o agarrado fica a ~2 blocos dela). */
    private static final double SEARCH = 8.0;
    /** Câmera de antes do agarrão; nulo = não fomos nós que trocamos. */
    private static @Nullable CameraType before;

    private IaraGrabCamera() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        boolean grabbed = player != null && mc.level != null && !mc.level.getEntitiesOfClass(IaraEntity.class,
                player.getBoundingBox().inflate(SEARCH), iara -> iara.getGrabbedId() == player.getId()).isEmpty();
        if (grabbed && before == null) {
            before = mc.options.getCameraType();
            if (before.isFirstPerson()) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!grabbed && before != null) {
            // só desfaz se a câmera ainda é a que pusemos
            if (before.isFirstPerson() && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                mc.options.setCameraType(before);
            }
            before = null;
        }
    }
}
