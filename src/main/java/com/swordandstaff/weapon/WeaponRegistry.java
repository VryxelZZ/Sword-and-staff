package com.swordandstaff.weapon;

import com.swordandstaff.SwordAndStaffMod;
import com.swordandstaff.combat.ComboStep;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WeaponRegistry {
    private static final Map<String, CombatWeaponItem> WEAPONS = new LinkedHashMap<>();

    public static ItemGroup WEAPONS_GROUP;

    private static List<ComboStep> swordCombo(String stylePrefix, double speedScale, double kbScale) {
        return List.of(
                new ComboStep(0, 1.00, 4.2, 110, 0.35 * speedScale, 0.32 * kbScale, 9,  "sword_m1_1", "slash_arc", 1.00f, false),
                new ComboStep(1, 1.08, 4.3, 120, 0.38 * speedScale, 0.36 * kbScale, 9,  "sword_m1_2", "slash_arc", 1.10f, false),
                new ComboStep(2, 1.18, 4.5, 130, 0.48 * speedScale, 0.42 * kbScale, 10, "sword_m1_3", "slash_arc", 1.22f, false),
                new ComboStep(3, 1.32, 4.7, 165, 0.55 * speedScale, 0.55 * kbScale, 12, "sword_m1_4", "energy_wave", 0.92f, false),
                new ComboStep(4, 1.85, 5.4, 180, 0.85 * speedScale, 1.05 * kbScale, 17, "sword_m1_5", stylePrefix, 0.72f, true)
        );
    }

    private static List<ComboStep> staffCombo(String finisherVfx, double range) {
        return List.of(
                new ComboStep(0, 0.95, range,       40, 0.0, 0.25, 11, "staff_m1_1", "weapon_trail", 1.15f, false),
                new ComboStep(1, 1.05, range + 0.5, 45, 0.0, 0.30, 11, "staff_m1_2", "weapon_trail", 1.25f, false),
                new ComboStep(2, 1.22, range + 1.0, 55, 0.0, 0.38, 13, "staff_m1_3", "energy_wave",  1.05f, false),
                new ComboStep(3, 1.72, range + 2.0, 75, 0.0, 0.85, 18, "staff_m1_4", finisherVfx,    0.76f, true)
        );
    }

    public static void registerAll() {
        WEAPONS.clear();

        registerWeapon(new WeaponDefinition(
                "ember_katana", "Ember Katana", "Fast Iaido / Flame",
                WeaponType.SWORD, WeaponElement.FLAME, 9.0, 0xFF5A1F, 0xFFD166,
                "idle_sword", "run_sword",
                swordCombo("explosion", 1.15, 0.95),
                List.of("ember_s1", "ember_s2", "ember_s3", "ember_s4", "ember_ult")
        ));

        registerWeapon(new WeaponDefinition(
                "glacier_blade", "Glacier Blade", "Wide Control / Frost",
                WeaponType.SWORD, WeaponElement.FROST, 8.5, 0x38D9FF, 0xE6FBFF,
                "idle_sword", "run_sword",
                swordCombo("ice_ring", 1.00, 0.85),
                List.of("glacier_s1", "glacier_s2", "glacier_s3", "glacier_s4", "glacier_ult")
        ));

        registerWeapon(new WeaponDefinition(
                "void_greatsword", "Void Greatsword", "Heavy Cleave / Void",
                WeaponType.SWORD, WeaponElement.VOID, 12.0, 0x8F2EFF, 0x240046,
                "idle_sword", "run_sword",
                swordCombo("dark_explosion", 0.85, 1.35),
                List.of("void_s1", "void_s2", "void_s3", "void_s4", "void_ult")
        ));

        registerWeapon(new WeaponDefinition(
                "solar_staff", "Solar Staff", "Radiant Burst / Light",
                WeaponType.STAFF, WeaponElement.LIGHT, 8.5, 0xFFD95A, 0xFFF7CC,
                "idle_staff", "run_staff",
                staffCombo("explosion", 11.0),
                List.of("solar_s1", "solar_s2", "solar_s3", "solar_s4", "solar_ult")
        ));

        registerWeapon(new WeaponDefinition(
                "tempest_staff", "Tempest Staff", "Chain Storm / Lightning",
                WeaponType.STAFF, WeaponElement.STORM, 8.2, 0x4E8DFF, 0xD6F0FF,
                "idle_staff", "run_staff",
                staffCombo("lightning_bolt", 13.0),
                List.of("tempest_s1", "tempest_s2", "tempest_s3", "tempest_s4", "tempest_ult")
        ));

        registerWeapon(new WeaponDefinition(
                "eclipse_staff", "Eclipse Staff", "Gravity Dark / Void",
                WeaponType.STAFF, WeaponElement.VOID, 9.2, 0x7209B7, 0xF72585,
                "idle_staff", "run_staff",
                staffCombo("dark_explosion", 12.0),
                List.of("eclipse_s1", "eclipse_s2", "eclipse_s3", "eclipse_s4", "eclipse_ult")
        ));

        WEAPONS_GROUP = Registry.register(
                Registries.ITEM_GROUP,
                SwordAndStaffMod.id("weapons"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.swordandstaff.weapons"))
                        .icon(() -> new ItemStack(WEAPONS.get("ember_katana")))
                        .entries((ctx, entries) -> WEAPONS.values().forEach(entries::add))
                        .build()
        );
    }

    private static void registerWeapon(WeaponDefinition def) {
        CombatWeaponItem item = def.type() == WeaponType.SWORD
                ? new SwordWeaponItem(def, new Item.Settings())
                : new StaffWeaponItem(def, new Item.Settings());
        Registry.register(Registries.ITEM, SwordAndStaffMod.id(def.id()), item);
        WEAPONS.put(def.id(), item);
    }

    public static CombatWeaponItem get(String id) {
        return WEAPONS.get(id);
    }

    public static Collection<CombatWeaponItem> all() {
        return WEAPONS.values();
    }
}
