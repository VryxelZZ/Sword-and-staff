package com.swordandstaff.client.animation;

import com.swordandstaff.weapon.CombatWeaponItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerAnimatorController {
    private static class ActiveState {
        String animId;
        int ageTicks;
        int durationTicks;
        int priority;
        AnimationPose currentPose = AnimationPose.neutral();
    }

    private static final Map<UUID, ActiveState> ACTIVE = new HashMap<>();

    public static void playRemote(UUID playerUuid, String animId, int durationTicks, int priority) {
        ActiveState st = ACTIVE.computeIfAbsent(playerUuid, k -> new ActiveState());
        // Priority guard prevents animation conflicts
        if (st.animId != null && st.ageTicks < st.durationTicks && priority < st.priority) {
            return;
        }
        st.animId = animId;
        st.ageTicks = 0;
        st.durationTicks = Math.max(4, durationTicks);
        st.priority = priority;
    }

    public static void tickClient(MinecraftClient client) {
        if (client.world == null) {
            ACTIVE.clear();
            return;
        }
        for (PlayerEntity player : client.world.getPlayers()) {
            UUID id = player.getUuid();
            ActiveState st = ACTIVE.computeIfAbsent(id, k -> new ActiveState());
            boolean holdingCombatWeapon = player.getMainHandStack().getItem() instanceof CombatWeaponItem;

            if (st.animId != null && st.ageTicks < st.durationTicks) {
                st.ageTicks++;
                AnimationClip clip = AnimationRegistry.get(st.animId);
                if (clip != null) {
                    float t = (float) st.ageTicks / (float) st.durationTicks;
                    st.currentPose = AnimationPose.lerp(st.currentPose, clip.sample(t), 0.48f);
                    continue;
                }
            }

            // Fallback to locomotion / idle stance when holding a Sword or Staff
            if (holdingCombatWeapon) {
                CombatWeaponItem weapon = (CombatWeaponItem) player.getMainHandStack().getItem();
                String targetId;
                if (!player.isOnGround()) {
                    targetId = "jump_combat";
                } else if (player.isSprinting()) {
                    targetId = weapon.getDefinition().runAnimId();
                } else if (player.getVelocity().horizontalLengthSquared() > 0.0025) {
                    targetId = "walk_combat";
                } else {
                    targetId = weapon.getDefinition().idleAnimId();
                }
                AnimationClip clip = AnimationRegistry.get(targetId);
                if (clip != null) {
                    float loopT = (player.age % 32) / 32.0f;
                    st.currentPose = AnimationPose.lerp(st.currentPose, clip.sample(loopT), 0.25f);
                }
            } else {
                st.animId = null;
                st.priority = 0;
                st.currentPose = AnimationPose.lerp(st.currentPose, AnimationPose.neutral(), 0.25f);
            }
        }
    }

    public static AnimationPose getPose(UUID uuid) {
        ActiveState st = ACTIVE.get(uuid);
        return st != null ? st.currentPose : null;
    }

    public static boolean isAnimating(UUID uuid) {
        ActiveState st = ACTIVE.get(uuid);
        return st != null && st.animId != null && st.ageTicks < st.durationTicks;
    }
}
