package com.terrabrasilis.compat.jade;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.saci.SaciEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Saci: dono e comando do servo, item roubado do selvagem (dados do servidor). */
public enum SaciJadeProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private static final Identifier UID = TerraBrasilis.id("saci");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        JadeText.saciLines(accessor.getServerData(), accessor.getLevel().registryAccess()).forEach(tooltip::add);
    }

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        if (accessor.getEntity() instanceof SaciEntity saci && accessor.getLevel() instanceof ServerLevel level) {
            SaciJadeData.write(tag, saci, level);
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
