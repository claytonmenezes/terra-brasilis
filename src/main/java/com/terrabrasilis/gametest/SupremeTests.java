package com.terrabrasilis.gametest;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.elemento.Elements;
import com.terrabrasilis.elemento.FirePowers;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.suprema.SupremePowers;
import com.terrabrasilis.suprema.FourForge;
import com.terrabrasilis.suprema.FourForgeMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;

/** Armadura Suprema: o catalisador, as quatro peças, a Forja e os poderes do set completo. */
final class SupremeTests {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private SupremeTests() {}

    /** Veste {@code supremePieces} peças supremas (de cima para baixo); o resto fica de Aço de Nióbio de fogo. */
    static void dress(LivingEntity e, int supremePieces) {
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack;
            if (i < supremePieces) {
                stack = new ItemStack(ModItems.SUPREME_ARMOR.get(i).get());
            } else {
                stack = new ItemStack(ModItems.NIOBIUM_STEEL_ARMOR.get(i).get());
                stack.set(ModDataComponents.ELEMENT.get(), Element.FIRE);
            }
            e.setItemSlot(SLOTS[i], stack);
        }
    }

    private static ItemStack piece(int index, Element element) {
        ItemStack stack = new ItemStack(ModItems.NIOBIUM_STEEL_ARMOR.get(index).get());
        if (element != null) stack.set(ModDataComponents.ELEMENT.get(), element);
        return stack;
    }

    /** As quatro versões elementais da peça {@code index}, na ordem das entradas da Forja. */
    private static List<ItemStack> four(int index) {
        List<ItemStack> out = new ArrayList<>();
        for (Element e : FourForge.ORDER) out.add(piece(index, e));
        return out;
    }

    private static int count(ServerPlayer player, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(item)) n += st.getCount();
        }
        return n;
    }

    private static ItemStack heart() {
        return new ItemStack(ModItems.HEART_OF_THE_FOUR.get());
    }

    private static Holder<Enchantment> ench(GameTestHelper h, ResourceKey<Enchantment> key) {
        return h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    /** Um menu da Forja para um jogador falso, com as quatro peças {@code index} e {@code hearts} Corações postos. */
    private static FourForgeMenu filledMenu(GameTestHelper h, ServerPlayer player, int index, int hearts) {
        FourForgeMenu menu = new FourForgeMenu(1, player.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(new BlockPos(1, 1, 1))));
        List<ItemStack> in = four(index);
        for (int i = 0; i < 4; i++) menu.getSlot(i).set(in.get(i));
        if (hearts > 0) menu.getSlot(FourForge.CATALYST_SLOT).set(heart().copyWithCount(hearts));
        return menu;
    }

    static void register() {
        ModGameTests.test("forge_four_helmets_make_supreme_helmet", h -> {
            for (int i = 0; i < 4; i++) {
                ItemStack out = FourForge.result(four(i), heart());
                h.assertTrue(out.is(ModItems.SUPREME_ARMOR.get(i).get()), "peça " + i + " vira a suprema correspondente");
                h.assertValueEqual(out.getCount(), 1, "uma peça");
            }
            h.succeed();
        });
        ModGameTests.test("forge_needs_catalyst", h -> {
            h.assertTrue(FourForge.result(four(0), ItemStack.EMPTY).isEmpty(), "sem catalisador: nada");
            h.assertTrue(FourForge.result(four(0), new ItemStack(ModItems.OPAL.get())).isEmpty(), "opala não é catalisador");
            h.succeed();
        });
        ModGameTests.test("forge_rejects_mixed_piece_types", h -> {
            List<ItemStack> in = four(0);
            in.set(2, piece(1, Element.MATA));
            h.assertTrue(FourForge.result(in, heart()).isEmpty(), "três elmos e um peitoral: nada");
            h.succeed();
        });
        ModGameTests.test("forge_rejects_wrong_element_in_slot", h -> {
            List<ItemStack> in = four(0);
            in.set(1, piece(0, Element.FIRE));
            h.assertTrue(FourForge.result(in, heart()).isEmpty(), "fogo repetido no lugar da água: nada");
            h.assertFalse(FourForge.accepts(1, piece(0, Element.FIRE)), "a entrada da água recusa a peça de fogo");
            h.assertTrue(FourForge.accepts(0, piece(0, Element.FIRE)), "a entrada do fogo aceita a peça de fogo");
            h.succeed();
        });
        ModGameTests.test("forge_rejects_plain_niobium", h -> {
            List<ItemStack> in = four(3);
            in.set(3, piece(3, null));
            h.assertTrue(FourForge.result(in, heart()).isEmpty(), "uma bota sem infusão: nada");
            for (int i = 0; i < 4; i++) {
                h.assertFalse(FourForge.accepts(i, piece(3, null)), "entrada " + i + " recusa peça sem infusão");
                h.assertFalse(FourForge.accepts(i, new ItemStack(ModItems.SUPREME_BOOTS.get())), "entrada " + i + " recusa peça suprema");
                h.assertFalse(FourForge.accepts(i, new ItemStack(Items.NETHERITE_BOOTS)), "entrada " + i + " recusa netherite");
            }
            h.succeed();
        });
        ModGameTests.test("forge_merges_enchantments", h -> {
            List<ItemStack> in = four(1);
            in.get(0).enchant(ench(h, Enchantments.PROTECTION), 2);
            in.get(2).enchant(ench(h, Enchantments.PROTECTION), 4);
            in.get(3).enchant(ench(h, Enchantments.UNBREAKING), 3);
            ItemEnchantments out = FourForge.result(in, heart()).getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            h.assertValueEqual(out.getLevel(ench(h, Enchantments.PROTECTION)), 4, "Proteção: o maior nível");
            h.assertValueEqual(out.getLevel(ench(h, Enchantments.UNBREAKING)), 3, "Inquebrável passa");
            h.assertValueEqual(out.size(), 2, "só esses dois");
            h.succeed();
        });
        ModGameTests.test("forge_drops_names_and_damage", h -> {
            List<ItemStack> in = four(2);
            in.get(0).set(DataComponents.CUSTOM_NAME, Component.literal("Velha de guerra"));
            in.get(1).setDamageValue(100);
            ItemStack out = FourForge.result(in, heart());
            h.assertFalse(out.has(DataComponents.CUSTOM_NAME), "o nome não passa");
            h.assertValueEqual(out.getDamageValue(), 0, "sem desgaste");
            h.succeed();
        });
        ModGameTests.test("forge_take_consumes_five", h -> {
            ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            FourForgeMenu menu = filledMenu(h, player, 0, 3);
            h.assertTrue(menu.getSlot(FourForge.RESULT_SLOT).getItem().is(ModItems.SUPREME_HELMET.get()), "a saída mostra o elmo");
            for (int i = 0; i < 4; i++) h.assertFalse(menu.getSlot(i).getItem().isEmpty(), "nada é consumido antes de retirar");
            menu.clicked(FourForge.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
            h.assertTrue(menu.getCarried().is(ModItems.SUPREME_HELMET.get()), "o elmo está na mão do cursor");
            for (int i = 0; i < 4; i++) h.assertTrue(menu.getSlot(i).getItem().isEmpty(), "entrada " + i + " consumida");
            h.assertValueEqual(menu.getSlot(FourForge.CATALYST_SLOT).getItem().getCount(), 2, "um Coração consumido");
            h.assertTrue(menu.getSlot(FourForge.RESULT_SLOT).getItem().isEmpty(), "a saída esvazia");
            h.succeed();
        });
        ModGameTests.test("forge_no_output_without_all_five", h -> {
            ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            FourForgeMenu menu = filledMenu(h, player, 0, 0);
            h.assertTrue(menu.getSlot(FourForge.RESULT_SLOT).getItem().isEmpty(), "sem Coração: sem saída");
            menu.getSlot(FourForge.CATALYST_SLOT).set(heart());
            h.assertFalse(menu.getSlot(FourForge.RESULT_SLOT).getItem().isEmpty(), "com o Coração: saída");
            menu.getSlot(2).set(ItemStack.EMPTY);
            h.assertTrue(menu.getSlot(FourForge.RESULT_SLOT).getItem().isEmpty(), "tirando uma peça: sem saída");
            h.assertFalse(menu.getSlot(0).mayPlace(piece(0, Element.WATER)), "a tela recusa a peça errada na entrada");
            h.succeed();
        });
        ModGameTests.test("forge_shift_click_moves_and_consumes_once", h -> {
            ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            FourForgeMenu menu = filledMenu(h, player, 3, 2);
            menu.clicked(FourForge.RESULT_SLOT, 0, ContainerInput.QUICK_MOVE, player);
            h.assertValueEqual(count(player, ModItems.SUPREME_BOOTS.get()), 1, "uma bota suprema no inventário");
            for (int i = 0; i < 4; i++) h.assertTrue(menu.getSlot(i).getItem().isEmpty(), "entrada " + i + " consumida");
            h.assertValueEqual(menu.getSlot(FourForge.CATALYST_SLOT).getItem().getCount(), 1, "só um Coração consumido");
            h.succeed();
        });
        ModGameTests.test("forge_shift_click_from_inventory_fills_right_slot", h -> {
            ServerPlayer player = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            FourForgeMenu menu = new FourForgeMenu(1, player.getInventory(), ContainerLevelAccess.NULL);
            menu.getSlot(6).set(piece(0, Element.MATA));
            menu.getSlot(7).set(piece(0, null));
            menu.clicked(6, 0, ContainerInput.QUICK_MOVE, player);
            menu.clicked(7, 0, ContainerInput.QUICK_MOVE, player);
            h.assertTrue(Elements.is(menu.getSlot(2).getItem(), Element.MATA), "a peça da mata vai para a entrada da mata");
            h.assertFalse(menu.getSlot(7).getItem().isEmpty(), "a peça sem infusão fica no inventário");
            h.succeed();
        });
        ModGameTests.test("forge_close_returns_items", h -> {
            ServerPlayer player = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(1, 1, 2));
            FourForgeMenu menu = filledMenu(h, player, 1, 1);
            menu.removed(player);
            for (int i = 0; i < 5; i++) h.assertTrue(menu.getSlot(i).getItem().isEmpty(), "entrada " + i + " devolvida");
            int back = count(player, ModItems.NIOBIUM_STEEL_CHESTPLATE.get())
                    + h.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(4),
                            e -> e.getItem().is(ModItems.NIOBIUM_STEEL_CHESTPLATE.get())).size();
            h.assertValueEqual(back, 4, "os quatro peitorais voltaram (inventário ou chão)");
            h.assertValueEqual(count(player, ModItems.SUPREME_CHESTPLATE.get()), 0, "nenhuma peça suprema criada");
            h.succeed();
        });
        ModGameTests.test("heart_recipe_exists", h -> {
            var key = ResourceKey.create(Registries.RECIPE, TerraBrasilis.id("heart_of_the_four"));
            var recipe = h.getLevel().getServer().getRecipeManager().byKey(key);
            h.assertTrue(recipe.isPresent(), "a receita do Coração dos Quatro existe");
            h.succeed();
        });
        ModGameTests.test("supreme_attributes", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            double armor0 = z.getAttributeValue(Attributes.ARMOR);
            dress(z, 4);
            z.tick();
            h.assertValueEqual(z.getAttributeValue(Attributes.ARMOR) - armor0, 24.0, "armadura do set");
            h.assertValueEqual(z.getAttributeValue(Attributes.ARMOR_TOUGHNESS), 16.0, "dureza do set");
            h.assertTrue(Math.abs(z.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - 0.6) < 1e-6, "resistência a empurrão do set");
            h.succeed();
        });
        ModGameTests.test("supreme_never_breaks", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            dress(z, 4);
            for (EquipmentSlot slot : SLOTS) {
                h.assertFalse(z.getItemBySlot(slot).isDamageableItem(), slot + " não tem desgaste");
            }
            for (EquipmentSlot slot : SLOTS) z.getItemBySlot(slot).hurtAndBreak(50, z, slot);
            for (EquipmentSlot slot : SLOTS) {
                h.assertValueEqual(z.getItemBySlot(slot).getDamageValue(), 0, slot + " intacto depois de 50 de desgaste");
            }
            h.succeed();
        });
        ModGameTests.test("supreme_is_not_elemental", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            dress(z, 3);
            h.assertTrue(Elements.get(z.getItemBySlot(EquipmentSlot.HEAD)) == null, "peça suprema não tem elemento");
            h.assertValueEqual(Elements.countWorn(z, Element.FIRE), 1, "só a bota conta como fogo");
            h.assertValueEqual(SupremePowers.pieces(z), 3, "três peças supremas");
            h.assertFalse(SupremePowers.hasFullSet(z), "três supremas + uma de fogo não é a Suprema completa");
            dress(z, 4);
            h.assertTrue(SupremePowers.hasFullSet(z), "as quatro: set completo");
            h.succeed();
        });
        ModGameTests.test("supreme_fire_resistant", h -> {
            for (var item : ModItems.SUPREME_ARMOR) {
                ItemStack stack = new ItemStack(item.get());
                h.assertFalse(stack.canBeHurtBy(h.getLevel().damageSources().lava()), item.getId() + " não queima na lava");
                h.assertFalse(stack.canBeHurtBy(h.getLevel().damageSources().inFire()), item.getId() + " não queima no fogo");
            }
            h.succeed();
        });
    }
}
