package com.swordandstaff.combat;

import com.swordandstaff.config.ModConfig;
import com.swordandstaff.network.ModNetworking;
import com.swordandstaff.skill.SkillArchetype;
import com.swordandstaff.skill.SkillDefinition;
import com.swordandstaff.skill.SkillSlot;
import com.swordandstaff.weapon.CombatWeaponItem;
import com.swordandstaff.weapon.WeaponDefinition;
import com.swordandstaff.weapon.WeaponType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class CombatManager {
    private static final Map<UUID, CombatState> STATES = new HashMap<>();

    public static CombatState stateOf(UUID uuid) {
        return STATES.computeIfAbsent(uuid, k -> new CombatState());
    }

    public static void clearPlayer(UUID uuid) {
        STATES.remove(uuid);
    }

    public static CombatWeaponItem getHeldWeapon(ServerPlayerEntity player) {
        ItemStack stack = player.getMainHandStack();
        if (stack.getItem() instanceof CombatWeaponItem weapon) {
            return weapon;
        }
        return null;
    }

    public static void tickServer(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            CombatState state = stateOf(player.getUuid());
            state.tick();

            // Execute pending skill once cast wind-up completes
            if (state.pendingSkill != null) {
                state.pendingCastTicks--;
                if (state.pendingCastTicks <= 0) {
                    SkillDefinition skill = state.pendingSkill;
                    state.pendingSkill = null;
                    CombatWeaponItem weapon = getHeldWeapon(player);
                    if (weapon != null) {
                        executeSkillTrigger(player, weapon.getDefinition(), skill, state);
                    }
                }
            }

            // Refresh target HP if still alive
            if (state.lastTargetUuid != null && player.getWorld() instanceof ServerWorld sw) {
                Entity e = sw.getEntity(state.lastTargetUuid);
                if (e instanceof LivingEntity le && le.isAlive()) {
                    state.lastTargetHp = le.getHealth();
                    state.lastTargetMaxHp = le.getMaxHealth();
                } else {
                    state.lastTargetUuid = null;
                    state.targetBarTicks = 0;
                }
            }

            // Periodic HUD sync (every 2 ticks = 10 Hz for smooth cooldowns & HP)
            state.syncTimer++;
            if (state.syncTimer >= 2) {
                state.syncTimer = 0;
                ModNetworking.sendSync(player, new ModNetworking.CombatSyncPayload(
                        state.comboHitCounter,
                        state.comboCounterDecayTicks,
                        state.lastTargetName,
                        state.lastTargetHp,
                        state.lastTargetMaxHp,
                        state.skillCooldowns[0], state.skillCooldowns[1], state.skillCooldowns[2],
                        state.skillCooldowns[3], state.skillCooldowns[4],
                        state.skillMaxCooldowns[0], state.skillMaxCooldowns[1], state.skillMaxCooldowns[2],
                        state.skillMaxCooldowns[3], state.skillMaxCooldowns[4]
                ));
            }
        }
    }

    public static void handleM1Attack(ServerPlayerEntity player) {
        CombatWeaponItem weaponItem = getHeldWeapon(player);
        if (weaponItem == null) return;

        CombatState state = stateOf(player.getUuid());
        if (state.attackLockTicks > 0 || state.pendingSkill != null) return;

        WeaponDefinition def = weaponItem.getDefinition();
        int stepIdx = state.comboStep % def.comboLength();
        ComboStep step = def.m1Combo().get(stepIdx);

        state.comboStep = (stepIdx + 1) % def.comboLength();
        state.comboWindowTicks = 38;
        state.attackLockTicks = step.recoveryTicks();

        Vec3d look = player.getRotationVec(1.0f).normalize();

        // Slight forward combat lunge for melee swords
        if (step.lungeSpeed() > 0 && def.type() == WeaponType.SWORD) {
            player.addVelocity(look.x * step.lungeSpeed(), 0.08, look.z * step.lungeSpeed());
            player.velocityModified = true;
        }

        // Play custom M1 animation across nearby players
        ModNetworking.broadcastAnimation(player, step.animationId(), step.recoveryTicks() + 4, 20);

        // Weapon VFX trail / slash / finisher
        Vec3d origin = player.getEyePos().add(look.multiply(def.type() == WeaponType.SWORD ? 1.8 : 1.5));
        ModNetworking.broadcastVfx(player, step.vfxType(), origin, look,
                (float) (step.finisher() ? 3.8 : 2.2), def.primaryColor(), def.secondaryColor());

        // Sound per hit
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                def.type() == WeaponType.SWORD ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP : SoundEvents.ENTITY_BLAZE_SHOOT,
                SoundCategory.PLAYERS, step.finisher() ? 1.2f : 0.8f, step.soundPitch());

        // Hit detection (Server-side)
        if (def.type() == WeaponType.SWORD) {
            applyConeDamage(player, def, state, step.range(), step.arcDegrees(), step.damageMultiplier(),
                    step.knockback(), step.finisher(), false, false, false, false);
        } else {
            applyStaffBeamDamage(player, def, state, step.range(), 1.85, step.damageMultiplier(),
                    step.knockback(), step.finisher());
        }
    }

    public static void handleSkillCast(ServerPlayerEntity player, int slotIndex) {
        CombatWeaponItem weaponItem = getHeldWeapon(player);
        if (weaponItem == null) return;

        SkillSlot slot = SkillSlot.byIndex(slotIndex);
        SkillDefinition skill = weaponItem.getSkill(slot);
        if (skill == null) return;

        CombatState state = stateOf(player.getUuid());
        if (state.pendingSkill != null || state.skillCooldowns[slot.getIndex()] > 0) return;

        int adjustedCooldown = (int) Math.max(10, Math.round(skill.cooldownTicks() * ModConfig.get().globalCooldownMultiplier));
        state.skillCooldowns[slot.getIndex()] = adjustedCooldown;
        state.skillMaxCooldowns[slot.getIndex()] = adjustedCooldown;
        state.pendingSkill = skill;
        state.pendingCastTicks = Math.max(1, skill.castTicks());
        state.attackLockTicks = skill.castTicks() + 10;

        int animPriority = slot == SkillSlot.ULTIMATE ? 100 : 50;
        ModNetworking.broadcastAnimation(player, skill.castAnimId(), skill.castTicks() + 14, animPriority);

        // Cast wind-up magic circle & charge sound
        ModNetworking.broadcastVfx(player, "magic_circle", player.getPos().add(0, 0.1, 0),
                player.getRotationVec(1.0f), (float) Math.max(1.8, skill.radius() * 0.5),
                skill.primaryColor(), skill.secondaryColor());

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                slot == SkillSlot.ULTIMATE ? SoundEvents.ENTITY_WITHER_SPAWN : SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK,
                SoundCategory.PLAYERS, slot == SkillSlot.ULTIMATE ? 1.0f : 0.75f, skill.soundPitch());
    }

    private static void executeSkillTrigger(ServerPlayerEntity player, WeaponDefinition def, SkillDefinition skill, CombatState state) {
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d origin = player.getPos().add(0, 1.0, 0);

        if (skill.dashVelocity() > 0) {
            double yBoost = skill.archetype() == SkillArchetype.DASH_MOBILITY ? 0.28 : 0.12;
            player.setVelocity(look.x * skill.dashVelocity(), yBoost, look.z * skill.dashVelocity());
            player.velocityModified = true;
        }

        if (skill.grantsAbsorption()) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 120, 1, false, true));
        }

        int animPriority = skill.slot() == SkillSlot.ULTIMATE ? 100 : 60;
        ModNetworking.broadcastAnimation(player, skill.attackAnimId(),
                skill.slot() == SkillSlot.ULTIMATE ? 28 : 16, animPriority);

        Vec3d vfxOrigin = skill.range() > 0 ? player.getEyePos().add(look.multiply(Math.min(skill.range() * 0.6, 5.0))) : origin;
        ModNetworking.broadcastVfx(player, skill.vfxType(), vfxOrigin, look,
                (float) Math.max(2.5, skill.radius()), skill.primaryColor(), skill.secondaryColor());

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                skill.slot() == SkillSlot.ULTIMATE ? SoundEvents.ENTITY_GENERIC_EXPLODE.value() : SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.PLAYERS, skill.slot() == SkillSlot.ULTIMATE ? 1.4f : 0.9f, skill.soundPitch());

        if (skill.archetype() == SkillArchetype.PROJECTILE_BARRAGE) {
            applyStaffBeamDamage(player, def, state, skill.range(), skill.radius(), skill.damageMultiplier(),
                    skill.knockback(), false);
        } else {
            double centerOffset = skill.range() > 0 && skill.archetype() != SkillArchetype.AOE_BURST ? Math.min(skill.range() * 0.45, 4.0) : 0.0;
            Vec3d center = origin.add(look.multiply(centerOffset));
            applyRadialDamage(player, def, state, center, Math.max(skill.radius(), 2.8), skill.damageMultiplier(),
                    skill.knockback(), skill.slot() == SkillSlot.ULTIMATE,
                    skill.appliesBurn(), skill.appliesSlow(), skill.appliesLift(), skill.appliesPull());
        }
    }

    private static void applyConeDamage(ServerPlayerEntity attacker, WeaponDefinition def, CombatState state,
                                        double range, double arcDeg, double mult, double kb, boolean forceCrit,
                                        boolean burn, boolean slow, boolean lift, boolean pull) {
        Vec3d look = attacker.getRotationVec(1.0f).normalize();
        double minDot = Math.cos(Math.toRadians(arcDeg * 0.5));
        Box box = attacker.getBoundingBox().expand(range);
        for (LivingEntity target : attacker.getWorld().getEntitiesByClass(LivingEntity.class, box, e -> e != attacker && e.isAlive())) {
            Vec3d toTarget = target.getPos().add(0, target.getHeight() * 0.5, 0).subtract(attacker.getEyePos());
            if (toTarget.length() > range) continue;
            if (toTarget.normalize().dotProduct(look) < minDot) continue;
            dealHit(attacker, target, def, state, mult, kb, forceCrit, burn, slow, lift, pull);
        }
    }

    private static void applyStaffBeamDamage(ServerPlayerEntity attacker, WeaponDefinition def, CombatState state,
                                             double range, double radius, double mult, double kb, boolean forceCrit) {
        Vec3d start = attacker.getEyePos();
        Vec3d look = attacker.getRotationVec(1.0f).normalize();
        Vec3d end = start.add(look.multiply(range));
        Box box = new Box(start, end).expand(radius);
        Set<UUID> hit = new HashSet<>();

        for (double d = 1.0; d <= range; d += 1.2) {
            Vec3d sample = start.add(look.multiply(d));
            if (d % 2.4 < 1.2) {
                ModNetworking.broadcastVfx(attacker, "weapon_trail", sample, look, 0.8f, def.primaryColor(), def.secondaryColor());
            }
            for (LivingEntity target : attacker.getWorld().getEntitiesByClass(LivingEntity.class,
                    Box.of(sample, radius * 2, radius * 2, radius * 2), e -> e != attacker && e.isAlive())) {
                if (hit.add(target.getUuid())) {
                    dealHit(attacker, target, def, state, mult, kb, forceCrit, false, false, false, false);
                }
            }
        }
    }

    private static void applyRadialDamage(ServerPlayerEntity attacker, WeaponDefinition def, CombatState state,
                                          Vec3d center, double radius, double mult, double kb, boolean forceCrit,
                                          boolean burn, boolean slow, boolean lift, boolean pull) {
        Box box = Box.of(center, radius * 2, radius * 2, radius * 2);
        for (LivingEntity target : attacker.getWorld().getEntitiesByClass(LivingEntity.class, box, e -> e != attacker && e.isAlive())) {
            if (target.getPos().add(0, target.getHeight() * 0.5, 0).distanceTo(center) > radius) continue;
            dealHit(attacker, target, def, state, mult, kb, forceCrit, burn, slow, lift, pull);
        }
    }

    private static void dealHit(ServerPlayerEntity attacker, LivingEntity target, WeaponDefinition def, CombatState state,
                                double mult, double kb, boolean forceCrit,
                                boolean burn, boolean slow, boolean lift, boolean pull) {
        DamageCalculator.HitResult hit = DamageCalculator.calculate(attacker, target, def.baseDamage(), mult, forceCrit);
        boolean damaged = target.damage(attacker.getDamageSources().playerAttack(attacker), hit.finalDamage());
        if (!damaged) return;

        // Elemental status effects
        if (burn) target.setOnFireFor(4);
        if (slow) target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 2));
        if (lift) target.addVelocity(0, 0.58, 0);

        // Knockback or Gravity Pull
        Vec3d dir = target.getPos().subtract(attacker.getPos());
        Vec3d horiz = new Vec3d(dir.x, 0, dir.z);
        if (horiz.lengthSquared() > 0.0001) {
            horiz = horiz.normalize();
            if (pull) {
                target.addVelocity(-horiz.x * 0.72, 0.16, -horiz.z * 0.72);
            } else if (kb > 0) {
                target.addVelocity(horiz.x * kb, 0.22 + kb * 0.1, horiz.z * kb);
            }
            target.velocityModified = true;
        }

        // Update combo counter & Target HP bar
        state.comboHitCounter++;
        state.comboCounterDecayTicks = ModConfig.get().comboResetTicks;
        state.lastTargetUuid = target.getUuid();
        state.lastTargetName = target.getName().getString();
        state.lastTargetHp = Math.max(0f, target.getHealth());
        state.lastTargetMaxHp = target.getMaxHealth();
        state.targetBarTicks = 100;

        boolean isKill = !target.isAlive() || target.getHealth() <= 0f;

        // Impact VFX & hit reaction animation
        ModNetworking.broadcastVfx(target, "hit_impact", target.getPos().add(0, target.getHeight() * 0.5, 0),
                dir.normalize(), hit.isCritical() ? 2.2f : 1.3f, def.primaryColor(), def.secondaryColor());
        ModNetworking.broadcastDamage(target, hit.finalDamage(), hit.isCritical(), def.primaryColor(), isKill);

        if (target instanceof ServerPlayerEntity victim) {
            ModNetworking.broadcastAnimation(victim, "hit_reaction", 8, 80);
        }

        if (isKill) {
            ModNetworking.broadcastVfx(target, "explosion", target.getPos().add(0, 1.0, 0),
                    new Vec3d(0, 1, 0), 3.0f, def.primaryColor(), 0xFFFFFF);
            ModNetworking.broadcastAnimation(attacker, "victory_pose", 26, 40);
            attacker.getWorld().playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.9f, 1.35f);
        }
    }
}
