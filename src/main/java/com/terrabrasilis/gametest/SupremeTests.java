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
import com.terrabrasilis.elemento.MataPowers;
import com.terrabrasilis.elemento.WaterPowers;
import com.terrabrasilis.matinta.MatintaEntity;
import com.terrabrasilis.registry.ModAttachments;
import com.terrabrasilis.registry.ModEffects;
import com.terrabrasilis.registry.ModEntities;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.common.NeoForgeMod;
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

    /** Vida que um mob perde com um golpe de um jogador com (ou sem) a Suprema completa. */
    private static float hitLoss(GameTestHelper h, EntityType<? extends Mob> type, int x, ItemStack weapon, boolean supreme) {
        Mob mob = h.spawnWithNoFreeWill(type, new BlockPos(x, 1, 2));
        float before = mob.getHealth();
        ServerPlayer p = MataPowerTests.attacker(h, x, weapon);
        if (supreme) dress(p, 4);
        p.attack(mob);
        float loss = before - mob.getHealth();
        mob.discard();
        return loss;
    }

    private static ServerPlayer wearer(GameTestHelper h, GameType mode, int pieces) {
        ServerPlayer p = TestUtil.connectedPlayer(h, mode, new BlockPos(1, 1, 1));
        dress(p, pieces);
        SupremePowers.tick(p);
        return p;
    }

    private static void registerPowers() {
        ModGameTests.test("supreme_refuses_infusion", h -> {
            for (var piece : ModItems.SUPREME_ARMOR) {
                ItemStack base = new ItemStack(piece.get());
                h.assertTrue(InfusionTests.infuse(h, base).isEmpty(), "suprema não aceita fogo: " + piece.getId());
                h.assertTrue(InfusionTests.infuseWater(h, base).isEmpty(), "suprema não aceita água: " + piece.getId());
                h.assertTrue(InfusionTests.infuseMata(h, base).isEmpty(), "suprema não aceita mata: " + piece.getId());
                h.assertTrue(InfusionTests.infuseAir(h, base).isEmpty(), "suprema não aceita ar: " + piece.getId());
            }
            h.succeed();
        });
        ModGameTests.test("supreme_grants_flight", h -> {
            ServerPlayer p = wearer(h, GameType.SURVIVAL, 3);
            h.assertFalse(p.mayFly(), "três peças: sem voo");
            dress(p, 4);
            SupremePowers.tick(p);
            h.assertTrue(p.mayFly(), "quatro peças: voo em sobrevivência");
            h.assertTrue(p.getAttributeValue(NeoForgeMod.SWIM_SPEED) >= 2.0 - 1e-6, "nado de quatro peças de água");
            dress(p, 3);
            SupremePowers.tick(p);
            h.assertFalse(p.mayFly(), "tirou uma peça: sem voo");
            h.assertTrue(Math.abs(p.getAttributeValue(NeoForgeMod.SWIM_SPEED) - 1.0) < 1e-6, "o nado volta ao normal");
            h.succeed();
        });
        ModGameTests.test("removing_piece_stops_flight_without_fall_damage", h -> {
            ServerPlayer p = wearer(h, GameType.SURVIVAL, 4);
            p.setPos(p.getX(), p.getY() + 10, p.getZ());
            p.setOnGround(false);
            p.getAbilities().flying = true;
            dress(p, 3);
            SupremePowers.tick(p);
            h.assertFalse(p.getAbilities().flying, "o voo acaba na hora");
            float before = p.getHealth();
            p.causeFallDamage(30.0, 1.0f, p.damageSources().fall());
            h.assertValueEqual(p.getHealth(), before, "a queda logo depois de perder o voo não fere");
            p.causeFallDamage(30.0, 1.0f, p.damageSources().fall());
            h.assertTrue(p.getHealth() < before, "a queda seguinte fere normalmente");
            h.succeed();
        });
        ModGameTests.test("creative_player_keeps_flight_without_armor", h -> {
            ServerPlayer p = wearer(h, GameType.CREATIVE, 4);
            p.getAbilities().flying = true;
            dress(p, 0);
            SupremePowers.tick(p);
            h.assertTrue(p.mayFly(), "criativo continua podendo voar");
            h.assertTrue(p.getAbilities().flying, "e continua voando");
            h.assertFalse(p.getData(ModAttachments.SUPREME_SAFE_FALL), "sem queda protegida pendente");
            h.succeed();
        });
        ModGameTests.test("supreme_counts_as_four_of_each_element", h -> {
            ServerPlayer p = wearer(h, GameType.SURVIVAL, 4);
            for (Element e : Element.values()) h.assertValueEqual(Elements.countWorn(p, e), 4, "conta como quatro peças de " + e);
            h.assertTrue(WaterPowers.hasFullWaterSet(p), "vale como set de água contra a Iara");
            h.assertTrue(MataPowers.hasFullMataSet(p), "vale como set da mata contra o Curupira");
            h.assertTrue(AirPowers.hasFullSet(p), "vale como set do ar contra a Matinta");
            dress(p, 3);
            h.assertValueEqual(Elements.countWorn(p, Element.WATER), 0, "três supremas não contam como água");
            h.succeed();
        });
        ModGameTests.test("supreme_immune_to_fire_and_fall", h -> {
            ServerPlayer p = wearer(h, GameType.SURVIVAL, 4);
            float before = p.getHealth();
            p.hurtServer(h.getLevel(), p.damageSources().lava(), 4f);
            h.assertValueEqual(p.getHealth(), before, "lava não fere");
            p.causeFallDamage(30.0, 1.0f, p.damageSources().fall());
            h.assertValueEqual(p.getHealth(), before, "queda não fere");
            h.succeed();
        });
        ModGameTests.test("supreme_has_no_double_jump", h -> {
            ServerPlayer p = wearer(h, GameType.SURVIVAL, 4);
            p.setPos(p.getX(), p.getY() + 5, p.getZ());
            p.setOnGround(false);
            h.assertFalse(AirPowers.canDoubleJump(p), "a Suprema voa: sem pulo duplo");
            h.succeed();
        });
        ModGameTests.test("supreme_fist_applies_four_effects", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
            ServerPlayer p = MataPowerTests.attacker(h, 2, ItemStack.EMPTY);
            dress(p, 4);
            p.attack(z);
            h.assertTrue(z.getRemainingFireTicks() > 0, "em chamas");
            h.assertTrue(z.hasEffect(MobEffects.SLOWNESS), "lento");
            h.assertTrue(z.hasEffect(ModEffects.ROOTED), "enraizado");
            h.assertTrue(z.getDeltaMovement().y < 0.5, "o golpe da Suprema não arremessa para o alto");
            h.succeed();
        });
        ModGameTests.test("plain_fist_applies_nothing", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
            ServerPlayer p = MataPowerTests.attacker(h, 2, ItemStack.EMPTY);
            dress(p, 3);
            p.attack(z);
            h.assertTrue(z.getRemainingFireTicks() <= 0 && !z.hasEffect(MobEffects.SLOWNESS) && !z.hasEffect(ModEffects.ROOTED),
                    "três peças: golpe comum");
            h.succeed();
        });
        ModGameTests.test("supreme_with_water_sword_still_burns", h -> {
            Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
            ItemStack sword = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            sword.set(ModDataComponents.ELEMENT.get(), Element.WATER);
            ServerPlayer p = MataPowerTests.attacker(h, 2, sword);
            dress(p, 4);
            p.attack(z);
            h.assertTrue(z.getRemainingFireTicks() > 0, "a espada de água não apaga o fogo do próprio golpe");
            h.assertValueEqual(z.getEffect(MobEffects.SLOWNESS).getAmplifier(), 0, "uma só lentidão, nível I");
            h.succeed();
        });
        ModGameTests.test("supreme_bonus_on_element_creatures", h -> {
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            float plain = hitLoss(h, EntityTypes.BLAZE, 2, sword.copy(), false);
            float supreme = hitLoss(h, EntityTypes.BLAZE, 2, sword.copy(), true);
            h.assertTrue(Math.abs(supreme / plain - 1.5f) < 0.01f, "blaze: +50% (" + plain + " → " + supreme + ")");
            float pig0 = hitLoss(h, EntityTypes.PIG, 2, sword.copy(), false);
            float pig1 = hitLoss(h, EntityTypes.PIG, 2, sword.copy(), true);
            h.assertValueEqual(pig1, pig0, "porco: sem bônus");
            h.succeed();
        });
        ModGameTests.test("supreme_bonus_does_not_stack_with_weapon_bonus", h -> {
            ItemStack water = new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get());
            water.set(ModDataComponents.ELEMENT.get(), Element.WATER);
            float weapon = hitLoss(h, EntityTypes.BLAZE, 2, water.copy(), false);
            float both = hitLoss(h, EntityTypes.BLAZE, 2, water.copy(), true);
            h.assertValueEqual(both, weapon, "espada de água + Suprema num blaze: um só +50%");
            h.succeed();
        });
        ModGameTests.test("guardian_damage_halved", h -> {
            MatintaEntity matinta = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            Zombie zombie = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
            ServerPlayer a = wearer(h, GameType.SURVIVAL, 4), b = wearer(h, GameType.SURVIVAL, 4), c = wearer(h, GameType.SURVIVAL, 3);
            a.hurtServer(h.getLevel(), a.damageSources().mobAttack(zombie), 12f);
            b.hurtServer(h.getLevel(), b.damageSources().mobAttack(matinta), 12f);
            float fromZombie = a.getMaxHealth() - a.getHealth(), fromGuardian = b.getMaxHealth() - b.getHealth();
            matinta.discard();
            h.assertTrue(fromZombie > 0, "o zumbi fere (" + fromZombie + ")");
            h.assertTrue(Math.abs(fromGuardian / fromZombie - 0.5f) < 0.01f, "a guardiã dá metade (" + fromZombie + " → " + fromGuardian + ")");
            MatintaEntity m2 = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            ServerPlayer d = wearer(h, GameType.SURVIVAL, 3);
            c.hurtServer(h.getLevel(), c.damageSources().mobAttack(zombie), 12f);
            d.hurtServer(h.getLevel(), d.damageSources().mobAttack(m2), 12f);
            m2.discard();
            h.assertValueEqual(d.getHealth(), c.getHealth(), "três peças: a guardiã fere igual a qualquer um");
            h.succeed();
        });
    }

    static void register() {
        registerPowers();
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
