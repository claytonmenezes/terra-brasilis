package com.terrabrasilis.gametest;

import com.terrabrasilis.matinta.MatintaEntity;
import com.terrabrasilis.matinta.MatintaState;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import com.terrabrasilis.registry.ModTags;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Matinta Pereira: entidade base, formas de pássaro e de velha. */
final class MatintaTests {
    private MatintaTests() {}

    static void register() {
        ModGameTests.test("matinta_egg_spawns_collecting", h -> {
            BlockPos ground = new BlockPos(3, 0, 3);
            h.setBlock(ground, Blocks.STONE);
            ServerPlayer p = TestUtil.player(h, GameType.CREATIVE, new BlockPos(1, 1, 1));
            ItemStack egg = new ItemStack(ModItems.MATINTA_SPAWN_EGG.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, egg);
            BlockPos click = h.absolutePos(ground);
            var hit = new BlockHitResult(Vec3.atCenterOf(click), Direction.UP, click, false);
            h.assertTrue(egg.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit)).consumesAction(), "o ovo foi usado");
            List<MatintaEntity> found = h.getLevel().getEntitiesOfClass(MatintaEntity.class, new AABB(click).inflate(3));
            h.assertValueEqual(found.size(), 1, "uma Matinta saiu do ovo");
            MatintaEntity m = found.getFirst();
            h.assertValueEqual(m.getState(), MatintaState.COLLECTING, "sai do ovo como a velha");
            h.assertValueEqual(m.getHealth(), MatintaEntity.MAX_HEALTH, "vida cheia");
            h.assertValueEqual(m.getMaxHealth(), 120f, "vida máxima 120");
            h.assertTrue(m.getDebtor().isEmpty(), "sem devedor");
            h.succeed();
        });
        ModGameTests.test("matinta_dimensions_follow_form", h -> {
            MatintaEntity m = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            m.setState(MatintaState.PERCHED);
            h.assertTrue(MatintaState.PERCHED.isBird() && MatintaState.LEAVING.isBird(), "pousada e indo embora: pássaro");
            h.assertFalse(MatintaState.COLLECTING.isBird() || MatintaState.FIGHTING.isBird(), "cobrando e lutando: velha");
            h.assertTrue(m.getBbHeight() < 0.6f, "pássaro baixinho: " + m.getBbHeight());
            m.setState(MatintaState.FIGHTING);
            h.assertTrue(m.getBbHeight() > 1.5f, "velha alta: " + m.getBbHeight());
            m.setState(MatintaState.LEAVING);
            h.assertTrue(m.getBbHeight() < 0.6f, "voltou a ser pássaro: " + m.getBbHeight());
            h.succeed();
        });
        ModGameTests.test("matinta_leave_removes", h -> {
            MatintaEntity m = h.spawn(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            double startY = m.getY();
            m.leave();
            h.assertValueEqual(m.getState(), MatintaState.LEAVING, "estado LEAVING");
            h.runAfterDelay(20, () -> h.assertTrue(m.isRemoved() || m.getY() > startY + 1, "sobe voando: " + (m.getY() - startY)));
            h.runAfterDelay(80, () -> {
                h.assertTrue(m.isRemoved(), "removida em até 80 ticks");
                AABB area = new AABB(h.absolutePos(BlockPos.ZERO)).inflate(16);
                h.assertValueEqual(h.getLevel().getEntitiesOfClass(ItemEntity.class, area).size(), 0, "nenhum item no chão");
                h.assertValueEqual(h.getLevel().getEntitiesOfClass(ExperienceOrb.class, area).size(), 0, "nenhuma experiência");
                h.succeed();
            });
        });
        ModGameTests.test("matinta_state_saved", h -> {
            MatintaEntity m = h.spawnWithNoFreeWill(ModEntities.MATINTA.get(), new BlockPos(3, 1, 3));
            UUID debtor = UUID.randomUUID();
            m.setState(MatintaState.FIGHTING);
            m.setDebtor(debtor);
            MatintaEntity copy = reload(h, m);
            h.assertValueEqual(copy.getState(), MatintaState.FIGHTING, "estado salvo");
            h.assertValueEqual(copy.getDebtor().orElse(null), debtor, "devedor salvo");
            h.assertTrue(copy.getBbHeight() > 1.5f, "recarregada lutando, tamanho de velha: " + copy.getBbHeight());
            m.setState(MatintaState.PERCHED);
            MatintaEntity bird = reload(h, m);
            h.assertValueEqual(bird.getState(), MatintaState.PERCHED, "pássaro salvo");
            h.assertTrue(bird.getBbHeight() < 0.6f, "recarregada pássaro, tamanho de pássaro: " + bird.getBbHeight());
            h.succeed();
        });
        ModGameTests.test("matinta_in_tags", h -> {
            var holder = ModEntities.MATINTA.get().builtInRegistryHolder();
            h.assertTrue(holder.is(ModTags.Entities.AIR_CREATURES), "criatura do ar");
            h.assertTrue(holder.is(ModTags.Entities.BOSSES), "chefe");
            h.succeed();
        });
    }

    static MatintaEntity reload(GameTestHelper h, MatintaEntity m) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        m.saveWithoutId(out);
        MatintaEntity copy = new MatintaEntity(ModEntities.MATINTA.get(), h.getLevel());
        copy.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), out.buildResult()));
        return copy;
    }
}
