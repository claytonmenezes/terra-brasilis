package com.terrabrasilis.gametest;

import com.terrabrasilis.TerraBrasilis;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registro central de GameTests. Cada teste é uma test function {@code terrabrasilis:<nome>}
 * com uma instância que usa a estrutura {@code terrabrasilis:empty_8x8}.
 */
public final class ModGameTests {
    public static final int DEFAULT_MAX_TICKS = 100;
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, TerraBrasilis.MOD_ID);
    private record Entry(String name, int maxTicks, boolean required, String template) {}
    /** Arena grande (48×20×48, chão de pedra) para os testes do covil e da luta da Cuca. */
    public static final String BIG_TEMPLATE = "empty_48x20x48";
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private ModGameTests() {}

    public static void test(String name, Consumer<GameTestHelper> fn) {
        test(name, DEFAULT_MAX_TICKS, fn);
    }

    public static void test(String name, int maxTicks, Consumer<GameTestHelper> fn) {
        FUNCTIONS.register(name, () -> fn);
        ENTRIES.add(new Entry(name, maxTicks, true, "empty_8x8"));
    }

    /** Teste na arena grande ({@link #BIG_TEMPLATE}). */
    public static void bigTest(String name, int maxTicks, Consumer<GameTestHelper> fn) {
        FUNCTIONS.register(name, () -> fn);
        ENTRIES.add(new Entry(name, maxTicks, true, BIG_TEMPLATE));
    }

    /** Teste que roda e aparece no relatório, mas não reprova a suíte (comportamento aleatório que a arena 8x8 não mede bem). */
    public static void optionalTest(String name, int maxTicks, Consumer<GameTestHelper> fn) {
        FUNCTIONS.register(name, () -> fn);
        ENTRIES.add(new Entry(name, maxTicks, false, "empty_8x8"));
    }

    public static void register(IEventBus modBus) {
        SmokeTests.register();
        NiobiumTests.register();
        RecipeTests.register();
        WorldGenTests.register();
        EquipmentTests.register();
        MacheteTests.register();
        SaciTests.register();
        SaciBehaviorTests.register();
        SieveTests.register();
        HatTests.register();
        DashTests.register();
        ElementTests.register();
        TopazTests.register();
        InfusionTests.register();
        FirePowerTests.register();
        WrathTests.register();
        BoitataTests.register();
        SaciServantTests.register();
        TourmalineTests.register();
        WaterPowerTests.register();
        IaraTests.register();
        AlexandriteTests.register();
        OpalTests.register();
        MataPowerTests.register();
        CurupiraTests.register();
        AirPowerTests.register();
        MatintaTests.register();
        MatintaFightTests.register();
        JadeTests.register();
        GuideTests.register();
        SupremeTests.register();
        CucaBiomeTests.register();
        CucaLairTests.register();
        CucaCompassTests.register();
        CucaTests.register();
        CucaFightTests.register();
        CucaRewardTests.register();
        FUNCTIONS.register(modBus);
        modBus.addListener(ModGameTests::onRegisterTests);
    }

    private static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(TerraBrasilis.id("default"));
        for (Entry e : ENTRIES) {
            var key = ResourceKey.create(Registries.TEST_FUNCTION, TerraBrasilis.id(e.name()));
            var data = new TestData<>(env, TerraBrasilis.id(e.template()), e.maxTicks(), 0, e.required());
            event.registerTest(TerraBrasilis.id(e.name()), new FunctionGameTestInstance(key, data));
        }
    }
}
