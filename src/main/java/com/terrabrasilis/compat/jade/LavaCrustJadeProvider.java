package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.LavaCrustBlock;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Crosta de Lava: estágio da rachadura e aviso de que vai voltar a ser lava. */
public enum LavaCrustJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("lava_crust");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!accessor.getBlockState().hasProperty(LavaCrustBlock.AGE)) return;
        JadeText.crustLines(accessor.getBlockState().getValue(LavaCrustBlock.AGE)).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
