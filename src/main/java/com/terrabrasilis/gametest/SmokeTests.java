package com.terrabrasilis.gametest;

import net.neoforged.fml.ModList;

final class SmokeTests {
    private SmokeTests() {}

    static void register() {
        ModGameTests.test("mod_is_loaded", h -> {
            h.assertTrue(ModList.get().isLoaded("terrabrasilis"), "terrabrasilis não carregado");
            h.assertTrue(ModList.get().isLoaded("geckolib"), "geckolib não carregado");
            h.assertTrue(ModList.get().isLoaded("curios"), "curios não carregado");
            h.succeed();
        });
    }
}
