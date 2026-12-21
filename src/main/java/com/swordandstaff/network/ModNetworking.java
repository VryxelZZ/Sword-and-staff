package com.swordandstaff.network;

import com.swordandstaff.SwordAndStaffMod;
import com.swordandstaff.client.animation.PlayerAnimatorController;
import com.swordandstaff.client.hud.CombatHudOverlay;
import com.swordandstaff.client.vfx.FloatingDamageManager;
import com.swordandstaff.client.vfx.VfxManager;
import com.swordandstaff.combat.CombatManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public class ModNetworking {

    // ===== C2S Payloads =====
    public record M1AttackPayload(boolean pressed) implements CustomPayload {
        public static final Id<M1AttackPayload> ID = new Id<>(SwordAndStaffMod.id("m1_attack"));
        public static final PacketCodec<RegistryByteBuf, M1AttackPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.BOOL, M1AttackPayload::pressed, M1AttackPayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record CastSkillPayload(int slotIndex) implements CustomPayload {
        public static final Id<CastSkillPayload> ID = new Id<>(SwordAndStaffMod.id("cast_skill"));
        public static final PacketCodec<RegistryByteBuf, CastSkillPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.VAR_INT, CastSkillPayload::slotIndex, CastSkillPayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    // ===== S2C Payloads =====
    public record AnimationSyncPayload(String playerUuid, String animId, int durationTicks, int priority) implements CustomPayload {
        public static final Id<AnimationSyncPayload> ID = new Id<>(SwordAndStaffMod.id("anim_sync"));
        public static final PacketCodec<RegistryByteBuf, AnimationSyncPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.STRING, AnimationSyncPayload::playerUuid,
                        PacketCodecs.STRING, AnimationSyncPayload::animId,
                        PacketCodecs.VAR_INT, AnimationSyncPayload::durationTicks,
                        PacketCodecs.VAR_INT, AnimationSyncPayload::priority,
                        AnimationSyncPayload::new
                );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record DamageIndicatorPayload(double x, double y, double z, float amount, boolean isCrit, int colorHex, boolean isKill) implements CustomPayload {
        public static final Id<DamageIndicatorPayload> ID = new Id<>(SwordAndStaffMod.id("damage_ind"));
        public static final PacketCodec<RegistryByteBuf, DamageIndicatorPayload> CODEC =
                PacketCodec.of(
                        (v, buf) -> {
                            buf.writeDouble(v.x);
                            buf.writeDouble(v.y);
                            buf.writeDouble(v.z);
                            buf.writeFloat(v.amount);
                            buf.writeBoolean(v.isCrit);
                            buf.writeInt(v.colorHex);
                            buf.writeBoolean(v.isKill);
                        },
                        buf -> new DamageIndicatorPayload(
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readDouble(),
                                buf.readFloat(),
                                buf.readBoolean(),
                                buf.readInt(),
                                buf.readBoolean()
                        )
                );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }       @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record VfxEventPayload(
            String vfxType,
            double x, double y, double z,
            double dirX, double dirY, double dirZ,
            float radius,
            int primaryColor,
            int secondaryColor
    ) implements CustomPayload {
        public static final Id<VfxEventPayload> ID = new Id<>(SwordAndStaffMod.id("vfx_event"));
        public static final PacketCodec<RegistryByteBuf, VfxEventPayload> CODEC =
                PacketCodec.of(
                        (value, buf) -> {
                            buf.writeString(value.vfxType);
                            buf.writeDouble(value.x);
                            buf.writeDouble(value.y);
                            buf.writeDouble(value.z);
                            buf.writeDouble(value.dirX);
                            buf.writeDouble(value.dirY);
                            buf.writeDouble(value.dirZ);
                            buf.writeFloat(value.radius);
                            buf.writeInt(value.primaryColor);
                            buf.writeInt(value.secondaryColor);
                        },
                        buf -> new VfxEventPayload(
                                buf.readString(),
                                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                                buf.readFloat(), buf.readInt(), buf.readInt()
                        )
                );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record CombatSyncPayload(
            int comboCounter,
            int comboDecayTicks,
            String targetName,
            float targetHp,
            float targetMaxHp,
            int cd0, int cd1, int cd2, int cd3, int cd4,
            int max0, int max1, int max2, int max3, int max4
    ) implements CustomPayload {
        public static final Id<CombatSyncPayload> ID = new Id<>(SwordAndStaffMod.id("combat_sync"));
        public static final PacketCodec<RegistryByteBuf, CombatSyncPayload> CODEC =
                PacketCodec.of(
                        (v, b) -> {
                            b.writeVarInt(v.comboCounter);
                            b.writeVarInt(v.comboDecayTicks);
                            b.writeString(v.targetName);
                            b.writeFloat(v.targetHp);
                            b.writeFloat(v.targetMaxHp);
                            b.writeVarInt(v.cd0); b.writeVarInt(v.cd1); b.writeVarInt(v.cd2); b.writeVarInt(v.cd3); b.writeVarInt(v.cd4);
                            b.writeVarInt(v.max0); b.writeVarInt(v.max1); b.writeVarInt(v.max2); b.writeVarInt(v.max3); b.writeVarInt(v.max4);
                        },
                        b -> new CombatSyncPayload(
                                b.readVarInt(), b.readVarInt(), b.readString(), b.readFloat(), b.readFloat(),
                                b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                                b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt()
                        )
                );
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerCommonPayloads() {
        PayloadTypeRegistry.playC2S().register(M1AttackPayload.ID, M1AttackPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CastSkillPayload.ID, CastSkillPayload.CODEC);

        PayloadTypeRegistry.playS2C().register(AnimationSyncPayload.ID, AnimationSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DamageIndicatorPayload.ID, DamageIndicatorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VfxEventPayload.ID, VfxEventPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CombatSyncPayload.ID, CombatSyncPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(M1AttackPayload.ID, (payload, context) ->
                context.server().execute(() -> CombatManager.handleM1Attack(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(CastSkillPayload.ID, (payload, context) ->
                context.server().execute(() -> CombatManager.handleSkillCast(context.player(), payload.slotIndex())));
    }

    @Environment(EnvType.CLIENT)
    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(AnimationSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    try {
                        UUID uuid = UUID.fromString(payload.playerUuid());
                        PlayerAnimatorController.playRemote(uuid, payload.animId(), payload.durationTicks(), payload.priority());
                    } catch (IllegalArgumentException ignored) {}
                }));

        ClientPlayNetworking.registerGlobalReceiver(DamageIndicatorPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    FloatingDamageManager.spawn(payload.x(), payload.y(), payload.z(),
                            payload.amount(), payload.isCrit(), payload.colorHex(), payload.isKill());
                    if (payload.isCrit()) CombatHudOverlay.triggerCritFlash();
                }));

        ClientPlayNetworking.registerGlobalReceiver(VfxEventPayload.ID, (payload, context) ->
                context.client().execute(() ->
                        VfxManager.enqueue(payload.vfxType(),
                                new Vec3d(payload.x(), payload.y(), payload.z()),
                                new Vec3d(payload.dirX(), payload.dirY(), payload.dirZ()),
                                payload.radius(), payload.primaryColor(), payload.secondaryColor())));

        ClientPlayNetworking.registerGlobalReceiver(CombatSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> CombatHudOverlay.updateSync(payload)));
    }

    // ===== Broadcast helpers =====
    public static void broadcastAnimation(Entity source, String animId, int durationTicks, int priority) {
        AnimationSyncPayload payload = new AnimationSyncPayload(source.getUuidAsString(), animId, durationTicks, priority);
        if (source instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, payload);
        }
        for (ServerPlayerEntity tracker : PlayerLookup.tracking(source)) {
            ServerPlayNetworking.send(tracker, payload);
        }
    }

    public static void broadcastVfx(Entity source, String vfxType, Vec3d origin, Vec3d dir, float radius, int primary, int secondary) {
        VfxEventPayload payload = new VfxEventPayload(vfxType, origin.x, origin.y, origin.z, dir.x, dir.y, dir.z, radius, primary, secondary);
        if (source instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, payload);
        }
        for (ServerPlayerEntity tracker : PlayerLookup.tracking(source)) {
            ServerPlayNetworking.send(tracker, payload);
        }
    }

    public static void broadcastDamage(Entity target, float amount, boolean isCrit, int colorHex, boolean isKill) {
        DamageIndicatorPayload payload = new DamageIndicatorPayload(
                target.getX(), target.getY() + target.getHeight() + 0.3, target.getZ(),
                amount, isCrit, colorHex, isKill
        );
        for (ServerPlayerEntity tracker : PlayerLookup.tracking(target)) {
            ServerPlayNetworking.send(tracker, payload);
        }
        if (target instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, payload);
        }
    }

    public static void sendSync(ServerPlayerEntity player, CombatSyncPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }
}
