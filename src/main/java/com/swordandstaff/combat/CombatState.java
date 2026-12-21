package com.swordandstaff.combat;

import com.swordandstaff.skill.SkillDefinition;
import java.util.Arrays;
import java.util.UUID;

public class CombatState {
    public int comboStep = 0;
    public int comboWindowTicks = 0;
    public int attackLockTicks = 0;
    public int comboHitCounter = 0;
    public int comboCounterDecayTicks = 0;

    public final int[] skillCooldowns = new int[5];
    public final int[] skillMaxCooldowns = new int[5];

    public SkillDefinition pendingSkill = null;
    public int pendingCastTicks = 0;

    public UUID lastTargetUuid = null;
    public String lastTargetName = "";
    public float lastTargetHp = 0f;
    public float lastTargetMaxHp = 0f;
    public int targetBarTicks = 0;

    public int syncTimer = 0;

    public void tick() {
        if (comboWindowTicks > 0) {
            comboWindowTicks--;
            if (comboWindowTicks == 0) {
                comboStep = 0;
            }
        }
        if (attackLockTicks > 0) attackLockTicks--;
        if (comboCounterDecayTicks > 0) {
            comboCounterDecayTicks--;
            if (comboCounterDecayTicks == 0) {
                comboHitCounter = 0;
            }
        }
        for (int i = 0; i < skillCooldowns.length; i++) {
            if (skillCooldowns[i] > 0) skillCooldowns[i]--;
        }
        if (targetBarTicks > 0) {
            targetBarTicks--;
            if (targetBarTicks == 0) {
                lastTargetUuid = null;
                lastTargetName = "";
                lastTargetHp = 0f;
                lastTargetMaxHp = 0f;
            }
        }
    }

    public void resetCooldowns() {
        Arrays.fill(skillCooldowns, 0);
        Arrays.fill(skillMaxCooldowns, 0);
    }
}
