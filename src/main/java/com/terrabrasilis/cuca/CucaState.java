package com.terrabrasilis.cuca;

/** Em que pé está a Cuca de um covil. */
public enum CucaState {
    /** Dormindo ao lado do caldeirão: não leva dano, não é alvo. */
    SLEEPING,
    /** Acordada pela Bússola da Cuca: a luta está em curso e o salão está trancado. */
    FIGHTING,
    /** Vencida: este covil não tem mais Cuca. */
    DEFEATED;

    public static CucaState byName(String name) {
        for (CucaState s : values()) if (s.name().equals(name)) return s;
        return SLEEPING;
    }
}
