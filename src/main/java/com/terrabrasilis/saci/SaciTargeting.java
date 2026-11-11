package com.terrabrasilis.saci;

import net.minecraft.world.entity.player.Player;

/** Quem o Saci persegue: jogadores vivos em sobrevivência/aventura que não usam o gorro. */
public final class SaciTargeting {
    private SaciTargeting() {}

    public static boolean isValidTarget(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && !SaciHat.isWearing(p);
    }
}
