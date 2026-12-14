package com.terrabrasilis.cuca;

import com.terrabrasilis.TerraBrasilis;
import com.terrabrasilis.suprema.SupremePowers;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * A magia da Cuca: dano próprio, que passa por armadura, escudo, encantamentos, Resistência e pela janela entre danos,
 * e não é de fogo nem de afogamento (as imunidades elementais não valem). Só a Armadura Suprema o reduz: 12,5% por peça, metade com as quatro.
 */
public final class CucaMagic {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, TerraBrasilis.id("cuca_magic"));
    /** Quanto cada peça suprema tira do dano dela. */
    public static final float PER_SUPREME_PIECE = 0.125f;

    public enum Strength {
        /** Perigo de salão (por segundo): 1 coração de Suprema, 2 sem. */
        SCORCH(4f),
        /** Golpe comum: 3 corações de Suprema, 6 sem. */
        COMMON(12f),
        /** Ataque forte de fase: 6 corações de Suprema; sem ela, mata. */
        STRONG(24f),
        /** O ataque anunciado de cada fase: mata quem não escapou, com qualquer armadura. */
        LETHAL(100000f);

        public final float base;

        Strength(float base) {
            this.base = base;
        }
    }

    private CucaMagic() {}

    /** O dano que {@code strength} causa em {@code target}, contadas as peças supremas que veste. */
    public static float amount(LivingEntity target, Strength strength) {
        if (strength == Strength.LETHAL) return strength.base;
        return strength.base * (1f - PER_SUPREME_PIECE * SupremePowers.pieces(target));
    }

    /** Fere {@code target} com a magia da Cuca. */
    public static boolean hit(LivingEntity target, @Nullable CucaEntity source, Strength strength) {
        if (!(target.level() instanceof ServerLevel level) || !target.isAlive()) return false;
        DamageSource magic = source == null ? level.damageSources().source(DAMAGE) : level.damageSources().source(DAMAGE, source);
        return target.hurtServer(level, magic, amount(target, strength));
    }
}
