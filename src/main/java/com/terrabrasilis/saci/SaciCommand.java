package com.terrabrasilis.saci;

/** Ordens que o dono dá ao Saci servo. */
public enum SaciCommand {
    FOLLOW, STAY, PRANK, GATHER, ATTACK, BOTTLE;

    /** O Atacar existe só para avisar que o Saci não machuca ninguém. */
    public boolean selectable() {
        return this != ATTACK;
    }

    public String translationKey() {
        return "saci.command.terrabrasilis." + name().toLowerCase();
    }

    public static SaciCommand byName(String name) {
        for (SaciCommand c : values()) {
            if (c.name().equals(name)) return c;
        }
        return STAY;
    }
}
