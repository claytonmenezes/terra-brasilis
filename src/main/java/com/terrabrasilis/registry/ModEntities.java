package com.terrabrasilis.registry;

import com.terrabrasilis.iara.IaraEntity;
import com.terrabrasilis.boitata.BoitataEntity;
import com.terrabrasilis.boitata.BoitataFireball;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SieveProjectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(TerraBrasilis.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SaciEntity>> SACI = ENTITIES.registerEntityType(
            "saci", SaciEntity::new, MobCategory.CREATURE, b -> b.sized(0.6f, 1.4f).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<SieveProjectile>> SIEVE = ENTITIES.registerEntityType(
            "sieve", SieveProjectile::new, MobCategory.MISC, b -> b.sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10));

    public static final DeferredHolder<EntityType<?>, EntityType<BoitataEntity>> BOITATA = ENTITIES.registerEntityType(
            "boitata", BoitataEntity::new, MobCategory.MONSTER, b -> b.sized(2.1f, 1.5f).fireImmune().clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<BoitataFireball>> BOITATA_FIREBALL = ENTITIES.registerEntityType(
            "boitata_fireball", BoitataFireball::new, MobCategory.MISC,
            b -> b.sized(0.3125f, 0.3125f).clientTrackingRange(4).updateInterval(10));

    public static final DeferredHolder<EntityType<?>, EntityType<IaraEntity>> IARA = ENTITIES.registerEntityType(
            "iara", IaraEntity::new, MobCategory.MONSTER, b -> b.sized(0.8f, 1.4f).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<com.terrabrasilis.curupira.CurupiraEntity>> CURUPIRA = ENTITIES.registerEntityType(
            "curupira", com.terrabrasilis.curupira.CurupiraEntity::new, MobCategory.MONSTER, b -> b.sized(0.6f, 1.2f).clientTrackingRange(10));

    /** A Cuca: sem spawn natural nem ovo; quem a faz aparecer é o Caldeirão da Cuca do covil. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.terrabrasilis.cuca.CucaEntity>> CUCA = ENTITIES.registerEntityType(
            "cuca", com.terrabrasilis.cuca.CucaEntity::new, MobCategory.MONSTER, b -> b.sized(1.3f, 2.9f).fireImmune().clientTrackingRange(12));

    /** Sem spawn natural: aparece pelas visitas e cobranças (e pelo ovo). Registrada com o tamanho da velha. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.terrabrasilis.matinta.MatintaEntity>> MATINTA = ENTITIES.registerEntityType(
            "matinta", com.terrabrasilis.matinta.MatintaEntity::new, MobCategory.MONSTER, b -> b.sized(0.6f, 1.8f).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<com.terrabrasilis.matinta.WindGust>> WIND_GUST = ENTITIES.registerEntityType(
            "wind_gust", com.terrabrasilis.matinta.WindGust::new, MobCategory.MISC,
            b -> b.sized(0.6f, 0.6f).clientTrackingRange(6).updateInterval(2));

    private ModEntities() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ModEntities::onAttributes);
        modBus.addListener(ModEntities::onSpawnPlacements);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(SACI.get(), SaciEntity.createAttributes().build());
        event.put(BOITATA.get(), BoitataEntity.createAttributes().build());
        event.put(IARA.get(), IaraEntity.createAttributes().build());
        event.put(CURUPIRA.get(), com.terrabrasilis.curupira.CurupiraEntity.createAttributes().build());
        event.put(MATINTA.get(), com.terrabrasilis.matinta.MatintaEntity.createAttributes().build());
        event.put(CUCA.get(), com.terrabrasilis.cuca.CucaEntity.createAttributes().build());
    }

    private static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(SACI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
