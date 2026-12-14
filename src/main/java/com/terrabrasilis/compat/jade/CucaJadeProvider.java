package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.cuca.CucaEntity;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Cuca (cliente): dormindo ou a fase da luta; o estado, a vida e o canto já vêm sincronizados na entidade. */
public enum CucaJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    static final Identifier UID = TerraBrasilis.id("cuca");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof CucaEntity c)) return;
        JadeText.cucaLines(c.getState(), c.phase(), c.isSinging()).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
