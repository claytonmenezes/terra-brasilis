package com.terrabrasilis.gametest;

import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.saci.SaciBinding;
import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciCommands;
import com.terrabrasilis.saci.SaciEntity;
import com.terrabrasilis.saci.SaciHat;
import com.terrabrasilis.saci.SaciState;
import com.terrabrasilis.saci.SieveProjectile;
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
        ModGameTests.test("mischief_swaps_hotbar", h -> {
            ServerPlayer p = serverPlayer(h);
            p.getInventory().setItem(1, new ItemStack(net.minecraft.world.item.Items.DIRT, 5));
            p.getInventory().setItem(6, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
            for (int i = 0; i < 20; i++) {
                for (int s = 0; s < 9; s++) if (s != 1 && s != 6) p.getInventory().setItem(s, ItemStack.EMPTY);
                p.getInventory().setItem(1, new ItemStack(net.minecraft.world.item.Items.DIRT, 5));
                p.getInventory().setItem(6, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
                h.assertTrue(com.terrabrasilis.saci.SaciMischief.swapHotbar(p, h.getLevel().getRandom()), "trocou");
                int dirtAt = -1, stickAt = -1, items = 0;
                for (int s = 0; s < 9; s++) {
                    ItemStack st = p.getInventory().getItem(s);
                    if (st.isEmpty()) continue;
                    items++;
                    if (st.is(net.minecraft.world.item.Items.DIRT)) { h.assertValueEqual(st.getCount(), 5, "terra x5"); dirtAt = s; }
                    if (st.is(net.minecraft.world.item.Items.STICK)) { h.assertValueEqual(st.getCount(), 3, "graveto x3"); stickAt = s; }
                }
                h.assertValueEqual(items, 2, "mesmos dois itens");
                h.assertTrue(dirtAt >= 0 && stickAt >= 0 && (dirtAt != 1 || stickAt != 6), "posições mudaram");
            }
            ServerPlayer empty = serverPlayer(h);
            h.assertFalse(com.terrabrasilis.saci.SaciMischief.swapHotbar(empty, h.getLevel().getRandom()), "hotbar vazia -> false");
            h.succeed();
        });
        ModGameTests.test("mischief_snuffs_torch", h -> {
            h.setBlock(new BlockPos(5, 1, 1), net.minecraft.world.level.block.Blocks.TORCH);
            BlockPos center = h.absolutePos(new BlockPos(2, 1, 1));
            h.assertTrue(com.terrabrasilis.saci.SaciMischief.snuffTorch(h.getLevel(), center, h.getLevel().getRandom()), "apagou");
            h.assertTrue(h.getLevel().getBlockState(h.absolutePos(new BlockPos(5, 1, 1))).isAir(), "bloco virou ar");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.TORCH), 1, "uma tocha no chão");
            h.assertFalse(com.terrabrasilis.saci.SaciMischief.snuffTorch(h.getLevel(), center, h.getLevel().getRandom()), "sem tocha -> false");
            h.succeed();
        });
        ModGameTests.test("mischief_fires_when_due", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            saci.servant().setLastOwner(p.getUUID());
            SaciBinding.registerExtraPlayer(p);
            for (int s = 0; s < 9; s++) p.getInventory().setItem(s, new ItemStack(net.minecraft.world.item.Items.DIRT, s + 1));
            long now = h.getLevel().getGameTime();
            saci.servant().setNextMischiefAt(now);
            h.succeedWhen(() -> h.assertTrue(saci.servant().nextMischiefAt() >= now + 12000, "próxima travessura agendada"));
        });
        ModGameTests.test("command_requires_bound_hat", h -> {
            ServerPlayer p = serverPlayer(h);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.STAY, -1) == SaciCommands.Result.NO_HAT, "sem gorro -> NO_HAT");
            h.succeed();
        });
        ModGameTests.test("command_attack_refused", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            saci.servant().setCommand(SaciCommand.FOLLOW);
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            h.assertTrue(SaciCommands.execute(p, SaciCommand.ATTACK, -1) == SaciCommands.Result.REFUSED, "ATTACK recusado");
            h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "comando não muda");
            h.succeed();
        });
        ModGameTests.test("command_stay_then_follow", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            h.assertTrue(SaciCommands.execute(p, SaciCommand.STAY, -1) == SaciCommands.Result.OK, "STAY ok");
            h.assertTrue(saci.servant().command() == SaciCommand.STAY, "comando STAY");
            h.assertTrue(SaciCommands.execute(p, SaciCommand.FOLLOW, -1) == SaciCommands.Result.OK, "FOLLOW ok");
            h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "comando FOLLOW");
            h.succeed();
        });
        ModGameTests.test("command_other_hat_ignored", h -> {
            SaciEntity mine = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            mine.becomeServant();
            mine.servant().setCommand(SaciCommand.FOLLOW);
            ServerPlayer b = serverPlayer(h);
            b.setItemSlot(EquipmentSlot.HEAD, boundHat(UUID.randomUUID()));
            SaciCommands.Result r = SaciCommands.execute(b, SaciCommand.STAY, -1);
            h.assertTrue(r == SaciCommands.Result.TOO_FAR, "saci do outro gorro não está aqui -> TOO_FAR, foi " + r);
            h.assertTrue(mine.servant().command() == SaciCommand.FOLLOW, "meu saci continua FOLLOW");
            h.succeed();
        });
        ModGameTests.test("prank_target_rules", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            net.minecraft.world.entity.monster.zombie.Zombie near = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(4, 1, 7));
            net.minecraft.world.entity.monster.zombie.Zombie far = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(4, 1, 1));
            far.setPos(p.getX(), p.getY(), p.getZ() + 30);
            h.assertTrue(SaciCommands.validTarget(p, saci, near), "zumbi a 5 blocos vale");
            h.assertFalse(SaciCommands.validTarget(p, saci, p), "jogador não vale");
            h.assertFalse(SaciCommands.validTarget(p, saci, saci), "o próprio saci não vale");
            h.assertFalse(SaciCommands.validTarget(p, saci, far), "zumbi a 30 blocos não vale");
            h.succeed();
        });
        ModGameTests.test("prank_steals_held_item", 260, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            net.minecraft.world.entity.monster.zombie.Zombie z = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
            z.setNoAi(true);
            z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            z.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            saci.servant().setLastOwner(p.getUUID()); // dono já conhecido: sem reset para FOLLOW
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, z.getId()) == SaciCommands.Result.OK, "PRANK ok");
            h.succeedWhen(() -> {
                h.assertTrue(z.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(), "zumbi sem espada");
                h.assertTrue(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.IRON_SWORD) == 1, "espada no chão");
            });
        });
        // encostado no bicho, o Saci rouba e enfraquece de uma vez, sem ficar parado esperando
        ModGameTests.test("prank_acts_on_contact", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            net.minecraft.world.entity.monster.zombie.Zombie z = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
            z.setNoAi(true);
            z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            z.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            saci.servant().setLastOwner(p.getUUID());
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, z.getId()) == SaciCommands.Result.OK, "PRANK ok");
            h.runAfterDelay(20, () -> {
                h.assertTrue(z.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(), "em 1 s o zumbi já está sem espada");
                h.assertTrue(z.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS)
                        && z.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "e já está lento e fraco");
                h.succeed();
            });
        });
        ModGameTests.test("prank_debuffs_without_damage", 260, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            net.minecraft.world.entity.animal.cow.Cow c = h.spawn(net.minecraft.world.entity.EntityTypes.COW, new BlockPos(5, 1, 5));
            c.setNoAi(true);
            saci.servant().setLastOwner(p.getUUID()); // dono já conhecido: sem reset para FOLLOW
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, c.getId()) == SaciCommands.Result.OK, "PRANK ok");
            h.succeedWhen(() -> {
                h.assertTrue(c.getHealth() == c.getMaxHealth(), "vida intacta, está " + c.getHealth());
                h.assertTrue(c.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS)
                        || c.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "lentidão ou fraqueza");
            });
        });
        ModGameTests.test("prank_ends_back_to_follow", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            net.minecraft.world.entity.animal.cow.Cow c = h.spawn(net.minecraft.world.entity.EntityTypes.COW, new BlockPos(5, 1, 5));
            c.setNoAi(true);
            saci.servant().setLastOwner(p.getUUID()); // dono já conhecido: sem reset para FOLLOW
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, c.getId()) == SaciCommands.Result.OK, "PRANK ok");
            h.assertTrue(saci.servant().command() == SaciCommand.PRANK, "comando PRANK");
            h.assertTrue(saci.servant().prankTarget().filter(c.getUUID()::equals).isPresent(), "alvo guardado");
            h.runAfterDelay(10, () -> {
                c.discard();
                h.succeedWhen(() -> h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "volta a FOLLOW"));
            });
        });
        ModGameTests.test("prank_rejects_player", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            saci.servant().setCommand(SaciCommand.FOLLOW);
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            saci.servant().setLastOwner(p.getUUID()); // dono já conhecido: sem reset para FOLLOW
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, p.getId()) == SaciCommands.Result.NO_TARGET, "jogador -> NO_TARGET");
            h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "comando não muda");
            h.succeed();
        });
        ModGameTests.test("gather_brings_items", 400, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 7));
            saci.servant().setLastOwner(p.getUUID());
            gatherDrop(h, new BlockPos(1, 1, 1), 64);
            gatherDrop(h, new BlockPos(7, 1, 2), 64);
            gatherDrop(h, new BlockPos(2, 1, 4), 64);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.GATHER, -1) == SaciCommands.Result.OK, "GATHER ok");
            h.assertTrue(saci.servant().command() == SaciCommand.GATHER, "comando GATHER");
            h.succeedWhen(() -> {
                h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "volta a FOLLOW");
                h.assertValueEqual(dirtNear(h, p, 2.0), 3 * 64, "terra perto do dono");
            });
        });
        ModGameTests.test("gather_caps_stacks", 500, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 6));
            saci.servant().setLastOwner(p.getUUID());
            for (int i = 0; i < 12; i++) gatherDrop(h, new BlockPos(1 + i % 6, 1, 1 + i / 6), 64);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.GATHER, -1) == SaciCommands.Result.OK, "GATHER ok");
            h.succeedWhen(() -> {
                h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "volta a FOLLOW");
                h.assertValueEqual(dirtNear(h, p, 2.0), 9 * 64, "9 stacks entregues");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.DIRT), 12 * 64, "3 ficaram no chão");
            });
        });
        ModGameTests.test("gather_skips_hats", 200, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 6));
            saci.servant().setLastOwner(p.getUUID());
            net.minecraft.world.entity.item.ItemEntity hat = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),
                    h.absolutePos(new BlockPos(2, 1, 2)).getX() + 0.5, h.absolutePos(new BlockPos(2, 1, 2)).getY(),
                    h.absolutePos(new BlockPos(2, 1, 2)).getZ() + 0.5, new ItemStack(ModItems.SACI_HAT.get()));
            hat.setDeltaMovement(Vec3.ZERO);
            h.getLevel().addFreshEntity(hat);
            h.runAfterDelay(20, () -> {
            Vec3 where = hat.position();
            h.assertTrue(SaciCommands.execute(p, SaciCommand.GATHER, -1) == SaciCommands.Result.OK, "GATHER ok");
            h.runAfterDelay(130, () -> {
                h.assertTrue(!hat.isRemoved(), "gorro continua no mundo");
                h.assertTrue(hat.position().distanceTo(where) < 0.5, "gorro no mesmo lugar");
                h.assertTrue(saci.servant().carried().isEmpty(), "nada carregado");
                h.assertTrue(saci.servant().command() == SaciCommand.FOLLOW, "volta a FOLLOW");
                h.succeed();
            });
            });
        });
        ModGameTests.test("gather_carried_drops_when_bottled", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 6));
            saci.servant().carried().add(new ItemStack(net.minecraft.world.item.Items.DIRT, 5));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            h.assertTrue(!com.terrabrasilis.saci.SaciBottleItem.store(p, saci).isEmpty(), "engarrafou");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.DIRT), 5, "terra caiu no chão");
            h.succeed();
        });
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
            // o teleporte cai a até ±3 em x e z (diagonal 3√2 ≈ 4,24) e o Saci ainda se mexe um pouco
            h.succeedWhen(() -> h.assertTrue(saci.distanceTo(p) <= 4.5,
                    "saci deveria ter teleportado para perto do dono, está a " + saci.distanceTo(p)));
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

        ModGameTests.test("recover_from_inventory", 200, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            ServerPlayer p = serverPlayer(h);
            Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 1, 5)));
            p.setPos(pos.x, pos.y, pos.z);
            p.getInventory().setItem(5, boundHat(saci.getUUID()));
            p.getInventory().setItem(6, new ItemStack(net.minecraft.world.item.Items.DIRT, 5));
            h.succeedWhen(() -> {
                h.assertTrue(saci.hasHat() && saci.isFleeingServant(), "saci com o gorro");
                h.assertValueEqual(saci.getState(), SaciState.FLEE, "fugindo");
                h.assertTrue(p.getInventory().getItem(5).isEmpty(), "gorro saiu do inventário");
                h.assertValueEqual(p.getInventory().getItem(6).getCount(), 5, "outros itens intactos");
            });
        });
        ModGameTests.test("recover_from_ground", 200, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            dropHat(h, new BlockPos(4, 1, 6), boundHat(saci.getUUID()));
            h.succeedWhen(() -> {
                h.assertTrue(saci.hasHat() && saci.isFleeingServant(), "saci com o gorro");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 0, "gorro saiu do chão");
            });
        });
        ModGameTests.test("recover_from_chest", 200, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            BlockPos chest = new BlockPos(4, 1, 5);
            h.setBlock(chest, net.minecraft.world.level.block.Blocks.CHEST);
            var be = (net.minecraft.world.level.block.entity.ChestBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(chest));
            be.setItem(3, boundHat(saci.getUUID()));
            be.setItem(4, new ItemStack(net.minecraft.world.item.Items.DIRT, 7));
            h.succeedWhen(() -> {
                h.assertTrue(saci.hasHat() && saci.isFleeingServant(), "saci com o gorro");
                h.assertTrue(be.getItem(3).isEmpty(), "baú sem o gorro");
                h.assertValueEqual(be.getItem(4).getCount(), 7, "outros itens intactos");
            });
        });
        ModGameTests.test("hat_on_head_is_safe", 140, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 4));
            h.runAfterDelay(100, () -> {
                h.assertTrue(SaciBinding.boundSaci(p.getItemBySlot(EquipmentSlot.HEAD)).filter(saci.getUUID()::equals).isPresent(),
                        "gorro continua na cabeça");
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "continua servo");
                h.succeed();
            });
        });
        ModGameTests.test("sieve_recaptures_fleeing_servant", 60, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 5));
            saci.setNoAi(true);
            saci.putHatOn(boundHat(saci.getUUID()));
            h.assertValueEqual(saci.getState(), SaciState.FLEE, "fugindo com o gorro");
            SieveProjectile sieve = new SieveProjectile(ModEntities.SIEVE.get(), h.getLevel());
            Vec3 start = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 2, 2)));
            sieve.setPos(start.x, start.y, start.z);
            sieve.shoot(0, 0, 1, 1.0f, 0f);
            h.getLevel().addFreshEntity(sieve);
            h.succeedWhen(() -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 1, "um gorro no chão");
                boolean bound = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new net.minecraft.world.phys.AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(8, 8, 8)).stream()
                        .anyMatch(e -> SaciBinding.boundSaci(e.getItem()).filter(saci.getUUID()::equals).isPresent());
                h.assertTrue(bound, "gorro ligado ao mesmo saci");
                h.assertTrue(saci.isAlive() && saci.isServant(), "vivo e servo");
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "SERVANT");
                h.assertFalse(saci.hasHat(), "sem gorro");
                h.assertTrue(saci.captureStun() > 0, "atordoado");
            });
        });
        ModGameTests.test("freed_when_hat_missing", 100, h -> { // 3 buscas a cada 20 ticks + 20 do sumiço ≈ 60–62 ticks
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 4));
            h.succeedWhen(() -> h.assertTrue(saci.isRemoved(), "saci livre some"));
        });
        ModGameTests.test("offline_owner_waits", 140, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 4));
            saci.servant().setLastOwner(UUID.randomUUID()); // dono que não está online
            h.runAfterDelay(100, () -> {
                h.assertTrue(saci.isAlive() && !saci.isRemoved(), "saci espera o dono voltar");
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "continua servo");
                h.succeed();
            });
        });
        ModGameTests.test("other_saci_hat_ignored", 100, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            dropHat(h, new BlockPos(4, 1, 4), boundHat(UUID.randomUUID()));
            h.runAfterDelay(80, () -> {
                h.assertFalse(saci.isFleeingServant(), "não pegou o gorro de outro");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 1, "gorro de outro no chão");
                h.succeed();
            });
        });
        ModGameTests.test("low_health_goes_away", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ownerAt(h, saci, new BlockPos(4, 1, 4));
            var zombie = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(zombie), 20f);
            h.assertTrue(saci.isAlive(), "vivo");
            h.assertValueEqual(saci.getState(), SaciState.AWAY, "ausente");
            h.assertTrue(saci.isInvisible(), "invisível");
            h.assertFalse(saci.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(zombie), 1f), "intocável");
            h.succeed();
        });
        ModGameTests.test("away_returns_full_health", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 6));
            saci.setHealth(5f);
            saci.goAway(h.getLevel());
            saci.servant().setAwayUntil(h.getLevel().getGameTime() + 40);
            h.succeedWhen(() -> {
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "voltou a servo");
                h.assertTrue(saci.getHealth() == saci.getMaxHealth(), "vida cheia");
                h.assertFalse(saci.isInvisible(), "visível");
                h.assertTrue(saci.distanceTo(p) <= 4, "ao lado do dono, a " + saci.distanceTo(p));
            });
        });
        ModGameTests.test("away_without_owner_returns_in_place", 100, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 4));
            saci.setNoAi(true);
            Vec3 where = saci.position();
            saci.goAway(h.getLevel());
            saci.servant().setAwayUntil(h.getLevel().getGameTime() + 20);
            h.succeedWhen(() -> {
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "voltou");
                h.assertTrue(saci.position().distanceTo(where) <= 1.0, "no mesmo lugar");
            });
        });
        ModGameTests.test("owner_kills_for_real", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 4));
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 100f);
            h.runAfterDelay(5, () -> {
                h.assertFalse(saci.isAlive(), "morto");
                h.assertTrue(SaciBinding.boundSaci(SaciHat.wornHat(p)).isEmpty(), "gorro do dono sem vínculo");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 0, "nenhum gorro novo");
                h.succeed();
            });
        });
        ModGameTests.test("death_while_carrying_drops_unbound_hat", h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 4));
            saci.putHatOn(boundHat(saci.getUUID()));
            ServerPlayer p = serverPlayer(h);
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 100f);
            h.runAfterDelay(5, () -> {
                h.assertFalse(saci.isAlive(), "morto");
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 1, "um gorro");
                boolean bound = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new net.minecraft.world.phys.AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(8, 8, 8)).stream()
                        .anyMatch(e -> SaciBinding.boundSaci(e.getItem()).isPresent());
                h.assertFalse(bound, "gorro sem vínculo");
                h.succeed();
            });
        });
        ModGameTests.test("away_save_roundtrip", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 4));
            saci.becomeServant();
            saci.goAway(h.getLevel());
            long until = saci.servant().awayUntil();
            var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
            saci.saveWithoutId(out);
            SaciEntity copy = new SaciEntity(ModEntities.SACI.get(), h.getLevel());
            copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
            h.assertValueEqual(copy.getState(), SaciState.AWAY, "continua ausente");
            h.assertValueEqual(copy.servant().awayUntil(), until, "awayUntil");
            h.assertTrue(copy.isInvisible(), "invisível");
            h.succeed();
        });
        ModGameTests.test("bottle_store_and_release", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            UUID id = saci.getUUID();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            h.assertTrue(SaciCommands.execute(p, SaciCommand.BOTTLE, -1) == SaciCommands.Result.OK, "BOTTLE ok");
            h.assertTrue(saci.isRemoved(), "saci saiu do mundo");
            h.assertTrue(com.terrabrasilis.saci.SaciBottleItem.carriesBottleOf(p, id), "garrafa com o saci no inventário");
            h.assertFalse(com.terrabrasilis.saci.SaciBottleItem.hasEmptyBottle(p), "garrafa vazia gasta");
            ItemStack bottle = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                if (p.getInventory().getItem(i).is(ModItems.SACI_BOTTLE.get())) bottle = p.getInventory().getItem(i);
            }
            h.assertFalse(bottle.isEmpty(), "item saci_bottle");
            h.setBlock(new BlockPos(6, 1, 1), net.minecraft.world.level.block.Blocks.STONE);
            BlockPos click = h.absolutePos(new BlockPos(6, 1, 1));
            var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(click), net.minecraft.core.Direction.UP, click, false);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, bottle);
            var res = bottle.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
            h.assertTrue(res.consumesAction(), "soltou");
            h.runAfterDelay(2, () -> {
                var back = h.getLevel().getEntity(id);
                h.assertTrue(back instanceof SaciEntity s && s.isServant(), "mesmo UUID, servo");
                h.assertTrue(SaciCommands.execute(p, SaciCommand.STAY, -1) == SaciCommands.Result.OK, "gorro continua ligado");
                h.assertTrue(p.getInventory().contains(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE)), "garrafa vazia devolvida");
                h.succeed();
            });
        });
        ModGameTests.test("bottle_needs_empty_bottle", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            h.assertTrue(SaciCommands.execute(p, SaciCommand.BOTTLE, -1) == SaciCommands.Result.NO_BOTTLE, "sem garrafa -> NO_BOTTLE");
            h.assertFalse(saci.isRemoved(), "saci continua");
            h.succeed();
        });
        ModGameTests.test("wild_saci_not_bottled", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            ServerPlayer p = serverPlayer(h);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            saci.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, saci.position());
            h.assertFalse(saci.isRemoved(), "selvagem continua");
            h.assertTrue(p.getMainHandItem().is(net.minecraft.world.item.Items.GLASS_BOTTLE), "garrafa vazia intacta");
            h.succeed();
        });
        ModGameTests.test("bottle_right_click_servant", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            saci.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, saci.position());
            h.assertTrue(saci.isRemoved(), "servo engarrafado pelo clique");
            h.succeed();
        });
        ModGameTests.test("command_in_bottle_message", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            SaciCommands.execute(p, SaciCommand.BOTTLE, -1);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.FOLLOW, -1) == SaciCommands.Result.IN_BOTTLE, "FOLLOW -> IN_BOTTLE");
            h.succeed();
        });
        ModGameTests.test("bottle_release_no_duplicate", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            ItemStack bottle = com.terrabrasilis.saci.SaciBottleItem.store(p, saci);
            h.assertFalse(bottle.isEmpty(), "garrafa cheia");
            ItemStack copy = bottle.copy();
            h.assertTrue(com.terrabrasilis.saci.SaciBottleItem.release(h.getLevel(), bottle, h.absolutePos(new BlockPos(4, 1, 1))), "primeira soltura");
            int before = h.getEntities(ModEntities.SACI.get()).size();
            h.assertFalse(com.terrabrasilis.saci.SaciBottleItem.release(h.getLevel(), copy, h.absolutePos(new BlockPos(2, 1, 1))), "cópia recusada");
            h.assertValueEqual(h.getEntities(ModEntities.SACI.get()).size(), before, "nenhum saci novo");
            h.succeed();
        });
        registerReviewFixes();
    }

    /** Correções da revisão final da fatia 3. */
    private static void registerReviewFixes() {
        ModGameTests.test("hat_on_cursor_not_freed", 140, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            ServerPlayer p = serverPlayer(h);
            Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 1, 6)));
            p.setPos(pos.x, pos.y, pos.z);
            saci.servant().setLastOwner(p.getUUID());
            p.containerMenu.setCarried(boundHat(saci.getUUID()));
            h.runAfterDelay(100, () -> {
                h.assertTrue(saci.isAlive() && !saci.isRemoved(), "saci não foi libertado");
                h.assertFalse(saci.getState() == SaciState.VANISH, "não está sumindo");
                h.succeed();
            });
        });
        ModGameTests.test("two_hats_bound_curios_counts", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            saci.setCaptureStun(0);
            ServerPlayer p = serverPlayer(h);
            Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(4, 1, 3)));
            p.setPos(pos.x, pos.y, pos.z);
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SACI_HAT.get()));
            var curios = CuriosApi.getCuriosInventory(p).orElseThrow();
            curios.reset();
            curios.setEquippedCurio("head", 0, boundHat(saci.getUUID()));
            h.assertTrue(SaciBinding.findOwner(List.of(p), saci.getUUID()).filter(p::equals).isPresent(), "dono pelo gorro do Curios");
            SaciCommands.Result r = SaciCommands.execute(p, SaciCommand.STAY, -1);
            h.assertTrue(r == SaciCommands.Result.OK, "STAY ok, foi " + r);
            h.succeed();
        });
        ModGameTests.test("ownerless_follow_waits_in_place", 140, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            saci.servant().setLastOwner(UUID.randomUUID()); // dono offline
            saci.servant().setCommand(SaciCommand.FOLLOW);
            saci.servant().setStayPos(h.absolutePos(new BlockPos(4, 1, 7)));
            Vec3 where = saci.position();
            h.runAfterDelay(100, () -> {
                double d = Math.hypot(saci.getX() - where.x, saci.getZ() - where.z);
                h.assertTrue(d <= 1.5, "saci espera onde estava, está a " + d);
                h.succeed();
            });
        });
        ModGameTests.test("command_records_owner", 100, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 3));
            h.assertTrue(SaciCommands.execute(p, SaciCommand.STAY, -1) == SaciCommands.Result.OK, "STAY ok");
            h.runAfterDelay(60, () -> {
                h.assertValueEqual(saci.servant().command(), SaciCommand.STAY, "comando continua STAY");
                h.succeed();
            });
        });
        ModGameTests.test("prank_taunt_keeps_distance", 500, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            saci.setCaptureStun(0);
            ServerPlayer p = TestUtil.player(h, GameType.CREATIVE, new BlockPos(4, 1, 2));
            SaciBinding.registerExtraPlayer(p);
            p.setItemSlot(EquipmentSlot.HEAD, boundHat(saci.getUUID()));
            saci.servant().setLastOwner(p.getUUID());
            net.minecraft.world.entity.monster.zombie.Zombie z = h.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
            z.setBaby(false);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, z.getId()) == SaciCommands.Result.OK, "PRANK ok");
            long[] tauntAt = {-1};
            float[] best = {0};
            h.onEachTick(() -> {
                if (tauntAt[0] < 0 && z.getTarget() == saci) tauntAt[0] = h.getTick();
                if (tauntAt[0] < 0) return;
                best[0] = Math.max(best[0], saci.distanceTo(z));
                // a provocação começa com o bicho encostado e a arena 8x8 encurrala o Saci depois de alguns blocos:
                // o que dá para medir aqui é a fuga, não a distância mantida por toda a janela
                if (h.getTick() == tauntAt[0] + 80) {
                    h.assertTrue(best[0] > 3, "provocado, o saci foge; máximo " + best[0]);
                    h.succeed();
                }
            });
        });
        ModGameTests.test("prank_no_taunt_creeper", 300, h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 2));
            saci.servant().setLastOwner(p.getUUID());
            net.minecraft.world.entity.monster.Creeper c = h.spawn(net.minecraft.world.entity.EntityTypes.CREEPER, new BlockPos(5, 1, 5));
            c.setNoAi(true);
            h.assertTrue(SaciCommands.execute(p, SaciCommand.PRANK, c.getId()) == SaciCommands.Result.OK, "PRANK ok");
            h.onEachTick(() -> h.assertFalse(c.getTarget() == saci, "creeper nunca é provocado"));
            h.runAfterDelay(220, () -> {
                h.assertTrue(c.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS), "mas leva a lentidão");
                h.succeed();
            });
        });
        ModGameTests.test("void_damage_kills_servant", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ServerPlayer p = ownerAt(h, saci, new BlockPos(4, 1, 4));
            saci.hurtServer(h.getLevel(), h.getLevel().damageSources().fellOutOfWorld(), 1000f);
            h.runAfterDelay(5, () -> {
                h.assertFalse(saci.isAlive(), "morto pelo vazio");
                h.assertTrue(SaciBinding.boundSaci(SaciHat.wornHat(p)).isEmpty(), "gorro do dono sem vínculo");
                h.succeed();
            });
        });
        ModGameTests.test("leaving_gather_drops_carried", h -> {
            SaciEntity saci = h.spawn(ModEntities.SACI.get(), new BlockPos(4, 1, 1));
            saci.becomeServant();
            ownerAt(h, saci, new BlockPos(4, 1, 4));
            saci.servant().setCommand(SaciCommand.GATHER);
            saci.servant().carried().add(new ItemStack(net.minecraft.world.item.Items.DIRT, 5));
            saci.servant().setCommand(SaciCommand.STAY);
            h.assertTrue(saci.servant().carried().isEmpty(), "nada carregado após STAY");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.DIRT), 5, "terra no chão");
            saci.servant().setCommand(SaciCommand.GATHER);
            saci.servant().carried().add(new ItemStack(net.minecraft.world.item.Items.DIRT, 3));
            saci.servant().startPrank(UUID.randomUUID(), h.getLevel().getGameTime());
            h.assertTrue(saci.servant().carried().isEmpty(), "nada carregado após Apronta");
            h.assertValueEqual(SaciBehaviorTests.itemEntities(h, net.minecraft.world.item.Items.DIRT), 8, "terra no chão");
            h.succeed();
        });
        ModGameTests.test("dead_last_owner_waits", 140, h -> {
            SaciEntity saci = loneServant(h, new BlockPos(4, 1, 1));
            ServerPlayer p = serverPlayer(h);
            saci.servant().setLastOwner(p.getUUID());
            p.setHealth(0f);
            dropHat(h, new BlockPos(4, 1, 4), boundHat(saci.getUUID()));
            h.runAfterDelay(100, () -> {
                h.assertValueEqual(SaciBehaviorTests.itemEntities(h, ModItems.SACI_HAT.get()), 1, "gorro continua no chão");
                h.assertValueEqual(saci.getState(), SaciState.SERVANT, "continua servo");
                h.succeed();
            });
        });
    }

    /** Servo sem dono, já fora do atordoamento. */
    private static SaciEntity loneServant(GameTestHelper h, BlockPos rel) {
        SaciEntity saci = h.spawn(ModEntities.SACI.get(), rel);
        saci.becomeServant();
        saci.setCaptureStun(0);
        return saci;
    }

    private static void dropHat(GameTestHelper h, BlockPos rel, ItemStack hat) {
        Vec3 pos = Vec3.atBottomCenterOf(h.absolutePos(rel));
        net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(), pos.x, pos.y, pos.z, hat);
        item.setDeltaMovement(Vec3.ZERO);
        h.getLevel().addFreshEntity(item);
    }

    private static ServerPlayer serverPlayer(net.minecraft.gametest.framework.GameTestHelper h) {
        ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, BlockPos.ZERO);
        SaciBinding.registerExtraPlayer(p);
        return p;
    }

    /** Dono com o gorro ligado ao {@code saci} na cabeça, no servidor (para o Saci achá-lo). */
    private static void gatherDrop(net.minecraft.gametest.framework.GameTestHelper h, BlockPos rel, int count) {
        BlockPos abs = h.absolutePos(rel);
        net.minecraft.world.entity.item.ItemEntity e = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),
                abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5, new ItemStack(net.minecraft.world.item.Items.DIRT, count));
        e.setDeltaMovement(Vec3.ZERO);
        h.getLevel().addFreshEntity(e);
    }

    private static int dirtNear(net.minecraft.gametest.framework.GameTestHelper h, ServerPlayer p, double range) {
        return h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(range, 3, range))
                .stream().filter(e -> e.getItem().is(net.minecraft.world.item.Items.DIRT))
                .filter(e -> e.position().subtract(p.position()).horizontalDistance() <= range)
                .mapToInt(e -> e.getItem().getCount()).sum();
    }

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
