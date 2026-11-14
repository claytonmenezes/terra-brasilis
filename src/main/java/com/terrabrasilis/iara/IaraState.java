package com.terrabrasilis.iara;

/** Estados da Iara (salvos pelo nome). */
public enum IaraState {
    /** Na pedra da margem, penteando os cabelos e cantando. */
    SEATED,
    /** Segurando um jogador e afundando com ele (não é salvo: carrega como RETURNING). */
    GRABBING,
    /** Nadando e atacando debaixo d'água; não canta. */
    FIGHTING,
    /** Voltando para a pedra. */
    RETURNING,
    /** Mergulhando para ir embora (meia-noite). */
    LEAVING;

    public static IaraState byName(String name) {
        for (IaraState s : values()) if (s.name().equals(name)) return s;
        return SEATED;
    }
}
