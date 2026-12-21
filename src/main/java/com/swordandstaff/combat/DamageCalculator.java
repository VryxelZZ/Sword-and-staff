package com.swordandstaff.combat;

import com.swordandstaff.config.ModConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.concurrent.ThreadLocalRandom;

public class DamageCalculator {
    public record HitResult(float finalDamage, boolean isCritical) {}

    public static HitResult calculate(LivingEntity attacker, LivingEntity target, double baseDamage, double multiplier, boolean guaranteeCrit) {
        ModConfig cfg = ModConfig.get();
        double raw = baseDamage * multiplier;

        boolean isCrit = guaranteeCrit || ThreadLocalRandom.current().nextDouble() < cfg.critChance;
        if (isCrit) {
            raw *= cfg.critMultiplier;
        }

        if (target instanceof PlayerEntity) {
            raw *= cfg.pvpDamageMultiplier;
        } else {
            raw *= cfg.pveDamageMultiplier;
        }

        // Slight natural variance (+/- 6%) for lively RPG numbers
        double variance = 0.94 + ThreadLocalRandom.current().nextDouble() * 0.12;
        return new HitResult((float) Math.max(1.0, raw * variance), isCrit);
    }
}
