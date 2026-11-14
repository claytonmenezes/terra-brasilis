package com.terrabrasilis.iara;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** O canto audível: uma melodia de flauta e sinos tocada nota a nota, com notas musicais sobre a cabeça. */
public final class IaraSong {
    /** Alturas (pitch) da melodia, em loop. */
    public static final float[] MELODY = {0.94f, 1.12f, 1.26f, 1.12f, 0.94f, 0.84f, 0.94f, 1.41f};
    public static final int TICKS_PER_NOTE = 10;

    private IaraSong() {}

    static void tick(ServerLevel level, IaraEntity iara) {
        if (iara.tickCount % TICKS_PER_NOTE != 0) return;
        int i = (iara.tickCount / TICKS_PER_NOTE) % MELODY.length;
        var sound = i % 4 == 3 ? SoundEvents.NOTE_BLOCK_CHIME : SoundEvents.NOTE_BLOCK_FLUTE;
        level.playSound(null, iara.getX(), iara.getEyeY(), iara.getZ(), sound, SoundSource.HOSTILE, 2.0f, MELODY[i]);
        level.sendParticles(ParticleTypes.NOTE, iara.getX(), iara.getEyeY() + 0.6, iara.getZ(), 1, 0.3, 0.1, 0.3, i / 24.0);
    }
}
