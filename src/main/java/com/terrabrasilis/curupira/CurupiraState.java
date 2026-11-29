package com.terrabrasilis.curupira;

/** O que o Curupira está fazendo. */
public enum CurupiraState {
    /** Escondido (não usado em entidade viva: ele só existe quando aparece). */
    HIDDEN,
    /** Desconfiado: apareceu, a barra de ira de quem chega de mãos vazias enche. */
    WARY,
    /** Lutando. */
    FIGHTING,
    /** Indo embora (aceitou a oferenda ou ficou sozinho). */
    LEAVING;

    public static CurupiraState byName(String name) {
        for (CurupiraState s : values()) if (s.name().equals(name)) return s;
        return WARY;
    }
}
