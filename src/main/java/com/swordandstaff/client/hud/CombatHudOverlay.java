package com.swordandstaff.client.hud;

import com.swordandstaff.client.vfx.FloatingDamageManager;
import com.swordandstaff.config.ModConfig;
import com.swordandstaff.network.ModNetworking;
import com.swordandstaff.skill.SkillDefinition;
import com.swordandstaff.skill.SkillSlot;
import com.swordandstaff.weapon.CombatWeaponItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;

import java.util.Locale;

public class CombatHudOverlay {
    private static int comboCounter = 0;
    private static int comboDecayTicks = 0;
    private static String targetName = "";
    private static float targetHp = 0f;
    private static float targetMaxHp = 0f;
    private static final int[] cds = new int[5];
    private static final int[] maxCds = new int[5];
    private static float displayHp = 20f;
    private static int critFlashTicks = 0;

    public static void updateSync(ModNetworking.CombatSyncPayload p) {
        comboCounter = p.comboCounter();
        comboDecayTicks = p.comboDecayTicks();
        targetName = p.targetName();
        targetHp = p.targetHp();
        targetMaxHp = p.targetMaxHp();
        cds[0] = p.cd0(); cds[1] = p.cd1(); cds[2] = p.cd2(); cds[3] = p.cd3(); cds[4] = p.cd4();
        maxCds[0] = p.max0(); maxCds[1] = p.max1(); maxCds[2] = p.max2(); maxCds[3] = p.max3(); maxCds[4] = p.max4();
    }

    public static void triggerCritFlash() {
        critFlashTicks = 6;
    }

    public static void tick() {
        if (critFlashTicks > 0) critFlashTicks--;
        if (comboDecayTicks > 0) comboDecayTicks--;
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        if (!ModConfig.get().enableCombatHud) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        ItemStack main = client.player.getMainHandStack();
        boolean holdingWeapon = main.getItem() instanceof CombatWeaponItem;
        if (!holdingWeapon && targetHp <= 0f && comboCounter == 0) return;

        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        TextRenderer tr = client.textRenderer;

        // 1. Crit vignette flash
        if (critFlashTicks > 0) {
            int alpha = critFlashTicks * 14;
            ctx.fill(0, 0, sw, 4, (alpha << 24) | 0xFFD95A);
            ctx.fill(0, sh - 4, sw, sh, (alpha << 24) | 0xFFD95A);
        }

        // 2. Player HP Bar (bottom-left modern RPG style)
        float realHp = client.player.getHealth();
        float maxHp = client.player.getMaxHealth();
        displayHp += (realHp - displayHp) * 0.14f;
        int hpX = 18;
        int hpY = sh - 42;
        int hpW = 148;
        int hpH = 12;
        ctx.fill(hpX - 2, hpY - 2, hpX + hpW + 2, hpY + hpH + 2, 0xCC111318);
        ctx.fill(hpX, hpY, hpX + hpW, hpY + hpH, 0xFF2B2F3A);
        int trailW = (int) (hpW * Math.clamp(displayHp / maxHp, 0f, 1f));
        int fillW = (int) (hpW * Math.clamp(realHp / maxHp, 0f, 1f));
        ctx.fill(hpX, hpY, hpX + trailW, hpY + hpH, 0xFFE9C46A);
        ctx.fill(hpX, hpY, hpX + fillW, hpY + hpH, realHp < maxHp * 0.3f ? 0xFFE63946 : 0xFF2EC4B6);
        String hpText = String.format(Locale.US, "HP %.0f / %.0f", realHp, maxHp);
        ctx.drawTextWithShadow(tr, hpText, hpX + 6, hpY + 2, 0xFFFFFFFF);

        // 3. Target HP Bar (top-center)
        if (targetMaxHp > 0f && !targetName.isEmpty()) {
            int tw = 190;
            int th = 12;
            int tx = (sw - tw) / 2;
            int ty = 16;
            ctx.fill(tx - 3, ty - 14, tx + tw + 3, ty + th + 3, 0xCC111318);
            ctx.drawCenteredTextWithShadow(tr, targetName, sw / 2, ty - 11, 0xFFF8F9FA);
            ctx.fill(tx, ty, tx + tw, ty + th, 0xFF2B2F3A);
            int tfw = (int) (tw * Math.clamp(targetHp / targetMaxHp, 0f, 1f));
            ctx.fill(tx, ty, tx + tfw, ty + th, 0xFFE63946);
            String tText = String.format(Locale.US, "%.0f / %.0f", targetHp, targetMaxHp);
            ctx.drawCenteredTextWithShadow(tr, tText, sw / 2, ty + 2, 0xFFFFFFFF);
        }

        // 4. Skill Bar (5 slots with keybind, cooldown sweep, weapon accent)
        if (holdingWeapon) {
            CombatWeaponItem weapon = (CombatWeaponItem) main.getItem();
            int accent = 0xFF000000 | weapon.getDefinition().primaryColor();
            int slotSize = 28;
            int gap = 6;
            int totalW = slotSize * 5 + gap * 4;
            int sx = (sw - totalW) / 2;
            int sy = sh - 68;

            // Weapon icon badge on left of skill bar
            ctx.fill(sx - 34, sy, sx - 6, sy + slotSize, 0xCC111318);
            ctx.drawItem(main, sx - 28, sy + 6);

            for (int i = 0; i < 5; i++) {
                SkillSlot slot = SkillSlot.byIndex(i);
                SkillDefinition sk = weapon.getSkill(slot);
                int x = sx + i * (slotSize + gap);
                int cd = cds[i];
                int maxCd = Math.max(1, maxCds[i]);

                ctx.fill(x - 1, sy - 1, x + slotSize + 1, sy + slotSize + 1, cd == 0 ? accent : 0xFF343A40);
                ctx.fill(x, sy, x + slotSize, sy + slotSize, 0xDD151821);

                // Vertical cooldown overlay
                if (cd > 0) {
                    int h = (int) (slotSize * Math.clamp((float) cd / (float) maxCd, 0f, 1f));
                    ctx.fill(x, sy + (slotSize - h), x + slotSize, sy + slotSize, 0xAA000000);
                    String sec = String.format(Locale.US, "%.1f", cd / 20.0f);
                    ctx.drawCenteredTextWithShadow(tr, sec, x + slotSize / 2, sy + 10, 0xFFFFD166);
                } else {
                    ctx.drawCenteredTextWithShadow(tr, slot.getRoleLabel(), x + slotSize / 2, sy + 10, 0xFFFFFFFF);
                }

                // Keybind tag above slot
                ctx.drawCenteredTextWithShadow(tr, slot.getDefaultKey(), x + slotSize / 2, sy - 9, 0xFFADB5BD);
                if (sk != null && i == 4 && cd == 0) {
                    ctx.fill(x, sy + slotSize - 2, x + slotSize, sy + slotSize, 0xFFFFD95A);
                }
            }
        }

        // 5. Combo Counter (right-center RPG style)
        if (comboCounter > 0) {
            String rank = comboCounter >= 25 ? "SSS" : comboCounter >= 18 ? "SS" :
                    comboCounter >= 12 ? "S" : comboCounter >= 8 ? "A" :
                    comboCounter >= 4 ? "B" : "C";
            int cx = sw - 74;
            int cy = sh / 2 - 20;
            ctx.fill(cx - 8, cy - 8, cx + 62, cy + 32, 0xBB111318);
            ctx.drawTextWithShadow(tr, comboCounter + " HITS", cx, cy, 0xFFFFFFFF);
            ctx.drawTextWithShadow(tr, "RANK " + rank, cx, cy + 12, 0xFFFFD95A);
            int maxDecay = Math.max(1, ModConfig.get().comboResetTicks);
            int barW = (int) (54 * Math.clamp((float) comboDecayTicks / (float) maxDecay, 0f, 1f));
            ctx.fill(cx, cy + 24, cx + 54, cy + 27, 0xFF2B2F3A);
            ctx.fill(cx, cy + 24, cx + barW, cy + 27, 0xFFFF5A1F);
        }

        // 6. Compact screen-space damage pop feed (recent hits)
        var entries = FloatingDamageManager.entries();
        int idx = 0;
        for (int i = entries.size() - 1; i >= 0 && idx < 4; i--) {
            FloatingDamageManager.Entry e = entries.get(i);
            String txt = String.format(Locale.US, "%s%.0f%s",
                    e.isCrit ? "CRIT " : "", e.amount, e.isKill ? " KO!" : "");
            int color = e.isKill ? 0xFFFF3B30 : e.isCrit ? 0xFFFFD95A : (0xFF000000 | e.colorHex);
            ctx.drawTextWithShadow(tr, txt, sw / 2 + 44, sh / 2 - 12 - idx * 11, color);
            idx++;
        }
    }
}
