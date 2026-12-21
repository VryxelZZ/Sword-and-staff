package com.swordandstaff.client.vfx;

import com.swordandstaff.config.ModConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FloatingDamageManager {
    public static class Entry {
        public double x, y, z;
        public float amount;
        public boolean isCrit;
        public boolean isKill;
        public int colorHex;
        public int age;
        public final int maxAge = 26;

        public Entry(double x, double y, double z, float amount, boolean isCrit, int colorHex, boolean isKill) {
            this.x = x; this.y = y; this.z = z;
            this.amount = amount; this.isCrit = isCrit;
            this.colorHex = colorHex; this.isKill = isKill;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    public static void spawn(double x, double y, double z, float amount, boolean isCrit, int colorHex, boolean isKill) {
        if (!ModConfig.get().enableFloatingDamage) return;
        if (ENTRIES.size() >= 24) ENTRIES.removeFirst();
        ENTRIES.add(new Entry(x, y, z, amount, isCrit, colorHex, isKill));
    }

    public static void tick() {
        Iterator<Entry> it = ENTRIES.iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            e.age++;
            e.y += 0.04;
            if (e.age >= e.maxAge) it.remove();
        }
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }
}
