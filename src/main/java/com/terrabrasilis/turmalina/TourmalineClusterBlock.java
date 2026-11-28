package com.terrabrasilis.turmalina;

import net.minecraft.world.level.block.AmethystClusterBlock;

/** Cristal de Turmalina: nasce no fundo dos rios (pode ficar submerso, como o cristal de ametista) e brilha um pouco. */
public class TourmalineClusterBlock extends AmethystClusterBlock {
    /** Altura 7 e recuo 3, como o cristal de ametista. */
    public TourmalineClusterBlock(Properties properties) {
        super(7.0f, 3.0f, properties);
    }
}
