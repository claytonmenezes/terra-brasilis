package com.terrabrasilis.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.terrabrasilis.guia.GuideGift;
import com.terrabrasilis.registry.ModAttachments;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.ModList;

/** Almanaque (guia do GuideME) e descrições dos itens (chaves do Item Descriptions). */
final class GuideTests {
    private static final String GUIDE_DIR = "assets/terrabrasilis/guides/terrabrasilis/guide";

    private GuideTests() {}

    static void register() {
        ModGameTests.test("guide_gift_rule", h -> {
            h.assertTrue(GuideGift.shouldGive(true, false), "com GuideME e sem ter recebido: entrega");
            h.assertFalse(GuideGift.shouldGive(true, true), "já recebeu: não entrega de novo");
            h.assertFalse(GuideGift.shouldGive(false, false), "sem GuideME: não entrega");
            h.succeed();
        });
        ModGameTests.test("guide_gift_once_per_player", h -> {
            boolean guideme = ModList.get().isLoaded(GuideGift.GUIDEME_MOD_ID);
            ServerPlayer p = TestUtil.player(h, GameType.SURVIVAL, new BlockPos(1, 2, 1));
            h.assertFalse(GuideGift.giveOnce(p, false), "sem GuideME não entrega");
            h.assertFalse(p.getData(ModAttachments.GUIDE_GIVEN), "sem GuideME não marca como entregue");
            if (!guideme) {
                h.assertTrue(GuideGift.createGuide(p.registryAccess()).isEmpty(), "sem GuideME o exemplar é vazio");
                h.succeed();
                return;
            }
            ItemStack guide = GuideGift.createGuide(p.registryAccess());
            h.assertFalse(guide.isEmpty(), "com GuideME o exemplar existe");
            h.assertTrue(guide.getItem().toString().equals("guideme:guide"), "item genérico do GuideME, é " + guide.getItem());
            h.assertTrue(GuideGift.giveOnce(p, true), "primeira entrada: entrega");
            h.assertFalse(GuideGift.giveOnce(p, true), "segunda entrada: não entrega");
            int count = 0;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                if (p.getInventory().getItem(i).getItem() == guide.getItem()) count += p.getInventory().getItem(i).getCount();
            }
            h.assertTrue(count == 1, "um exemplar no inventário, há " + count);
            h.succeed();
        });
        ModGameTests.test("lore_for_every_item_and_block", h -> {
            for (String lang : List.of("pt_br", "en_us")) {
                JsonObject json = readJson("assets/terrabrasilis/lang/" + lang + ".json");
                List<String> missing = new ArrayList<>();
                for (String key : json.keySet()) {
                    boolean named = key.startsWith("item.terrabrasilis.") || key.startsWith("block.terrabrasilis.");
                    String id = key.substring(key.indexOf('.', key.indexOf('.') + 1) + 1);
                    if (!named || id.contains(".") || id.endsWith("_spawn_egg") || id.equals("guide")) continue;
                    String lore = "lore.terrabrasilis." + id;
                    if (!json.has(lore) || json.get(lore).getAsString().isBlank()) missing.add(lang + ":" + lore);
                }
                h.assertTrue(missing.isEmpty(), "descrições faltando: " + missing);
            }
            h.succeed();
        });
        ModGameTests.test("guide_pages_translated", h -> {
            Path root = resource(GUIDE_DIR + "/index.md").getParent();
            h.assertTrue(Files.isDirectory(root), "pasta do guia não encontrada: " + root);
            List<String> missing = new ArrayList<>();
            int pages = 0;
            try (Stream<Path> files = Files.walk(root)) {
                for (Path page : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".md"))::iterator) {
                    String rel = root.relativize(page).toString().replace('\\', '/');
                    if (rel.startsWith("_")) continue;
                    pages++;
                    if (!Files.exists(root.resolve("_pt_br").resolve(rel))) missing.add(rel);
                }
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            h.assertTrue(pages >= 8, "o guia deveria ter ao menos 8 páginas, tem " + pages);
            h.assertTrue(missing.isEmpty(), "páginas sem tradução em _pt_br: " + missing);
            h.succeed();
        });
    }

    private static Path resource(String path) {
        try {
            java.net.URL url = GuideTests.class.getResource("/" + path);
            if (url == null) throw new IllegalStateException("recurso não encontrado: " + path);
            return Path.of(url.toURI());
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonObject readJson(String path) {
        try {
            return JsonParser.parseString(Files.readString(resource(path))).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
