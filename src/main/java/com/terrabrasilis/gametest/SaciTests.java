package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciState;
import com.terrabrasilis.datagen.ModWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

final class SaciTests {
    static final BlockPos SACI_POS = new BlockPos(4, 1, 4);

    private SaciTests() {}

    static void register() {
        ModGameTests.test("saci_attributes", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), SACI_POS);
            h.assertTrue(saci.getMaxHealth() == 16.0f, "vida máxima deveria ser 16, é " + saci.getMaxHealth());
            h.assertTrue(saci.getAttribute(Attributes.ATTACK_DAMAGE) == null, "saci não deveria ter dano de ataque");
            h.succeed();
        });
        ModGameTests.test("saci_is_persistent", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            h.assertFalse(saci.removeWhenFarAway(200.0 * 200.0), "Saci não deveria sumir por distância (como os animais)");
            h.succeed();
        });
        ModGameTests.test("saci_default_state", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), SACI_POS);
            h.assertValueEqual(saci.getState(), SaciState.APPROACH, "estado inicial");
            h.succeed();
        });
        ModGameTests.test("saci_spawn_modifier_registered", h -> {
            var modifiers = h.getLevel().registryAccess().lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
            h.assertTrue(modifiers.get(ModWorldGen.SPAWN_SACI).isPresent(), "biome modifier terrabrasilis:spawn_saci ausente");
            h.succeed();
        });
    }
}
