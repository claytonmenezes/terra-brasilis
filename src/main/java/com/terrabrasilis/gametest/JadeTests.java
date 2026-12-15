package com.terrabrasilis.gametest;

import com.terrabrasilis.compat.jade.JadeText;
import com.terrabrasilis.compat.jade.SaciJadeData;
import com.terrabrasilis.curupira.CurupiraState;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.iara.IaraState;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModItems;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.saci.SaciBinding;
import com.terrabrasilis.saci.SaciCommand;
import com.terrabrasilis.saci.SaciEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Texto dos balões do Jade (compat/jade). Compara chaves de tradução e argumentos, não o texto traduzido. */
final class JadeTests {
    private JadeTests() {}

    static void register() {
        ModGameTests.test("jade_saci_servant_lines", h -> {
            SaciEntity saci = h.spawnWithNoFreeWill(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            saci.becomeServant();
            ServerPlayer owner = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
            SaciBinding.registerExtraPlayer(owner); // jogador falso conta como online
            saci.servant().recordOwner(owner);
            saci.servant().setCommand(SaciCommand.STAY);
            List<Component> lines = saciLines(h, saci);
            h.assertValueEqual(lines.size(), 2, "dono e comando: " + lines);
            assertKey(h, lines.get(0), "jade.terrabrasilis.saci.owner");
            h.assertValueEqual(arg(lines.get(0), 0), owner.getName().getString(), "nome do dono");
            assertKey(h, lines.get(1), "jade.terrabrasilis.saci.command");
            assertKey(h, (Component) arg(lines.get(1), 0), "saci.command.terrabrasilis.stay");
            h.succeed();
        });
        ModGameTests.test("jade_saci_owner_offline", h -> {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean(SaciJadeData.OWNER_KNOWN, true);
            tag.putString(SaciJadeData.COMMAND, "follow");
            List<Component> lines = JadeText.saciLines(tag, h.getLevel().registryAccess());
            assertKey(h, lines.get(0), "jade.terrabrasilis.saci.owner_offline");
            h.succeed();
        });
        ModGameTests.test("jade_saci_owner_online_without_hat", h -> {
            // dono online que tirou o gorro: o Saci continua servo dele, o balão mostra o nome (não "fora do jogo")
            SaciEntity saci = h.spawnWithNoFreeWill(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            saci.becomeServant();
            ServerPlayer owner = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(4, 1, 4));
            SaciBinding.registerExtraPlayer(owner);
            saci.servant().setLastOwner(owner.getUUID());
            CompoundTag tag = new CompoundTag();
            SaciJadeData.write(tag, saci, h.getLevel());
            h.assertValueEqual(tag.getStringOr(SaciJadeData.OWNER, "<nada>"), owner.getName().getString(), "nome do dono online");
            h.succeed();
        });
        ModGameTests.test("jade_saci_owner_offline_write", h -> {
            SaciEntity saci = h.spawnWithNoFreeWill(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            saci.becomeServant();
            saci.servant().setLastOwner(java.util.UUID.randomUUID());
            CompoundTag tag = new CompoundTag();
            SaciJadeData.write(tag, saci, h.getLevel());
            h.assertTrue(tag.getBooleanOr(SaciJadeData.OWNER_KNOWN, false), "tem dono");
            h.assertFalse(tag.contains(SaciJadeData.OWNER), "dono fora do jogo: sem nome");
            h.succeed();
        });
        ModGameTests.test("jade_saci_stolen_item", h -> {
            SaciEntity saci = h.spawnWithNoFreeWill(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            saci.setStolenItem(new ItemStack(Items.DIRT, 16));
            List<Component> lines = saciLines(h, saci);
            h.assertValueEqual(lines.size(), 1, "só o item roubado: " + lines);
            assertKey(h, lines.get(0), "jade.terrabrasilis.saci.stolen");
            h.assertValueEqual(arg(lines.get(0), 0), 16, "quantidade");
            assertKey(h, (Component) arg(lines.get(0), 1), Items.DIRT.getDescriptionId());
            h.succeed();
        });
        ModGameTests.test("jade_saci_no_stolen_item", h -> {
            SaciEntity saci = h.spawnWithNoFreeWill(ModEntities.SACI.get(), new BlockPos(2, 1, 2));
            h.assertValueEqual(saciLines(h, saci).size(), 0, "selvagem sem item: balão sem linhas novas");
            h.succeed();
        });
        ModGameTests.test("jade_iara_state_text", h -> {
            assertKey(h, JadeText.iaraState(IaraState.SEATED, true), "jade.terrabrasilis.iara.singing");
            assertKey(h, JadeText.iaraState(IaraState.SEATED, false), "jade.terrabrasilis.iara.combing");
            assertKey(h, JadeText.iaraState(IaraState.FIGHTING, false), "jade.terrabrasilis.iara.fighting");
            assertKey(h, JadeText.iaraState(IaraState.GRABBING, false), "jade.terrabrasilis.iara.grabbing");
            assertKey(h, JadeText.iaraState(IaraState.RETURNING, false), "jade.terrabrasilis.iara.returning");
            assertKey(h, JadeText.iaraState(IaraState.LEAVING, false), "jade.terrabrasilis.iara.leaving");
            h.succeed();
        });
        ModGameTests.test("jade_iara_charm_hidden_at_zero", h -> {
            h.assertTrue(JadeText.iaraCharm(0f) == null, "sem encantamento: sem linha");
            Component c = JadeText.iaraCharm(0.456f);
            assertKey(h, c, "jade.terrabrasilis.iara.charm");
            h.assertValueEqual(arg(c, 0), 46, "46%");
            h.succeed();
        });
        ModGameTests.test("jade_boitata_leaving", h -> {
            h.assertTrue(JadeText.boitataLeaving(false) == null, "não está indo embora: sem linha");
            assertKey(h, JadeText.boitataLeaving(true), "jade.terrabrasilis.boitata.leaving");
            h.succeed();
        });
        ModGameTests.test("jade_curupira_lines", h -> {
            List<Component> wary = JadeText.curupiraLines(CurupiraState.WARY, 0.42f, false);
            assertKey(h, wary.get(0), "jade.terrabrasilis.curupira.wary");
            h.assertValueEqual(arg(wary.get(0), 0), 42, "barra do jogador em %");
            assertKey(h, wary.get(1), "jade.terrabrasilis.curupira.accepts_offering");
            List<Component> calm = JadeText.curupiraLines(CurupiraState.WARY, 0f, true);
            assertKey(h, calm.get(0), "jade.terrabrasilis.curupira.watching");
            assertKey(h, calm.get(1), "jade.terrabrasilis.curupira.offered_today");
            assertKey(h, JadeText.curupiraLines(CurupiraState.FIGHTING, 0f, false).get(0), "jade.terrabrasilis.curupira.fighting");
            assertKey(h, JadeText.curupiraLines(CurupiraState.LEAVING, 0f, false).get(0), "jade.terrabrasilis.curupira.leaving");
            h.succeed();
        });
        ModGameTests.test("jade_matinta_perched", h -> {
            List<Component> lines = JadeText.matintaLines(com.terrabrasilis.matinta.MatintaState.PERCHED, false);
            h.assertValueEqual(lines.size(), 1, "uma linha");
            assertKey(h, lines.get(0), "jade.terrabrasilis.matinta.perched");
            h.succeed();
        });
        ModGameTests.test("jade_matinta_collecting", h -> {
            assertKey(h, JadeText.matintaLines(com.terrabrasilis.matinta.MatintaState.COLLECTING, false).get(0),
                    "jade.terrabrasilis.matinta.collecting");
            h.succeed();
        });
        ModGameTests.test("jade_matinta_winding_up", h -> {
            var fighting = com.terrabrasilis.matinta.MatintaState.FIGHTING;
            h.assertValueEqual(JadeText.matintaLines(fighting, false).size(), 1, "lutando, sem preparo: só o estado");
            List<Component> lines = JadeText.matintaLines(fighting, true);
            assertKey(h, lines.get(0), "jade.terrabrasilis.matinta.fighting");
            assertKey(h, lines.get(1), "jade.terrabrasilis.matinta.winding_up");
            // o aviso é só da luta: o estado sincronizado nunca o mostra pousada
            h.assertValueEqual(JadeText.matintaLines(com.terrabrasilis.matinta.MatintaState.PERCHED, true).size(), 1, "pousada: sem aviso");
            h.succeed();
        });
        ModGameTests.test("jade_cuca_lines", h -> {
            var fire = com.terrabrasilis.elemento.Element.FIRE;
            List<Component> asleep = JadeText.cucaLines(com.terrabrasilis.cuca.CucaState.SLEEPING, fire, false);
            h.assertValueEqual(asleep.size(), 1, "dormindo: uma linha");
            assertKey(h, asleep.get(0), "jade.terrabrasilis.cuca.sleeping");
            List<Component> singing = JadeText.cucaLines(com.terrabrasilis.cuca.CucaState.FIGHTING, com.terrabrasilis.elemento.Element.MATA, true);
            assertKey(h, singing.get(0), "jade.terrabrasilis.cuca.phase.mata");
            assertKey(h, singing.get(1), "jade.terrabrasilis.cuca.singing");
            h.assertValueEqual(JadeText.cucaLines(com.terrabrasilis.cuca.CucaState.FIGHTING, fire, false).size(), 1, "lutando sem cantar: só a fase");
            h.succeed();
        });
        ModGameTests.test("jade_footprint_text", h -> {
            assertKey(h, JadeText.footprint(), "jade.terrabrasilis.footprint");
            h.succeed();
        });
        ModGameTests.test("jade_crust_stage", h -> {
            List<Component> fresh = JadeText.crustLines(0);
            h.assertValueEqual(fresh.size(), 1, "estágio 1: uma linha");
            assertKey(h, fresh.get(0), "jade.terrabrasilis.crust.stage");
            h.assertValueEqual(arg(fresh.get(0), 0), 1, "estágio 1/4");
            List<Component> last = JadeText.crustLines(3);
            h.assertValueEqual(last.size(), 2, "estágio 4: estágio + aviso");
            h.assertValueEqual(arg(last.get(0), 0), 4, "estágio 4/4");
            assertKey(h, last.get(1), "jade.terrabrasilis.crust.melting");
            h.succeed();
        });
        ModGameTests.test("jade_armor_lines", h -> {
            Zombie fire = dressed(h, 1, Element.FIRE, Element.FIRE, null, null);
            List<Component> f = JadeText.armorLines(fire);
            h.assertValueEqual(f.size(), 1, "2 peças de fogo: " + f);
            assertKey(h, f.get(0), "jade.terrabrasilis.armor.pieces");
            assertKey(h, (Component) arg(f.get(0), 0), "jade.terrabrasilis.element.fire");
            h.assertValueEqual(arg(f.get(0), 1), 2, "2/4");
            Zombie water = dressed(h, 3, Element.WATER, Element.WATER, Element.WATER, Element.WATER);
            List<Component> w = JadeText.armorLines(water);
            assertKey(h, w.get(0), "jade.terrabrasilis.armor.full");
            assertKey(h, (Component) arg(w.get(0), 0), "jade.terrabrasilis.element.water");
            Zombie plain = dressed(h, 5, null, null, null, null);
            h.assertValueEqual(JadeText.armorLines(plain).size(), 0, "sem elemento: sem linhas");
            h.succeed();
        });
        ModGameTests.test("jade_armor_mata", h -> {
            Zombie z = dressed(h, 1, Element.MATA, Element.MATA, null, null);
            List<Component> lines = JadeText.armorLines(z);
            h.assertValueEqual(lines.size(), 1, "2 peças da mata: " + lines);
            assertKey(h, (Component) arg(lines.get(0), 0), "jade.terrabrasilis.element.mata");
            h.succeed();
        });
        ModGameTests.test("jade_armor_air", h -> {
            Zombie z = dressed(h, 1, Element.AIR, Element.AIR, null, null);
            List<Component> lines = JadeText.armorLines(z);
            h.assertValueEqual(lines.size(), 1, "2 peças do ar: " + lines);
            assertKey(h, (Component) arg(lines.get(0), 0), "jade.terrabrasilis.element.air");
            h.succeed();
        });
        ModGameTests.test("jade_armor_mixed_elements", h -> {
            Zombie z = dressed(h, 1, Element.FIRE, Element.FIRE, Element.WATER, Element.WATER);
            List<Component> lines = JadeText.armorLines(z);
            h.assertValueEqual(lines.size(), 2, "uma linha por elemento: " + lines);
            assertKey(h, (Component) arg(lines.get(0), 0), "jade.terrabrasilis.element.fire");
            assertKey(h, (Component) arg(lines.get(1), 0), "jade.terrabrasilis.element.water");
            h.assertValueEqual(arg(lines.get(1), 1), 2, "água 2/4");
            h.succeed();
        });
    }

    /** Zumbi parado com as peças de nióbio (cabeça, peito, pernas, pés) do elemento dado; nulo = sem a peça. */
    private static Zombie dressed(GameTestHelper h, int x, @Nullable Element head, @Nullable Element chest,
                                  @Nullable Element legs, @Nullable Element feet) {
        Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(x, 1, 2));
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        Element[] elements = {head, chest, legs, feet};
        for (int i = 0; i < 4; i++) {
            ItemStack stack = new ItemStack(items[i]);
            if (elements[i] != null) stack.set(ModDataComponents.ELEMENT.get(), elements[i]);
            z.setItemSlot(slots[i], stack);
        }
        return z;
    }

    private static List<Component> saciLines(GameTestHelper h, SaciEntity saci) {
        CompoundTag tag = new CompoundTag();
        SaciJadeData.write(tag, saci, h.getLevel());
        return JadeText.saciLines(tag, h.getLevel().registryAccess());
    }

    static void assertKey(GameTestHelper h, Component c, String key) {
        String actual = c.getContents() instanceof TranslatableContents t ? t.getKey() : c.getString();
        h.assertValueEqual(actual, key, "chave de tradução");
    }

    static Object arg(Component c, int i) {
        return ((TranslatableContents) c.getContents()).getArgs()[i];
    }
}
