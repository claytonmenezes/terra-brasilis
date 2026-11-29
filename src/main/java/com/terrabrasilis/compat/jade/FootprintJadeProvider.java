package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Pegada do Curupira: "Aponta para longe do Curupira" — quem não conhece a lenda aprende jogando. */
public enum FootprintJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("footprint");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.add(JadeText.footprint());
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
