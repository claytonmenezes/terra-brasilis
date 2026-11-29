package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.curupira.CurupiraEntity;
import com.terrabrasilis.curupira.CurupiraWrath;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Curupira (cliente): estado, a barra de ira de quem olha e se aceita oferenda hoje. */
public enum CurupiraJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    static final Identifier UID = TerraBrasilis.id("curupira");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof CurupiraEntity c)) return;
        boolean offered = accessor.getServerData().getBooleanOr(CurupiraJadeServerData.OFFERED_TODAY, false);
        JadeText.curupiraLines(c.getState(), CurupiraWrath.get(accessor.getPlayer()), offered).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
