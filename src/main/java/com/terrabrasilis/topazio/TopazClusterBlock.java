package com.terrabrasilis.topazio;

import net.minecraft.world.level.block.AmethystClusterBlock;

/** Cristal de Topázio: cresce na face da rocha (direcional, como o cristal de ametista) e brilha um pouco. */
public class TopazClusterBlock extends AmethystClusterBlock {
    /** Altura 7 e recuo 3, como o cristal de ametista. */
    public TopazClusterBlock(Properties properties) {
        super(7.0f, 3.0f, properties);
    }
}
