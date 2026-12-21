package com.swordandstaff.skill;

public enum SkillSlot {
    SKILL_1(0, "Z", "Quick"),
    SKILL_2(1, "X", "AoE"),
    SKILL_3(2, "C", "Special"),
    SKILL_4(3, "V", "Dash"),
    ULTIMATE(4, "R", "ULT");

    private final int index;
    private final String defaultKey;
    private final String roleLabel;

    SkillSlot(int index, String defaultKey, String roleLabel) {
        this.index = index;
        this.defaultKey = defaultKey;
        this.roleLabel = roleLabel;
    }

    public int getIndex() { return index; }
    public String getDefaultKey() { return defaultKey; }
    public String getRoleLabel() { return roleLabel; }

    public static SkillSlot byIndex(int idx) {
        for (SkillSlot slot : values()) {
            if (slot.index == idx) return slot;
        }
        return SKILL_1;
    }
}
