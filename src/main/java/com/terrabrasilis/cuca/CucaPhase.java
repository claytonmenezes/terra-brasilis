package com.terrabrasilis.cuca;

import com.terrabrasilis.elemento.Element;
import net.minecraft.server.level.ServerPlayer;

/**
 * Uma fase da luta: o perigo do salão, dois ataques comuns e o ataque anunciado que mata quem não escapa. Os blocos
 * que a fase cria passam por {@link CucaFight#place} e somem sozinhos na troca de fase.
 */
public interface CucaPhase {
    Element element();

    /** Liga o perigo do salão. */
    void start(CucaFight fight);

    /** Todo tick enquanto a fase dura. */
    void tick(CucaFight fight);

    /** A fase acabou (os blocos dela o próprio salão limpa). */
    void end(CucaFight fight);

    /** Um dos dois ataques comuns em {@code target}. */
    void attack(CucaFight fight, ServerPlayer target, boolean second);

    /** Começa o aviso do ataque que mata. */
    void lethalWarn(CucaFight fight);

    /** Todo tick do aviso ({@code ticksLeft} até fechar). */
    void lethalTick(CucaFight fight, int ticksLeft);

    /** Quem cumpre a condição de escape não leva nada. */
    boolean escapes(CucaFight fight, ServerPlayer player);

    /** O ataque fechou: efeitos e limpeza. */
    void lethalEnd(CucaFight fight);

    default int lullabyInterval() {
        return CucaFight.LULLABY_INTERVAL;
    }

    default int teleportInterval() {
        return CucaFight.TELEPORT_INTERVAL;
    }
}
