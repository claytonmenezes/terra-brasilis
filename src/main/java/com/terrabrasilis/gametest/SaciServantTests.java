package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.saci.SaciBinding;
import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.GameType;
import top.theillusivec4.curios.api.CuriosApi;

/** Fatia 3: Saci Servo. */
final class SaciServantTests {
    private SaciServantTests() {}

    private static ItemStack boundHat(UUID id) {
        ItemStack hat = new ItemStack(ModItems.SACI_HAT.get());
        SaciBinding.bind(hat, id);
        return hat;
    }

    static void register() {
        ModGameTests.test("binding_roundtrip", h -> {
            UUID id = UUID.randomUUID();
            ItemStack hat = new ItemStack(ModItems.SACI_HAT.get());
            h.assertTrue(SaciBinding.boundSaci(hat).isEmpty(), "gorro novo não está ligado");
            SaciBinding.bind(hat, id);
            h.assertTrue(SaciBinding.boundSaci(hat).filter(id::equals).isPresent(), "bind devolve o UUID");
            SaciBinding.unbind(hat);
            h.assertTrue(SaciBinding.boundSaci(hat).isEmpty(), "unbind limpa");
            h.succeed();
        });
        ModGameTests.test("owner_needs_hat_on_head", h -> {
            UUID id = UUID.randomUUID();
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
            p.getInventory().setItem(5, boundHat(id));
            h.assertTrue(SaciBinding.findOwner(List.of(p), id).isEmpty(), "gorro no inventário não vale");
            p.setItemSlot(EquipmentSlot.HEAD, boundHat(id));
            h.assertTrue(SaciBinding.findOwner(List.of(p), id).filter(p::equals).isPresent(), "gorro no capacete vale");
            h.assertTrue(SaciBinding.findOwner(List.of(p), UUID.randomUUID()).isEmpty(), "outro Saci não tem dono");
            h.succeed();
        });
        ModGameTests.test("owner_curios_head_counts", h -> {
            UUID id = UUID.randomUUID();
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
            var curios = CuriosApi.getCuriosInventory(p).orElseThrow();
            curios.reset();
            curios.setEquippedCurio("head", 0, boundHat(id));
            h.assertTrue(SaciBinding.findOwner(List.of(p), id).filter(p::equals).isPresent(), "gorro Curios vale");
            h.succeed();
        });
        ModGameTests.test("bound_hat_tooltip", h -> {
            ItemStack hat = boundHat(UUID.randomUUID());
            h.assertTrue(tooltipKeys(hat).contains("item.terrabrasilis.saci_hat.bound"), "dica do gorro ligado");
            h.assertFalse(tooltipKeys(new ItemStack(ModItems.SACI_HAT.get())).contains("item.terrabrasilis.saci_hat.bound"),
                    "gorro solto sem dica");
            h.succeed();
        });
        ModGameTests.test("servant_follows_owner", 140, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 7));
            h.succeedWhen(() -> h.assertTrue(saci.distanceTo(p) <= 3.5,
                    "saci deveria estar a <= 3,5 do dono, está a " + saci.distanceTo(p)));
        });
        ModGameTests.test("servant_teleports_when_far", 80, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 31));
            h.succeedWhen(() -> h.assertTrue(saci.distanceTo(p) <= 4,
                    "saci deveria ter teleportado para <= 4 do dono, está a " + saci.distanceTo(p)));
        });
        ModGameTests.test("servant_stays", 160, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 7));
            h.runAfterDelay(25, () -> {
                saci.servant().setCommand(SaciCommand.STAY);
                Vec3 stay = Vec3.atBottomCenterOf(saci.servant().stayPos());
                h.runAfterDelay(100, () -> {
                    double d = Math.hypot(saci.getX() - stay.x, saci.getZ() - stay.z);
                    h.assertTrue(d <= 1.0, "saci deveria ficar a <= 1 de stayPos, está a " + d);
                    h.succeed();
                });
            });
        });
        ModGameTests.test("new_owner_resets_to_follow", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer a = ownerAt(h, saci, new BlockPos(4, 1, 3));
            h.runAfterDelay(25, () -> {
                saci.servant().setCommand(SaciCommand.STAY);
                a.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                ServerPlayer b = serverPlayer(h);
                Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 1, 3)));
                b.setPos(pos.x, pos.y, pos.z);
                b.setItemSlot(EquipmentSlot.HEAD, boundHat(saci.getUUID()));
                h.succeedWhen(() -> h.assertValueEqual(saci.servant().command(), SaciCommand.FOLLOW, "comando com dono novo"));
            });
        });
        ModGameTests.test("servant_save_roundtrip", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.becomeServant();
            BlockPos stay = saci.servant().stayPos();
            var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
            saci.saveWithoutId(out);
            SaciEntity copy = new SaciEntity(ModEntities.SACI.get(), h.getLevel());
            copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
            h.assertTrue(copy.isServant(), "continua servo");
            h.assertValueEqual(copy.servant().command(), SaciCommand.STAY, "comando");
            h.assertValueEqual(copy.servant().stayPos(), stay, "stayPos");
            h.succeed();
        });
        ModGameTests.test("capture_sets_stun_and_hatless", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.capture(h.getLevel());
            h.assertTrue(saci.captureStun() > 0, "atordoado após captura");
            h.assertFalse(saci.hasHat(), "sem gorro");
            h.succeed();
        });
    }

    private static ServerPlayer serverPlayer(net.minecraft.gametest.framework.GameTestHelper h) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, BlockPos.ZERO);
        SaciBinding.registerExtraPlayer(p);
        return p;
    }

    /** Dono com o gorro ligado ao {@code saci} na cabeça, no servidor (para o Saci achá-lo). */
    private static ServerPlayer ownerAt(net.minecraft.gametest.framework.GameTestHelper h, SaciEntity saci, BlockPos rel) {
        saci.setCaptureStun(0);
        ServerPlayer p = serverPlayer(h);
        Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(rel));
        p.setPos(pos.x, pos.y, pos.z);
        p.setItemSlot(EquipmentSlot.HEAD, boundHat(saci.getUUID()));
        return p;
    }

    private static List<String> tooltipKeys(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        ((Item) stack.getItem()).appendHoverText(stack, Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, lines::add, TooltipFlag.NORMAL);
        List<String> keys = new ArrayList<>();
        for (Component c : lines) {
            if (c.getContents() instanceof TranslatableContents t) {
                keys.add(t.getKey());
            }
        }
        return keys;
    }
}
