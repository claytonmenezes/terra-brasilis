package com.terrabrasilis.command;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.matinta.MatintaVisits;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Comando de depuração, só para operadores: {@code /terrabrasilis matinta visit} faz a Matinta visitar quem o executa
 * agora, sem depender do sorteio da noite (ainda precisa ser noite para ela não ir embora em seguida).
 */
@EventBusSubscriber(modid = TerraBrasilis.MOD_ID)
public final class MatintaCommand {
    private MatintaCommand() {}

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("terrabrasilis")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("matinta").then(Commands.literal("visit").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    if (MatintaVisits.startVisit(player).isEmpty()) {
                        ctx.getSource().sendFailure(Component.literal("Sem poleiro a céu aberto por perto para a Matinta pousar"));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("A Matinta pousou por perto"), false);
                    return 1;
                }))));
    }
}
