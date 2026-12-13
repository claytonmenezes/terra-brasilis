package com.terrabrasilis.network;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.saci.DashLogic;
import com.terrabrasilis.saci.SaciCommands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetwork {
    private ModNetwork() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(DashPayload.TYPE, DashPayload.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer player) DashLogic.tryDash(player);
                }));
        registrar.playToServer(DoubleJumpPayload.TYPE, DoubleJumpPayload.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer player) AirPowers.tryDoubleJump(player);
                }));
        registrar.playToServer(SaciCommandPayload.TYPE, SaciCommandPayload.STREAM_CODEC, (payload, ctx) ->
                ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer player) {
                        SaciCommands.feedback(player, payload.command(), SaciCommands.execute(player, payload.command(), payload.targetId()),
                                player.level().getEntity(payload.targetId()) == null ? null : player.level().getEntity(payload.targetId()).getDisplayName());
                    }
                }));
    }
}
