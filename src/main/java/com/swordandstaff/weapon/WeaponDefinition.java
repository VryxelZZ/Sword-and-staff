package com.swordandstaff.weapon;

import com.swordandstaff.combat.ComboStep;
import java.util.List;

public record WeaponDefinition(
        String id,
        String displayName,
        String styleLabel,
        WeaponType type,
        WeaponElement element,
        double baseDamage,
        int primaryColor,
        int secondaryColor,
        String idleAnimId,
        String runAnimId,
        List<ComboStep> m1Combo,
        List<String> skillIds
) {
    public int comboLength() {
        return m1Combo.size();
    }
}
