package com.terrabrasilis.gametest;

import com.terrabrasilis.elemento.AirPowers;
import com.terrabrasilis.elemento.Element;
import com.terrabrasilis.registry.ModDataComponents;
import com.terrabrasilis.registry.ModEntities;
import com.terrabrasilis.registry.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Poderes do elemento ar: armas, ferramentas e armadura. */
final class AirPowerTests {
    private AirPowerTests() {}

    static void register() {
        ModGameTests.test("air_weapon_launches", h -> {
            Pig pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
            measureRise(h, pig, rise -> h.assertTrue(rise >= 3.0 && rise <= 5.0,
                    "porco golpeado com espada do ar deveria subir entre 3 e 5 blocos, subiu " + rise));
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(pig);
        });
        ModGameTests.test("air_weapon_no_launch_on_bosses", h -> {
            Mob curupira = h.spawnWithNoFreeWill(ModEntities.CURUPIRA.get(), new BlockPos(2, 1, 2));
            measureRise(h, curupira, rise -> h.assertTrue(rise <= 0.5,
                    "chefe golpeado com espada do ar não sobe mais de 0,5 bloco, subiu " + rise));
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(curupira);
        });
        ModGameTests.test("air_bonus_vs_mata_creature", h -> {
            float air = hitLoss(h, EntityTypes.BOGGED, 1, air(ModItems.NIOBIUM_STEEL_SWORD.get()));
            float plain = hitLoss(h, EntityTypes.BOGGED, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(plain > 0 && Math.abs(air - plain * AirPowers.MATA_CREATURE_BONUS) < 0.05f,
                    "contra bogged: " + air + " deveria ser 1,5× " + plain);
            h.succeed();
        });
        ModGameTests.test("air_no_bonus_vs_zombie", h -> {
            float air = hitLoss(h, EntityTypes.ZOMBIE, 1, air(ModItems.NIOBIUM_STEEL_SWORD.get()));
            float plain = hitLoss(h, EntityTypes.ZOMBIE, 6, new ItemStack(ModItems.NIOBIUM_STEEL_SWORD.get()));
            h.assertTrue(plain > 0 && Math.abs(air - plain) < 0.05f, "contra zumbi: " + air + " deveria ser igual a " + plain);
            h.succeed();
        });
        ModGameTests.test("launch_applies_to_players", h -> {
            ServerPlayer victim = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(2, 1, 2));
            EmbeddedChannel channel = (EmbeddedChannel) victim.connection.getConnection().channel();
            channel.outboundMessages().clear();
            MataPowerTests.attacker(h, 2, air(ModItems.NIOBIUM_STEEL_SWORD.get())).attack(victim);
            // quem move o jogador é o cliente: o arremesso tem de chegar a ele num pacote de velocidade
            double up = channel.outboundMessages().stream()
                    .filter(m -> m instanceof ClientboundSetEntityMotionPacket p && p.id() == victim.getId())
                    .mapToDouble(m -> ((ClientboundSetEntityMotionPacket) m).movement().y)
                    .max().orElse(Double.NaN);
            h.assertTrue(up >= AirPowers.LAUNCH_VELOCITY - 1e-3,
                    "o jogador golpeado deveria receber velocidade para cima " + AirPowers.LAUNCH_VELOCITY + ", recebeu " + up);
            h.succeed();
        });
        ModGameTests.test("wind_brings_drops", h -> {
            BlockPos pos = new BlockPos(2, 1, 2);
            ServerPlayer p = breaker(h, pos, air(ModItems.NIOBIUM_STEEL_PICKAXE.get()));
            breakAt(h, p, pos, Blocks.STONE.defaultBlockState());
            h.assertValueEqual(onGround(h, pos, Items.COBBLESTONE), 0, "pedregulho no chão");
            h.assertValueEqual(p.getInventory().countItem(Items.COBBLESTONE), 1, "pedregulho no inventário");
            h.succeed();
        });
        ModGameTests.test("wind_brings_xp", h -> {
            ServerPlayer p = breaker(h, new BlockPos(1, 1, 2), air(ModItems.NIOBIUM_STEEL_PICKAXE.get()));
            // carvão dá 0 a 2 de experiência: quebra vários para a soma quase certamente passar de zero
            for (int x = 1; x <= 6; x++) breakAt(h, p, new BlockPos(x, 1, 4), Blocks.COAL_ORE.defaultBlockState());
            h.assertValueEqual(h.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(h.absolutePos(new BlockPos(3, 1, 4))).inflate(5)).size(), 0,
                    "orbes de experiência no chão");
            h.assertTrue(p.totalExperience > 0, "a experiência do jogador deveria subir, está em " + p.totalExperience);
            h.assertValueEqual(p.getInventory().countItem(Items.COAL), 6, "carvão no inventário");
            h.succeed();
        });
        ModGameTests.test("wind_brings_overflow_drops", h -> {
            // inventário cheio: o pedregulho fica no chão
            BlockPos stone = new BlockPos(1, 1, 1);
            ServerPlayer full = breaker(h, stone, air(ModItems.NIOBIUM_STEEL_PICKAXE.get()));
            fillInventory(full, -1);
            breakAt(h, full, stone, Blocks.STONE.defaultBlockState());
            h.assertValueEqual(onGround(h, stone, Items.COBBLESTONE), 1, "inventário cheio: pedregulho no chão");
            h.assertValueEqual(full.getInventory().countItem(Items.COBBLESTONE), 0, "inventário cheio: nada de pedregulho entra");

            // sobra parcial: bloco de neve dá 4 bolas, só cabem 2 na pilha de 14 (máximo 16)
            BlockPos snow = new BlockPos(6, 1, 1);
            ServerPlayer partial = breaker(h, snow, air(ModItems.NIOBIUM_STEEL_SHOVEL.get()));
            fillInventory(partial, 8);
            partial.getInventory().setItem(8, new ItemStack(Items.SNOWBALL, 14));
            breakAt(h, partial, snow, Blocks.SNOW_BLOCK.defaultBlockState());
            h.assertValueEqual(partial.getInventory().countItem(Items.SNOWBALL), 16, "bolas de neve no inventário");
            h.assertValueEqual(onGround(h, snow, Items.SNOWBALL), 2, "bolas de neve que não couberam");

            // baú com 3 pilhas quebrado com machado do ar e um espaço livre: tudo entregue ou no chão, soma igual
            BlockPos chestPos = new BlockPos(3, 1, 5);
            ServerPlayer chester = breaker(h, chestPos, air(ModItems.NIOBIUM_STEEL_AXE.get()));
            fillInventory(chester, 8);
            h.setBlock(chestPos, Blocks.CHEST);
            ChestBlockEntity chest = (ChestBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(chestPos));
            chest.setItem(0, new ItemStack(Items.DIAMOND, 10));
            chest.setItem(1, new ItemStack(Items.APPLE, 5));
            chest.setItem(2, new ItemStack(Items.COBBLESTONE, 64));
            chester.gameMode.destroyBlock(h.absolutePos(chestPos));
            Item[] items = {Items.CHEST, Items.DIAMOND, Items.APPLE, Items.COBBLESTONE};
            int[] expected = {1, 10, 5, 64};
            for (int i = 0; i < items.length; i++) {
                int total = chester.getInventory().countItem(items[i]) + onGround(h, chestPos, items[i]);
                h.assertValueEqual(total, expected[i], "baú quebrado: soma de " + items[i]);
            }
            h.succeed();
        });
        ModGameTests.test("wind_not_with_machete_or_plain_tool", h -> {
            BlockPos leaves = new BlockPos(1, 1, 2);
            ServerPlayer withMachete = breaker(h, leaves, air(ModItems.NIOBIUM_STEEL_MACHETE.get()));
            // folha de carvalho só dá item ao acaso: usa-se um bloco que o facão quebra e que sempre dropa
            breakAt(h, withMachete, leaves, Blocks.OAK_PLANKS.defaultBlockState());
            h.assertValueEqual(onGround(h, leaves, Items.OAK_PLANKS), 1, "facão do ar: tábua no chão");
            h.assertValueEqual(withMachete.getInventory().countItem(Items.OAK_PLANKS), 0, "facão do ar não traz o drop");

            BlockPos stone = new BlockPos(6, 1, 2);
            ServerPlayer plain = breaker(h, stone, new ItemStack(ModItems.NIOBIUM_STEEL_PICKAXE.get()));
            breakAt(h, plain, stone, Blocks.STONE.defaultBlockState());
            h.assertValueEqual(onGround(h, stone, Items.COBBLESTONE), 1, "picareta comum: pedregulho no chão");
            h.assertValueEqual(plain.getInventory().countItem(Items.COBBLESTONE), 0, "picareta comum não traz o drop");
            h.succeed();
        });
        ModGameTests.test("air_fall_per_piece", h -> {
            // queda de 10 blocos: 7 de dano sem o ar; cada peça tira 25% (o vanilla arredonda o dano para baixo)
            float base = fallLoss(h, 1, 0);
            h.assertTrue(base >= 6.0f, "sem peças do ar a queda de 10 blocos deveria ferir, feriu " + base);
            float previous = base;
            for (int pieces = 1; pieces <= 3; pieces++) {
                float loss = fallLoss(h, 1 + 2 * pieces, pieces);
                float expected = base * (1.0f - AirPowers.FALL_REDUCTION_PER_PIECE * pieces);
                h.assertTrue(Math.abs(loss - expected) < 1.0f && loss < previous,
                        pieces + " peças: dano " + loss + ", esperado ~" + expected);
                previous = loss;
            }
            h.assertValueEqual(fallLoss(h, 1, 4), 0.0f, "4 peças: dano da queda");
            h.succeed();
        });
        ModGameTests.test("double_jump_full_set", h -> {
            ServerPlayer p = airborne(h, 2, 4);
            h.assertTrue(AirPowers.tryDoubleJump(p), "no ar com o set completo o pulo duplo deveria ser aceito");
            h.assertTrue(p.getDeltaMovement().y > 0, "depois do pulo duplo a velocidade vertical deveria ser positiva: "
                    + p.getDeltaMovement().y);
            h.assertValueEqual(p.fallDistance, 0.0, "distância de queda zerada");
            h.succeed();
        });
        ModGameTests.test("double_jump_sends_no_motion", h -> {
            // o cliente já aplicou o impulso (e é quem move o jogador): o servidor não manda velocidade, que cortaria a horizontal.
            // No 26.3 a velocidade só vai ao próprio jogador pelo syncVelocity (ServerEntity.sendChanges); o jogador falso não é
            // rastreado, então o teste olha a marca, além do canal.
            ServerPlayer p = airborne(h, 2, 4);
            EmbeddedChannel channel = (EmbeddedChannel) p.connection.getConnection().channel();
            channel.outboundMessages().clear();
            h.assertTrue(AirPowers.tryDoubleJump(p), "pulo duplo aceito");
            h.assertFalse(p.syncVelocity, "o pulo duplo não deveria pedir sincronização de velocidade");
            h.assertFalse(channel.outboundMessages().stream()
                            .anyMatch(m -> m instanceof ClientboundSetEntityMotionPacket mp && mp.id() == p.getId()),
                    "o servidor não deveria mandar pacote de velocidade ao jogador do pulo duplo");
            h.succeed();
        });
        ModGameTests.test("double_jump_server_validates", h -> {
            ServerPlayer grounded = airborne(h, 1, 4);
            grounded.setOnGround(true);
            h.assertFalse(AirPowers.tryDoubleJump(grounded), "no chão: recusado");

            ServerPlayer twice = airborne(h, 3, 4);
            h.assertTrue(AirPowers.tryDoubleJump(twice), "primeiro pulo no ar: aceito");
            AirPowers.tickAirJump(twice); // ainda no ar: não recupera
            h.assertFalse(AirPowers.tryDoubleJump(twice), "segundo pulo sem tocar o chão: recusado");
            twice.setOnGround(true);
            AirPowers.tickAirJump(twice);
            twice.setOnGround(false);
            h.assertTrue(AirPowers.tryDoubleJump(twice), "depois de pousar: aceito de novo");

            ServerPlayer three = airborne(h, 5, 3);
            h.assertFalse(AirPowers.tryDoubleJump(three), "com 3 peças: recusado");

            ServerPlayer flying = airborne(h, 7, 4);
            flying.getAbilities().mayfly = true;
            flying.getAbilities().flying = true;
            h.assertFalse(AirPowers.tryDoubleJump(flying), "voando no criativo: recusado");

            // dentro de uma escada (presa num bloco ao sul), fora do chão
            h.setBlock(new BlockPos(2, 3, 6), Blocks.STONE);
            h.setBlock(new BlockPos(2, 3, 5), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
            ServerPlayer climbing = airborne(h, 2, 5, 4);
            h.assertTrue(climbing.onClimbable(), "o jogador deveria estar na escada");
            h.assertFalse(AirPowers.tryDoubleJump(climbing), "na escada: recusado");

            // o jogador falso tem o modo fixo na criação; o espectador voa: desliga o voo para testar só o espectador
            ServerPlayer spectator = TestUtil.connectedPlayer(h, GameType.SPECTATOR, new BlockPos(5, 3, 5));
            dress(spectator, 4);
            spectator.setOnGround(false);
            spectator.getAbilities().flying = false;
            h.assertTrue(spectator.isSpectator(), "o jogador deveria ser espectador");
            h.assertFalse(AirPowers.tryDoubleJump(spectator), "espectador: recusado");
            h.succeed();
        });
    }

    /** Peças do ar em ordem (cabeça, peito, pernas, pés); as demais de aço de nióbio comum. */
    private static void dress(LivingEntity e, int airPieces) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.NIOBIUM_STEEL_HELMET.get(), ModItems.NIOBIUM_STEEL_CHESTPLATE.get(),
                ModItems.NIOBIUM_STEEL_LEGGINGS.get(), ModItems.NIOBIUM_STEEL_BOOTS.get()};
        for (int i = 0; i < slots.length; i++) e.setItemSlot(slots[i], i < airPieces ? air(items[i]) : new ItemStack(items[i]));
    }

    /** Vida que um zumbi com {@code airPieces} peças do ar perde numa queda de 10 blocos (pela mesma entrada do vanilla). */
    private static float fallLoss(GameTestHelper h, int x, int airPieces) {
        Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(x, 1, 2));
        dress(z, airPieces);
        float before = z.getHealth();
        z.causeFallDamage(10.0, 1.0f, z.damageSources().fall());
        float loss = before - z.getHealth();
        z.discard();
        return loss;
    }

    /** Jogador de sobrevivência a 2 blocos do chão, fora do chão, com {@code airPieces} peças do ar. */
    private static ServerPlayer airborne(GameTestHelper h, int x, int airPieces) {
        return airborne(h, x, 2, airPieces);
    }

    private static ServerPlayer airborne(GameTestHelper h, int x, int z, int airPieces) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, new BlockPos(x, 3, z));
        dress(p, airPieces);
        p.setOnGround(false);
        p.fallDistance = 1.5;
        return p;
    }

    /** Jogador de sobrevivência ao lado do bloco, com a ferramenta na mão. */
    private static ServerPlayer breaker(GameTestHelper h, BlockPos block, ItemStack tool) {
        ServerPlayer p = TestUtil.connectedPlayer(h, GameType.SURVIVAL, block.above());
        p.setItemInHand(InteractionHand.MAIN_HAND, tool);
        return p;
    }

    private static void breakAt(GameTestHelper h, ServerPlayer p, BlockPos rel, BlockState state) {
        h.setBlock(rel, state);
        p.gameMode.destroyBlock(h.absolutePos(rel));
    }

    /** Enche os 36 espaços principais com terra (menos o da mão e o {@code free}, se não for -1). */
    private static void fillInventory(ServerPlayer p, int free) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (i != inv.getSelectedSlot() && i != free) inv.setItem(i, new ItemStack(Items.DIRT, 64));
        }
    }

    /** Quantos itens do tipo dado estão soltos no chão em volta do bloco. */
    private static int onGround(GameTestHelper h, BlockPos rel, Item item) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(rel)).inflate(1.5)).stream()
                .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** Acompanha a altura do alvo por 40 ticks e entrega a maior subida (em blocos) para a verificação. */
    private static void measureRise(GameTestHelper h, LivingEntity target, java.util.function.DoubleConsumer check) {
        double start = target.getY();
        double[] max = {start};
        h.onEachTick(() -> max[0] = Math.max(max[0], target.getY()));
        h.runAfterDelay(40, () -> {
            check.accept(max[0] - start);
            h.succeed();
        });
    }

    static ItemStack air(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.ELEMENT.get(), Element.AIR);
        return stack;
    }

    /** Vida que um mob (sem vontade própria) perde com um golpe da arma dada. */
    static float hitLoss(GameTestHelper h, EntityType<? extends Mob> type, int x, ItemStack weapon) {
        Mob mob = h.spawnWithNoFreeWill(type, new BlockPos(x, 1, 2));
        float before = mob.getHealth();
        MataPowerTests.attacker(h, x, weapon).attack(mob);
        return before - mob.getHealth();
    }
}
