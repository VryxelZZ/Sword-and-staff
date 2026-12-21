package com.swordandstaff.weapon;

public enum WeaponElement {
    FLAME("Flame / Hỏa", 0xFF5A1F, 0xFFB347),
    FROST("Frost / Băng", 0x38D9FF, 0xD6F8FF),
    STORM("Storm / Lôi", 0x4E8DFF, 0xD4F0FF),
    VOID("Void / Hư Không", 0x8F2EFF, 0x2A0845),
    LIGHT("Light / Quang", 0xFFD95A, 0xFFF7CC);

    private final String displayName;
    private final int primaryColor;
    private final int secondaryColor;

    WeaponElement(String displayName, int primaryColor, int secondaryColor) {
        this.displayName = displayName;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public String getDisplayName() { return displayName; }
    public int getPrimaryColor() { return primaryColor; }
    public int getSecondaryColor() { return secondaryColor; }
}
