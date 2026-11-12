package com.terrabrasilis.saci;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** Validação e execução, no servidor, das ordens que o dono dá ao Saci servo. */
public final class SaciCommands {
    /** Alcance (blocos) do alvo do Apronta, contado a partir do dono. */
    public static final double PRANK_RANGE = 24;

    private SaciCommands() {}

    public enum Result {
        OK, NO_HAT, TOO_FAR, IN_BOTTLE, AWAY, NO_BOTTLE, NO_TARGET, REFUSED;

        public String messageKey() {
            return "message.terrabrasilis.saci." + name().toLowerCase();
        }
    }

    /** Valida e aplica a ordem. Quem manda precisa estar com o gorro ligado na cabeça. */
    public static Result execute(ServerPlayer player, SaciCommand command, int targetId) {
        UUID id = SaciBinding.wornSaci(player).orElse(null);
        if (id == null) return Result.NO_HAT;
        if (command == SaciCommand.ATTACK) return Result.REFUSED;
        if (!(player.level() instanceof ServerLevel level) || !(level.getEntity(id) instanceof SaciEntity saci)
                || !saci.isAlive() || !saci.isServant()) {
            return SaciBottleItem.carriesBottleOf(player, id) ? Result.IN_BOTTLE : Result.TOO_FAR;
        }
        if (saci.getState() == SaciState.AWAY) return Result.AWAY;
        saci.servant().recordOwner(player); // antes da ordem: a reavaliação do dono não a desfaz
        switch (command) {
            case FOLLOW, STAY -> {
                saci.servant().setCommand(command);
                return Result.OK;
            }
            case PRANK -> {
                Entity target = level.getEntity(targetId);
                if (target == null || !validTarget(player, saci, target)) return Result.NO_TARGET;
                saci.servant().startPrank(target.getUUID(), level.getGameTime());
                return Result.OK;
            }
            case BOTTLE -> {
                if (!SaciBottleItem.hasEmptyBottle(player)) return Result.NO_BOTTLE;
                return SaciBottleItem.store(player, saci).isEmpty() ? Result.NO_BOTTLE : Result.OK;
            }
            case GATHER -> {
                saci.servant().setCommand(SaciCommand.GATHER);
                return Result.OK;
            }
            default -> {
                return Result.REFUSED;
            }
        }
    }

    /** Alvo válido do Apronta: um bicho (não jogador, não o Saci, não domado pelo dono) a até 24 blocos do dono e à vista. */
    public static boolean validTarget(ServerPlayer owner, SaciEntity saci, Entity target) {
        if (!(target instanceof Mob) || target == saci || target == owner || !target.isAlive()) return false;
        if (target instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerReference() == null ? null : pet.getOwnerReference().getUUID())) {
            return false;
        }
        return target.distanceToSqr(owner) <= PRANK_RANGE * PRANK_RANGE && owner.hasLineOfSight(target);
    }

    /** Como {@link #feedback(ServerPlayer, SaciCommand, Result)}, com o nome do alvo para o "foi aprontar com ...". */
    public static void feedback(ServerPlayer player, SaciCommand command, Result result, @Nullable Component targetName) {
        if (command == SaciCommand.PRANK && result == Result.OK && targetName != null) {
            player.sendOverlayMessage(Component.translatable("message.terrabrasilis.saci.prank_ok", targetName));
            return;
        }
        feedback(player, command, result);
    }

    /** Mostra o resultado na barra de ação. */
    public static void feedback(ServerPlayer player, SaciCommand command, Result result) {
        String key = result == Result.OK ? command.translationKey()
                : command == SaciCommand.ATTACK && result == Result.REFUSED ? "message.terrabrasilis.saci.attack_refused"
                : result.messageKey();
        player.sendOverlayMessage(Component.translatable(key));
    }
}
