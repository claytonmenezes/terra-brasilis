package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import com.terrabrasilis.matinta.MatintaEntity;

/** Matinta (cliente): o que ela está fazendo; o estado e o preparo do assobio já vêm sincronizados na entidade. */
public enum MatintaJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    static final Identifier UID = TerraBrasilis.id("matinta");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof MatintaEntity m)) return;
        JadeText.matintaLines(m.getState(), m.isWindingUp()).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
