package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.saci.SaciBinding;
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
