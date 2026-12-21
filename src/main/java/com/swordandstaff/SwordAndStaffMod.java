package com.swordandstaff;

import com.swordandstaff.combat.CombatManager;
import com.swordandstaff.config.ModConfig;
import com.swordandstaff.network.ModNetworking;
import com.swordandstaff.skill.SkillRegistry;
import com.swordandstaff.weapon.WeaponRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SwordAndStaffMod implements ModInitializer {
    public static final String MOD_ID = "swordandstaff";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModConfig.get();
        SkillRegistry.registerAll();
        WeaponRegistry.registerAll();
        ModNetworking.registerCommonPayloads();
        ModNetworking.registerServerReceivers();

        ServerTickEvents.END_SERVER_TICK.register(CombatManager::tickServer);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                CombatManager.clearPlayer(handler.player.getUuid()));

        LOGGER.info("[Sword and Staff] Combat Mod initialized with {} weapons and {} skills.",
                WeaponRegistry.all().size(), SkillRegistry.all().size());
    }
}
