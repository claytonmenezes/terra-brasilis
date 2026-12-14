package com.terrabrasilis.datagen;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

public class ModEntityTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, TerraBrasilis.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Entities.BOSSES).add(key(com.terrabrasilis.registry.ModEntities.BOITATA.get()),
                key(com.terrabrasilis.registry.ModEntities.IARA.get()), key(com.terrabrasilis.registry.ModEntities.CURUPIRA.get()),
                key(ModEntities.MATINTA.get()), key(ModEntities.CUCA.get()));
        tag(ModTags.Entities.WATER_CREATURES).add(key(EntityTypes.DROWNED), key(EntityTypes.GUARDIAN),
                key(EntityTypes.ELDER_GUARDIAN), key(com.terrabrasilis.registry.ModEntities.IARA.get()));
        tag(ModTags.Entities.FIRE_CREATURES).add(key(EntityTypes.BLAZE), key(EntityTypes.MAGMA_CUBE), key(EntityTypes.STRIDER),
                key(EntityTypes.GHAST), key(ModEntities.BOITATA.get()));
        tag(ModTags.Entities.MATA_CREATURES).add(key(ModEntities.CURUPIRA.get()), key(EntityTypes.BOGGED));
        tag(ModTags.Entities.AIR_CREATURES).add(key(EntityTypes.PHANTOM), key(EntityTypes.VEX), key(EntityTypes.BREEZE),
                key(ModEntities.MATINTA.get()));
    }

    private static ResourceKey<EntityType<?>> key(EntityType<?> type) {
        return type.builtInRegistryHolder().unwrapKey().orElseThrow();
    }
}
