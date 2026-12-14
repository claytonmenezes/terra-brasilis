package com.terrabrasilis.gametest;

import static com.terrabrasilis.gametest.CucaTests.fighter;
import static com.terrabrasilis.gametest.CucaTests.hurt;
import static com.terrabrasilis.gametest.CucaTests.lair;

import com.terrabrasilis.cuca.CucaHeadBlock;
import com.terrabrasilis.cuca.CucaState;
import com.terrabrasilis.cuca.CucaVictory;
import com.terrabrasilis.registry.ModBlocks;
import com.terrabrasilis.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;

/** A vitória sobre a Cuca: Escamas, a Cabeça, a conquista e o anúncio. */
final class CucaRewardTests {
    private CucaRewardTests() {}

    static void register() {
        ModGameTests.bigTest("cuca_drops", 100, h -> {
            CucaTests.Lair lair = lair(h);
            ServerLevel level = h.getLevel();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            lair.cauldron().awaken(p);
            hurt(lair, level, lair.cuca().damageSources().playerAttack(p), 5000f);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, lair.cauldron().arena());
            int scales = drops.stream().filter(i -> i.getItem().is(ModItems.CUCA_SCALE.get())).mapToInt(i -> i.getItem().getCount()).sum();
            int heads = drops.stream().filter(i -> i.getItem().is(ModItems.CUCA_HEAD.get())).mapToInt(i -> i.getItem().getCount()).sum();
            h.assertTrue(scales >= CucaVictory.MIN_SCALES && scales <= CucaVictory.MAX_SCALES, "6 a 8 Escamas (" + scales + ")");
            h.assertTrue(heads == 1, "uma Cabeça (" + heads + ")");
            h.assertTrue(new ItemStack(ModItems.CUCA_SCALE.get()).has(DataComponents.DAMAGE_RESISTANT), "a Escama não queima");
            h.assertTrue(drops.stream().allMatch(i -> i.getAge() < 0), "as recompensas não somem no chão");
            drops.forEach(ItemEntity::discard);
            h.succeed();
        });
        ModGameTests.bigTest("victory_grants_advancement", 100, h -> {
            CucaTests.Lair lair = lair(h);
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3), outsider = fighter(h, GameType.SURVIVAL, 0, 40);
            h.assertTrue(h.getLevel().getServer().getAdvancements().get(CucaVictory.ADVANCEMENT) != null, "a conquista existe");
            h.assertFalse(CucaVictory.hasWon(p), "antes da vitória, não tem");
            lair.cauldron().awaken(p);
            hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(p), 5000f);
            h.assertTrue(CucaVictory.hasWon(p), "quem lutou ganha a conquista");
            h.assertFalse(CucaVictory.hasWon(outsider), "quem estava fora do salão, não");
            h.getLevel().getEntitiesOfClass(ItemEntity.class, lair.cauldron().arena()).forEach(ItemEntity::discard);
            h.succeed();
        });
        ModGameTests.bigTest("victory_announces_in_chat", 100, h -> {
            CucaTests.Lair lair = lair(h);
            ServerPlayer a = fighter(h, GameType.SURVIVAL, 0, 3), b = fighter(h, GameType.SURVIVAL, 3, 3);
            lair.cauldron().awaken(a);
            List<ServerPlayer> victors = CucaVictory.victors(h.getLevel(), lair.cauldron());
            h.assertTrue(victors.contains(a) && victors.contains(b) && victors.size() == 2, "os dois que estão no salão são os vencedores");
            String text = CucaVictory.announcement(victors).getString();
            h.assertTrue(text.contains(a.getDisplayName().getString()), "o anúncio traz o nome de quem venceu (" + text + ")");
            hurt(lair, h.getLevel(), lair.cuca().damageSources().playerAttack(a), 5000f); // o anúncio de verdade não pode quebrar
            h.getLevel().getEntitiesOfClass(ItemEntity.class, lair.cauldron().arena()).forEach(ItemEntity::discard);
            h.succeed();
        });
        ModGameTests.bigTest("defeated_lair_stays_empty", 100, h -> {
            CucaTests.Lair lair = lair(h);
            ServerLevel level = h.getLevel();
            ServerPlayer p = fighter(h, GameType.SURVIVAL, 0, 3);
            lair.cauldron().awaken(p);
            hurt(lair, level, lair.cuca().damageSources().playerAttack(p), 5000f);
            level.getEntitiesOfClass(ItemEntity.class, lair.cauldron().arena()).forEach(ItemEntity::discard);
            var tag = lair.cauldron().saveWithoutMetadata(level.registryAccess());
            lair.cauldron().loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
            h.assertTrue(lair.cauldron().getState() == CucaState.DEFEATED, "o covil vencido continua vencido depois de salvar e carregar");
            h.runAfterDelay(45, () -> {
                h.assertTrue(lair.cauldron().cucaEntity() == null && lair.cauldron().getState() == CucaState.DEFEATED, "com gente por perto, nenhuma Cuca nova aparece");
                h.succeed();
            });
        });
        ModGameTests.test("cuca_head_faces_who_places_it", h -> {
            BlockPos pos = new BlockPos(3, 1, 3);
            h.setBlock(pos, ModBlocks.CUCA_HEAD.get().defaultBlockState().setValue(CucaHeadBlock.FACING, Direction.EAST));
            h.assertTrue(h.getBlockState(pos).getValue(CucaHeadBlock.FACING) == Direction.EAST, "a Cabeça guarda para onde está virada");
            h.assertTrue(ModItems.CUCA_HEAD.get().getBlock() == ModBlocks.CUCA_HEAD.get(), "o item coloca o bloco");
            h.succeed();
        });
    }
}
