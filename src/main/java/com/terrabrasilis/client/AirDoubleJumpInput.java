package com.terrabrasilis.client;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.network.DoubleJumpPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Pulo duplo da armadura do ar (sem tecla nova): apertar pular de novo já no ar pede o pulo ao servidor, que valida tudo.
 * O impulso também é aplicado aqui na hora (previsão do cliente), para o pulo não esperar a volta do pacote.
 */
public final class AirDoubleJumpInput {
    private static boolean jumpWasDown;
    private static boolean wasAirborne;
    private static boolean usedThisAirtime;

    private AirDoubleJumpInput() {}

    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            jumpWasDown = wasAirborne = usedThisAirtime = false;
            return;
        }
        boolean jumpDown = mc.options.keyJump.isDown();
        boolean pressed = jumpDown && !jumpWasDown; // borda de subida: solto no tick anterior, apertado agora
        jumpWasDown = jumpDown;
        boolean airborne = !player.onGround();
        // o aperto que tira o jogador do chão não conta: ele já tinha de estar no ar no tick anterior
        boolean airborneBefore = wasAirborne;
        wasAirborne = airborne;
        if (!airborne) {
            usedThisAirtime = false;
            return;
        }
        if (!pressed || !airborneBefore || usedThisAirtime || mc.gui.screen() != null) return;
        // criativo: o duplo toque no pulo liga o voo do vanilla; não interferir
        if (player.getAbilities().mayfly || player.isInWater() || player.isInLava() || player.isFallFlying()
                || player.isPassenger() || !AirPowers.hasFullSet(player)) return;
        usedThisAirtime = true;
        AirPowers.applyDoubleJump(player);
        ClientPacketDistributor.sendToServer(DoubleJumpPayload.INSTANCE);
    }
}
