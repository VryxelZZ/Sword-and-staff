package com.swordandstaff.client;

import com.swordandstaff.client.animation.AnimationRegistry;
import com.swordandstaff.client.animation.PlayerAnimatorController;
import com.swordandstaff.client.hud.CombatHudOverlay;
import com.swordandstaff.client.input.ModKeybinds;
import com.swordandstaff.client.vfx.FloatingDamageManager;
import com.swordandstaff.client.vfx.VfxManager;
import com.swordandstaff.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class SwordAndStaffClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AnimationRegistry.registerAll();
        ModKeybinds.register();
        ModNetworking.registerClientReceivers();

        HudRenderCallback.EVENT.register(CombatHudOverlay::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModKeybinds.tick(client);
            PlayerAnimatorController.tickClient(client);
            VfxManager.tick(client);
            FloatingDamageManager.tick();
            CombatHudOverlay.tick();
        });
    }
}
