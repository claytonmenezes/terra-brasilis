package com.terrabrasilis.gametest;

import com.terrabrasilis.compat.jade.JadeText;
import com.terrabrasilis.compat.jade.SaciJadeData;
import com.terrabrasilis.iara.IaraState;
import com.terrabrasilis.registry.ModEntities;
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
