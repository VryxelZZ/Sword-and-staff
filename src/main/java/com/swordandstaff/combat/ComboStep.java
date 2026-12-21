package com.swordandstaff.combat;

public record ComboStep(
        int index,
        double damageMultiplier,
        double range,
        double arcDegrees,
        double lungeSpeed,
        double knockback,
        int recoveryTicks,
        String animationId,
        String vfxType,
        float soundPitch,
        boolean finisher
) {}
