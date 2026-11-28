package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Saci (cliente): dono e comando do servo, item roubado do selvagem, lidos dos dados de {@link SaciJadeServerData}. */
public enum SaciJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    static final Identifier UID = TerraBrasilis.id("saci");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        JadeText.saciLines(accessor.getServerData(), accessor.getLevel().registryAccess()).forEach(tooltip::add);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
