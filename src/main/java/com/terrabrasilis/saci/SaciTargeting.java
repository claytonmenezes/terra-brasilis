package com.terrabrasilis.saci;

import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;

/** Quem o Saci persegue: jogadores vivos em sobrevivência/aventura que não usam o gorro. */
public final class SaciTargeting {
    /** Detecta o gorro equipado; trocado pela integração Curios (Task 10). */
    static Predicate<Player> wearingHat = p -> false;

    private SaciTargeting() {}

    public static boolean isValidTarget(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && !wearingHat.test(p);
    }
}
