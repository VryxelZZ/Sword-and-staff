package com.swordandstaff.client.vfx;

import com.swordandstaff.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class VfxManager {
    private record VfxRequest(String type, Vec3d origin, Vec3d dir, float radius, int primary, int secondary) {}
    private static final Queue<VfxRequest> QUEUE = new ArrayDeque<>();

    public static void enqueue(String type, Vec3d origin, Vec3d dir, float radius, int primary, int secondary) {
        if (QUEUE.size() < 64) {
            QUEUE.add(new VfxRequest(type, origin, dir, radius, primary, secondary));
        }
    }

    private static DustParticleEffect dust(int rgb, float scale) {
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        return new DustParticleEffect(new Vector3f(r, g, b), scale);
    }

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            QUEUE.clear();
            return;
        }
        int budget = ModConfig.get().maxParticlesPerTick;
        int used = 0;

        while (!QUEUE.isEmpty() && used < budget) {
            VfxRequest req = QUEUE.poll();
            if (req.origin.squaredDistanceTo(client.player.getPos()) > 64 * 64) continue;
            used += spawnEffect(world, req);
        }
    }

    private static int spawnEffect(ClientWorld world, VfxRequest r) {
        DustParticleEffect p1 = dust(r.primary, 1.35f);
        DustParticleEffect p2 = dust(r.secondary, 1.0f);
        int count = 0;
        Vec3d forward = r.dir.lengthSquared() < 0.0001 ? new Vec3d(0, 0, 1) : r.dir.normalize();
        Vec3d right = forward.crossProduct(new Vec3d(0, 1, 0));
        if (right.lengthSquared() < 0.0001) right = new Vec3d(1, 0, 0);
        right = right.normalize();

        switch (r.type) {
            case "slash_arc" -> {
                for (int i = -7; i <= 7; i++) {
                    double angle = Math.toRadians(i * 11.0);
                    Vec3d pos = r.origin.add(forward.multiply(Math.cos(angle) * r.radius * 0.6))
                            .add(right.multiply(Math.sin(angle) * r.radius));
                    world.addParticle(i % 2 == 0 ? p1 : p2, pos.x, pos.y, pos.z, 0, 0.02, 0);
                    count++;
                }
            }
            case "weapon_trail" -> {
                for (int i = 0; i < 6; i++) {
                    double spread = (i - 2.5) * 0.14;
                    world.addParticle(i % 2 == 0 ? p1 : p2,
                            r.origin.x + right.x * spread,
                            r.origin.y + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.25,
                            r.origin.z + right.z * spread, 0, 0.01, 0);
                    count++;
                }
            }
            case "magic_circle" -> {
                int points = 24;
                for (int i = 0; i < points; i++) {
                    double a = (Math.PI * 2.0 * i) / points;
                    double x = r.origin.x + Math.cos(a) * r.radius;
                    double z = r.origin.z + Math.sin(a) * r.radius;
                    world.addParticle(i % 3 == 0 ? p2 : p1, x, r.origin.y + 0.08, z, 0, 0.03, 0);
                    count++;
                    if (i % 4 == 0) {
                        world.addParticle(p2, r.origin.x + Math.cos(a) * r.radius * 0.55,
                                r.origin.y + 0.12, r.origin.z + Math.sin(a) * r.radius * 0.55, 0, 0.06, 0);
                        count++;
                    }
                }
            }
            case "energy_wave", "ice_ring" -> {
                int points = 28;
                for (int i = 0; i < points; i++) {
                    double a = (Math.PI * 2.0 * i) / points;
                    double vx = Math.cos(a) * 0.26;
                    double vz = Math.sin(a) * 0.26;
                    world.addParticle(r.type.equals("ice_ring") ? ParticleTypes.SNOWFLAKE : p1,
                            r.origin.x + Math.cos(a) * (r.radius * 0.45),
                            r.origin.y + 0.35,
                            r.origin.z + Math.sin(a) * (r.radius * 0.45),
                            vx, 0.02, vz);
                    count++;
                }
            }
            case "lightning_bolt" -> {
                for (int i = 0; i < 16; i++) {
                    double y = r.origin.y + i * 0.55;
                    double jx = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.7;
                    double jz = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.7;
                    world.addParticle(i % 2 == 0 ? p1 : ParticleTypes.ELECTRIC_SPARK,
                            r.origin.x + jx, y, r.origin.z + jz, 0, -0.08, 0);
                    count++;
                }
            }
            case "fire_trail" -> {
                for (int i = 0; i < 16; i++) {
                    Vec3d pos = r.origin.add(forward.multiply(i * 0.32));
                    world.addParticle(i % 2 == 0 ? ParticleTypes.FLAME : p1, pos.x, pos.y + 0.15, pos.z, 0, 0.05, 0);
                    count++;
                }
            }
            case "explosion", "dark_explosion" -> {
                world.addParticle(ParticleTypes.EXPLOSION, r.origin.x, r.origin.y, r.origin.z, 0, 0, 0);
                for (int i = 0; i < 24; i++) {
                    double theta = ThreadLocalRandom.current().nextDouble() * Math.PI * 2;
                    double phi = ThreadLocalRandom.current().nextDouble() * Math.PI;
                    double s = 0.25 + ThreadLocalRandom.current().nextDouble() * 0.25;
                    world.addParticle(i % 2 == 0 ? p1 : p2, r.origin.x, r.origin.y, r.origin.z,
                            Math.sin(phi) * Math.cos(theta) * s,
                            Math.cos(phi) * s * 0.7,
                            Math.sin(phi) * Math.sin(theta) * s);
                    count++;
                }
            }
            case "ultimate_pillar" -> {
                // Cinematic vertical pillar + expanding shockwave ring
                for (int y = 0; y < 22; y++) {
                    double a = y * 0.65;
                    world.addParticle(p1, r.origin.x + Math.cos(a) * 1.1, r.origin.y + y * 0.45,
                            r.origin.z + Math.sin(a) * 1.1, 0, 0.08, 0);
                    world.addParticle(p2, r.origin.x - Math.cos(a) * 1.1, r.origin.y + y * 0.45,
                            r.origin.z - Math.sin(a) * 1.1, 0, 0.08, 0);
                    count += 2;
                }
                for (int i = 0; i < 32; i++) {
                    double a = (Math.PI * 2.0 * i) / 32.0;
                    world.addParticle(p1, r.origin.x + Math.cos(a) * 0.6, r.origin.y + 0.3,
                            r.origin.z + Math.sin(a) * 0.6,
                            Math.cos(a) * 0.48, 0.04, Math.sin(a) * 0.48);
                    count++;
                }
            }
            case "hit_impact" -> {
                for (int i = 0; i < 12; i++) {
                    double rx = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.4;
                    double ry = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.4;
                    double rz = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.4;
                    world.addParticle(i % 2 == 0 ? ParticleTypes.CRIT : p1, r.origin.x, r.origin.y, r.origin.z, rx, ry, rz);
                    count++;
                }
            }
            default -> {
                world.addParticle(p1, r.origin.x, r.origin.y, r.origin.z, 0, 0.05, 0);
                count = 1;
            }
        }
        return count;
    }
}
