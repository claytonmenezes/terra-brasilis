package com.terrabrasilis.compat.jade;

import com.terrabrasilis.saci.SaciEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Saci (servidor): manda ao balão o que só o servidor sabe. Desde o MC 1.21.6 o Jade exige que o provedor de dados
 * seja uma classe separada do provedor do balão.
 */
public enum SaciJadeServerData implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        if (accessor.getEntity() instanceof SaciEntity saci && accessor.getLevel() instanceof ServerLevel level) {
            SaciJadeData.write(tag, saci, level);
        }
    }

    @Override
    public Identifier getUid() {
        return SaciJadeProvider.UID;
    }
}
