package com.terrabrasilis.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;

/**
 * Relógio das criaturas desenhadas fora do mundo (as cenas 3D do Almanaque).
 *
 * <p>O GeckoLib anima pela idade da entidade ({@code tickCount + partialTick}). Numa cena do guia a entidade nunca
 * recebe tick: a idade fica presa entre dois ticks e a animação treme, voltando ao começo a cada tick. Para essas
 * entidades a idade passa a vir do relógio do sistema, e a animação corre lisa.
 */
public final class GuideSceneClock {
    /** Volta ao zero a cada dez minutos para o float não perder precisão. */
    private static final long WRAP_MILLIS = 600_000L;

    private GuideSceneClock() {}

    /** Chamar em {@code captureDefaultRenderState}, depois do {@code super}. */
    public static void apply(Entity entity, EntityRenderState state) {
        if (entity.level() != Minecraft.getInstance().level) {
            state.ageInTicks = (Util.getMillis() % WRAP_MILLIS) / 50f;
        }
    }
}
