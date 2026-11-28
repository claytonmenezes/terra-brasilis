package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.iara.IaraCharm;
import com.terrabrasilis.iara.IaraEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Iara: estado e o encantamento de quem olha (dados já sincronizados com o cliente). */
public enum IaraJadeProvider implements IEntityComponentProvider {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("iara");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof IaraEntity iara)) return;
        tooltip.add(JadeText.iaraState(iara.getState(), iara.isSinging()));
        Component charm = JadeText.iaraCharm(IaraCharm.get(accessor.getPlayer()));
        if (charm != null) tooltip.add(charm);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
