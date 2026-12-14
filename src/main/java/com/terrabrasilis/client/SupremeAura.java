package com.terrabrasilis.client;

import com.terrabrasilis.registry.ModParticles;
import com.terrabrasilis.suprema.SupremePowers;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Aura da Armadura Suprema completa: quatro fitas de centelhas, uma de cada elemento, subindo em espiral em volta de
 * quem a veste e acompanhando o jogador. Só visual, só no cliente. Em primeira pessoa o próprio jogador não as vê
 * (ficariam na frente da câmera).
 */
public final class SupremeAura {
    /** Fogo, água, mata e ar: os mesmos tons acesos da armadura. */
    private static final int[] COLORS = {0xFF9A2E, 0x3CA8FF, 0x4EDC5A, 0xE6F4FF};
    /** Cor para a qual cada centelha clareia ao sumir. */
    private static final int FADE_COLOR = 0xFFE9A8;
    /** Uma centelha por tick, alternando os elementos: cada fita ganha uma a cada 4 ticks. */
    private static final float SPIN_PER_TICK = 0.16f;
    private static final float RADIUS = 0.62f;
    private static final float RISE = 1.9f;
    private static final int LIFETIME = 26;
    private static final float SIZE = 0.085f;

    private static SpriteSet sprites;
    private static int clock;

    private SupremeAura() {}

    static void onRegisterProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SUPREME_SPARK.get(), set -> {
            sprites = set;
            return (type, level, x, y, z, xd, yd, zd, random) -> null; // só nasce por aqui, presa a um jogador
        });
    }

    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || sprites == null || mc.isPaused()) return;
        clock++;
        int element = clock & 3;
        float angle = clock * SPIN_PER_TICK + element * (float) (Math.PI / 2);
        boolean firstPerson = mc.options.getCameraType() == CameraType.FIRST_PERSON;
        for (Player player : level.players()) {
            if (player == mc.player && firstPerson) continue;
            if (player.isInvisible() || !SupremePowers.hasFullSet(player)) continue;
            mc.particleEngine.add(new Spark(level, player, angle, COLORS[element]));
        }
    }

    /** Centelha presa ao jogador: mantém o ângulo em que nasceu e sobe dos pés à cabeça; a espiral vem do giro da origem. */
    private static final class Spark extends SimpleAnimatedParticle {
        private final Player owner;
        private final float offsetX;
        private final float offsetZ;

        Spark(ClientLevel level, Player owner, float angle, int color) {
            super(level, owner.getX(), owner.getY(), owner.getZ(), SupremeAura.sprites, 0f);
            this.owner = owner;
            this.offsetX = (float) Math.cos(angle) * RADIUS;
            this.offsetZ = (float) Math.sin(angle) * RADIUS;
            this.lifetime = LIFETIME;
            this.quadSize = SIZE;
            this.hasPhysics = false;
            setColor(color);
            setFadeColor(FADE_COLOR);
            setSpriteFromAge(SupremeAura.sprites);
            follow();
            this.xo = x;
            this.yo = y;
            this.zo = z;
        }

        @Override
        public void tick() {
            super.tick();
            if (!owner.isAlive()) {
                remove();
                return;
            }
            follow();
        }

        private void follow() {
            float progress = age / (float) LIFETIME;
            setPos(owner.getX() + offsetX * (1f - 0.25f * progress), owner.getY() + 0.1 + RISE * progress, owner.getZ() + offsetZ * (1f - 0.25f * progress));
        }
    }
}
