package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.niobio.NiobiumMaterials;
import java.util.function.BiConsumer;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

/** Camadas de textura da armadura vestida (provisórias até a armadura 3D GeckoLib). */
public class ModEquipmentAssetProvider extends EquipmentAssetProvider {
    public ModEquipmentAssetProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        output.accept(NiobiumMaterials.ASSET,
                EquipmentClientInfo.builder().addHumanoidLayers(TerraBrasilis.id("niobium_steel")).build());
        output.accept(NiobiumMaterials.SUPREME_ASSET,
                EquipmentClientInfo.builder().addHumanoidLayers(TerraBrasilis.id("niobium_steel")).build());
    }
}
