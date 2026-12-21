package com.swordandstaff.skill;

import com.swordandstaff.weapon.WeaponElement;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class SkillRegistry {
    private static final Map<String, SkillDefinition> SKILLS = new LinkedHashMap<>();

    private static void reg(SkillDefinition def) {
        SKILLS.put(def.id(), def);
    }

    public static void registerAll() {
        SKILLS.clear();

        // ===== 1. EMBER KATANA (Hỏa Diệm Đao) =====
        reg(new SkillDefinition("ember_s1", "Iaido Flash", SkillSlot.SKILL_1, SkillArchetype.QUICK_STRIKE,
                WeaponElement.FLAME, 1.85, 5.5, 2.2, 0.45, 70, 3,
                "skill_cast_sword", "skill_quick_thrust", "slash_arc", 0xFF5A1F, 0xFFE066, 1.35f,
                1.05, true, false, false, false, false));
        reg(new SkillDefinition("ember_s2", "Crimson Whirlwind", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.FLAME, 2.35, 0.0, 5.0, 0.85, 130, 5,
                "skill_cast_sword", "skill_aoe_spin", "energy_wave", 0xFF3300, 0xFFB347, 0.9f,
                0.0, true, false, false, false, false));
        reg(new SkillDefinition("ember_s3", "Blazing Counter", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.FLAME, 1.9, 0.0, 4.2, 0.65, 180, 6,
                "skill_cast_sword", "skill_special_channel", "magic_circle", 0xFF6B00, 0xFFF1A8, 1.0f,
                0.0, true, false, false, false, true));
        reg(new SkillDefinition("ember_s4", "Ember Step", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.FLAME, 1.3, 6.5, 2.4, 0.5, 100, 2,
                "skill_dash", "skill_quick_thrust", "fire_trail", 0xFF4500, 0xFFCE54, 1.45f,
                1.65, true, false, false, false, false));
        reg(new SkillDefinition("ember_ult", "Inferno Execution", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.FLAME, 5.2, 8.0, 7.5, 1.35, 480, 12,
                "ultimate_sword_cinematic", "ultimate_sword_cinematic", "ultimate_pillar", 0xFF2200, 0xFFD966, 0.65f,
                1.15, true, false, true, false, false));

        // ===== 2. GLACIER BLADE (Băng Phong Kiếm) =====
        reg(new SkillDefinition("glacier_s1", "Frost Fang", SkillSlot.SKILL_1, SkillArchetype.QUICK_STRIKE,
                WeaponElement.FROST, 1.65, 5.0, 2.4, 0.35, 65, 3,
                "skill_cast_sword", "skill_quick_thrust", "slash_arc", 0x38D9FF, 0xE6FBFF, 1.5f,
                0.75, false, true, false, false, false));
        reg(new SkillDefinition("glacier_s2", "Blizzard Crescent", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.FROST, 2.15, 0.0, 5.6, 0.55, 140, 5,
                "skill_cast_sword", "skill_aoe_spin", "ice_ring", 0x1FB6FF, 0xFFFFFF, 1.15f,
                0.0, false, true, false, false, false));
        reg(new SkillDefinition("glacier_s3", "Glacial Prison", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.FROST, 2.0, 0.0, 5.2, 0.25, 190, 6,
                "skill_cast_sword", "skill_special_channel", "magic_circle", 0x62E1FF, 0xC8F7FF, 0.85f,
                0.0, false, true, false, true, true));
        reg(new SkillDefinition("glacier_s4", "Rime Blink", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.FROST, 1.15, 7.0, 2.5, 0.35, 95, 2,
                "skill_dash", "skill_quick_thrust", "ice_ring", 0x80E8FF, 0xFFFFFF, 1.6f,
                1.55, false, true, false, false, false));
        reg(new SkillDefinition("glacier_ult", "Absolute Zero", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.FROST, 4.75, 0.0, 8.5, 0.7, 500, 14,
                "ultimate_sword_cinematic", "ultimate_sword_cinematic", "ultimate_pillar", 0x00AEEF, 0xE8FCFF, 0.72f,
                0.0, false, true, true, false, true));

        // ===== 3. VOID GREATSWORD (Hư Không Cự Kiếm) =====
        reg(new SkillDefinition("void_s1", "Abyssal Cleave", SkillSlot.SKILL_1, SkillArchetype.QUICK_STRIKE,
                WeaponElement.VOID, 2.25, 5.8, 3.0, 0.9, 90, 5,
                "skill_cast_sword", "sword_m1_5", "slash_arc", 0x8F2EFF, 0x240046, 0.78f,
                0.6, false, false, false, true, false));
        reg(new SkillDefinition("void_s2", "Gravity Rupture", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.VOID, 2.7, 0.0, 6.2, 0.4, 155, 7,
                "skill_cast_sword", "skill_aoe_spin", "dark_explosion", 0x7B2CBF, 0x10002B, 0.65f,
                0.0, false, true, false, true, false));
        reg(new SkillDefinition("void_s3", "Soul Siphon", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.VOID, 2.1, 0.0, 4.8, 0.25, 200, 7,
                "skill_cast_sword", "skill_special_channel", "magic_circle", 0xC77DFF, 0x3C096C, 0.7f,
                0.0, false, false, false, true, true));
        reg(new SkillDefinition("void_s4", "Phantom Lunge", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.VOID, 1.55, 6.5, 2.8, 0.75, 115, 3,
                "skill_dash", "sword_m1_4", "dark_explosion", 0x9D4EDD, 0x240046, 0.95f,
                1.45, false, false, false, true, false));
        reg(new SkillDefinition("void_ult", "Dimensional Rift", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.VOID, 5.8, 6.0, 8.8, 1.25, 540, 15,
                "ultimate_sword_cinematic", "ultimate_sword_cinematic", "ultimate_pillar", 0x7209B7, 0xFF006E, 0.55f,
                0.85, false, true, true, true, false));

        // ===== 4. SOLAR STAFF (Thái Dương Trượng) =====
        reg(new SkillDefinition("solar_s1", "Radiant Lance", SkillSlot.SKILL_1, SkillArchetype.PROJECTILE_BARRAGE,
                WeaponElement.LIGHT, 1.85, 14.0, 2.2, 0.4, 65, 4,
                "skill_cast_staff", "staff_m1_3", "energy_wave", 0xFFD95A, 0xFFF7D6, 1.25f,
                0.0, true, false, false, false, false));
        reg(new SkillDefinition("solar_s2", "Solar Flare", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.LIGHT, 2.45, 0.0, 6.5, 0.8, 145, 6,
                "skill_cast_staff", "skill_special_channel", "explosion", 0xFFAE00, 0xFFF3B0, 0.92f,
                0.0, true, false, false, false, false));
        reg(new SkillDefinition("solar_s3", "Dawn Sanctuary", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.LIGHT, 1.5, 0.0, 5.5, 0.45, 220, 7,
                "skill_cast_staff", "skill_special_channel", "magic_circle", 0xFFE66D, 0xFFFFFF, 1.15f,
                0.0, false, false, false, false, true));
        reg(new SkillDefinition("solar_s4", "Sunburst Leap", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.LIGHT, 1.2, 7.0, 3.0, 0.65, 110, 2,
                "skill_dash", "staff_m1_2", "fire_trail", 0xFFBE0B, 0xFFF9D9, 1.35f,
                1.35, true, false, true, false, false));
        reg(new SkillDefinition("solar_ult", "Supernova Judgment", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.LIGHT, 5.35, 10.0, 9.0, 1.2, 500, 14,
                "ultimate_staff_cinematic", "ultimate_staff_cinematic", "ultimate_pillar", 0xFFD000, 0xFFFFFF, 0.7f,
                0.0, true, false, true, false, true));

        // ===== 5. TEMPEST STAFF (Lôi Đình Trượng) =====
        reg(new SkillDefinition("tempest_s1", "Lightning Snap", SkillSlot.SKILL_1, SkillArchetype.PROJECTILE_BARRAGE,
                WeaponElement.STORM, 1.75, 16.0, 2.4, 0.35, 60, 3,
                "skill_cast_staff", "staff_m1_1", "lightning_bolt", 0x4E8DFF, 0xD6F0FF, 1.55f,
                0.0, false, false, false, false, false));
        reg(new SkillDefinition("tempest_s2", "Thunder Dome", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.STORM, 2.55, 0.0, 6.8, 0.75, 140, 6,
                "skill_cast_staff", "skill_special_channel", "lightning_bolt", 0x2EC4B6, 0xE0FBFC, 1.1f,
                0.0, false, true, false, false, false));
        reg(new SkillDefinition("tempest_s3", "Static Tether", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.STORM, 2.05, 10.0, 5.0, 0.3, 185, 5,
                "skill_cast_staff", "staff_m1_4", "magic_circle", 0x56CFE1, 0xFFFFFF, 1.3f,
                0.0, false, true, false, true, false));
        reg(new SkillDefinition("tempest_s4", "Gale Surge", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.STORM, 1.25, 8.0, 2.6, 0.5, 90, 2,
                "skill_dash", "staff_m1_2", "lightning_bolt", 0x64DFDF, 0xFFFFFF, 1.7f,
                1.7, false, false, false, false, false));
        reg(new SkillDefinition("tempest_ult", "Maelstrom Descent", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.STORM, 5.15, 12.0, 9.2, 1.1, 490, 14,
                "ultimate_staff_cinematic", "ultimate_staff_cinematic", "ultimate_pillar", 0x3A86FF, 0xE0F7FF, 0.78f,
                0.0, false, true, true, false, false));

        // ===== 6. ECLIPSE STAFF (Thực Nguyệt Trượng) =====
        reg(new SkillDefinition("eclipse_s1", "Shadow Orb", SkillSlot.SKILL_1, SkillArchetype.PROJECTILE_BARRAGE,
                WeaponElement.VOID, 1.95, 15.0, 2.5, 0.45, 72, 4,
                "skill_cast_staff", "staff_m1_2", "dark_explosion", 0x9D4EDD, 0x240046, 0.85f,
                0.0, false, true, false, false, false));
        reg(new SkillDefinition("eclipse_s2", "Eclipse Nova", SkillSlot.SKILL_2, SkillArchetype.AOE_BURST,
                WeaponElement.VOID, 2.6, 0.0, 6.4, 0.9, 150, 6,
                "skill_cast_staff", "skill_special_channel", "dark_explosion", 0x7209B7, 0xF72585, 0.7f,
                0.0, false, true, false, true, false));
        reg(new SkillDefinition("eclipse_s3", "Umbral Curse", SkillSlot.SKILL_3, SkillArchetype.SPECIAL_DOMAIN,
                WeaponElement.VOID, 2.2, 11.0, 5.2, 0.2, 195, 6,
                "skill_cast_staff", "staff_m1_4", "magic_circle", 0x5A189A, 0xE0AAFF, 0.68f,
                0.0, false, true, false, true, true));
        reg(new SkillDefinition("eclipse_s4", "Shadow Step", SkillSlot.SKILL_4, SkillArchetype.DASH_MOBILITY,
                WeaponElement.VOID, 1.35, 8.5, 2.8, 0.45, 100, 2,
                "skill_dash", "staff_m1_1", "energy_wave", 0x3C096C, 0xC77DFF, 1.15f,
                1.62, false, true, false, false, false));
        reg(new SkillDefinition("eclipse_ult", "Void Eclipse Domain", SkillSlot.ULTIMATE, SkillArchetype.ULTIMATE_CATACLYSM,
                WeaponElement.VOID, 5.65, 10.0, 9.5, 1.0, 540, 16,
                "ultimate_staff_cinematic", "ultimate_staff_cinematic", "ultimate_pillar", 0x480CA8, 0xF72585, 0.52f,
                0.0, false, true, true, true, true));
    }

    public static SkillDefinition get(String id) {
        return SKILLS.get(id);
    }

    public static Collection<SkillDefinition> all() {
        return SKILLS.values();
    }
}
