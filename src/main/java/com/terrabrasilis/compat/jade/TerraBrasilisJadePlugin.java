package com.terrabrasilis.compat.jade;

import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.elemento.LavaCrustBlock;
import net.minecraft.world.entity.LivingEntity;
import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.saci.SaciEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Balões do Jade para o Terra Brasilis. Só o próprio Jade carrega esta classe (@WailaPlugin): sem o Jade instalado o
 * mod funciona igual. Os efeitos ativos nos mobs vêm do provedor de efeitos do próprio Jade.
 */
@WailaPlugin("terrabrasilis")
public class TerraBrasilisJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(SaciJadeServerData.INSTANCE, SaciEntity.class);
        registration.registerEntityDataProvider(CurupiraJadeServerData.INSTANCE, com.terrabrasilis.curupira.CurupiraEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(SaciJadeProvider.INSTANCE, SaciEntity.class);
        registration.registerEntityComponent(IaraJadeProvider.INSTANCE, IaraEntity.class);
        registration.registerEntityComponent(BoitataJadeProvider.INSTANCE, BoitataEntity.class);
        registration.registerEntityComponent(ElementArmorJadeProvider.INSTANCE, LivingEntity.class);
        registration.registerBlockComponent(LavaCrustJadeProvider.INSTANCE, LavaCrustBlock.class);
        registration.registerEntityComponent(CurupiraJadeProvider.INSTANCE, com.terrabrasilis.curupira.CurupiraEntity.class);
        registration.registerEntityComponent(MatintaJadeProvider.INSTANCE, com.terrabrasilis.matinta.MatintaEntity.class);
        registration.registerEntityComponent(CucaJadeProvider.INSTANCE, com.terrabrasilis.cuca.CucaEntity.class);
        registration.registerBlockComponent(FootprintJadeProvider.INSTANCE, com.terrabrasilis.curupira.CurupiraFootprintBlock.class);
    }
}
