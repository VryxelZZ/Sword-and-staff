package com.swordandstaff.skill;

import com.swordandstaff.weapon.WeaponElement;

public record SkillDefinition(
        String id,
        String name,
        SkillSlot slot,
        SkillArchetype archetype,
        WeaponElement element,
        double damageMultiplier,
        double range,
        double radius,
        double knockback,
        int cooldownTicks,
        int castTicks,
        String castAnimId,
        String attackAnimId,
        String vfxType,
        int primaryColor,
        int secondaryColor,
        float soundPitch,
        double dashVelocity,
        boolean appliesBurn,
        boolean appliesSlow,
        boolean appliesLift,
        boolean appliesPull,
        boolean grantsAbsorption
) {}
