package com.swordandstaff.client.input;

import com.swordandstaff.network.ModNetworking;
import com.swordandstaff.weapon.CombatWeaponItem;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ModKeybinds {
    public static KeyBinding SKILL_1;
    public static KeyBinding SKILL_2;
    public static KeyBinding SKILL_3;
    public static KeyBinding SKILL_4;
    public static KeyBinding ULTIMATE;

    private static boolean wasAttackDown = false;

    public static void register() {
        SKILL_1 = registerKey("key.swordandstaff.skill_1", GLFW.GLFW_KEY_Z);
        SKILL_2 = registerKey("key.swordandstaff.skill_2", GLFW.GLFW_KEY_X);
        SKILL_3 = registerKey("key.swordandstaff.skill_3", GLFW.GLFW_KEY_C);
        SKILL_4 = registerKey("key.swordandstaff.skill_4", GLFW.GLFW_KEY_V);
        ULTIMATE = registerKey("key.swordandstaff.ultimate", GLFW.GLFW_KEY_R);
    }

    private static KeyBinding registerKey(String id, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                id, InputUtil.Type.KEYSYM, key, "key.categories.swordandstaff"
        ));
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;
        if (!(client.player.getMainHandStack().getItem() instanceof CombatWeaponItem)) return;

        // Intercept M1 press for smooth combo execution
        boolean attackDown = client.options.attackKey.isPressed();
        if (attackDown && !wasAttackDown) {
            ClientPlayNetworking.send(new ModNetworking.M1AttackPayload(true));
        }
        wasAttackDown = attackDown;

        if (SKILL_1.wasPressed()) ClientPlayNetworking.send(new ModNetworking.CastSkillPayload(0));
        if (SKILL_2.wasPressed()) ClientPlayNetworking.send(new ModNetworking.CastSkillPayload(1));
        if (SKILL_3.wasPressed()) ClientPlayNetworking.send(new ModNetworking.CastSkillPayload(2));
        if (SKILL_4.wasPressed()) ClientPlayNetworking.send(new ModNetworking.CastSkillPayload(3));
        if (ULTIMATE.wasPressed()) ClientPlayNetworking.send(new ModNetworking.CastSkillPayload(4));
    }
}
