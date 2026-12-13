package com.terrabrasilis.matinta;

/** O que a Matinta Pereira está fazendo; a forma (pássaro ou velha) vem daqui. */
public enum MatintaState {
    /** Pássaro pousado, assobiando de noite perto de quem ela visita. */
    PERCHED,
    /** Velha encurvada que veio cobrar o fumo prometido. */
    COLLECTING,
    /** Bruxa alada lutando. */
    FIGHTING,
    /** Pássaro voando embora. */
    LEAVING;

    /** Pousada ou indo embora, ela é um pássaro; cobrando ou lutando, é a velha. */
    public boolean isBird() {
        return this == PERCHED || this == LEAVING;
    }

    public static MatintaState byName(String name) {
        for (MatintaState s : values()) if (s.name().equals(name)) return s;
        return COLLECTING;
    }
}
