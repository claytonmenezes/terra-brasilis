package com.terrabrasilis.saci;

/** Máquina de estados do Saci: chegar → roubar → fugir → sumir; capturado vira servo (SERVANT, RECOVER, AWAY). */
public enum SaciState {
    APPROACH, STEAL, FLEE, VANISH, SERVANT, RECOVER, AWAY;

    public static SaciState byId(int id) {
        SaciState[] values = values();
        return id >= 0 && id < values.length ? values[id] : APPROACH;
    }
}
