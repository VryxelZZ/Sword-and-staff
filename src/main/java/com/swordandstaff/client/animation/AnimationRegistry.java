package com.swordandstaff.client.animation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnimationRegistry {
    private static final Map<String, AnimationClip> CLIPS = new HashMap<>();

    private static void reg(String id, boolean looping, Keyframe... frames) {
        CLIPS.put(id, new AnimationClip(id, looping, List.of(frames)));
    }

    private static float rad(float deg) {
        return (float) Math.toRadians(deg);
    }

    public static void registerAll() {
        CLIPS.clear();

        // ===== LOCOMOTION & STANCES =====
        reg("idle_sword", true,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(6), rad(-18), 0).rightArm(rad(-38), rad(-14), rad(18)).leftArm(rad(-24), rad(22), rad(-18)).weapon(rad(-18), 0, rad(10))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(8), rad(-16), 0).rightArm(rad(-42), rad(-12), rad(20)).leftArm(rad(-28), rad(24), rad(-20)).weapon(rad(-22), 0, rad(12))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(6), rad(-18), 0).rightArm(rad(-38), rad(-14), rad(18)).leftArm(rad(-24), rad(22), rad(-18)).weapon(rad(-18), 0, rad(10)))
        );

        reg("idle_staff", true,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(3), rad(-12), 0).rightArm(rad(-52), rad(-10), rad(12)).leftArm(rad(-18), rad(18), rad(-14)).weapon(rad(10), 0, rad(-6))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(5), rad(-10), 0).rightArm(rad(-56), rad(-8), rad(15)).leftArm(rad(-22), rad(20), rad(-16)).weapon(rad(14), 0, rad(-4))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(3), rad(-12), 0).rightArm(rad(-52), rad(-10), rad(12)).leftArm(rad(-18), rad(18), rad(-14)).weapon(rad(10), 0, rad(-6)))
        );

        reg("walk_combat", true,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(10), rad(-8), 0).rightArm(rad(-34), rad(-8), rad(14)).leftArm(rad(18), rad(8), rad(-10)).legs(rad(22), rad(-22))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(12), rad(8), 0).rightArm(rad(-42), rad(-12), rad(16)).leftArm(rad(-18), rad(8), rad(-10)).legs(rad(-22), rad(22))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(10), rad(-8), 0).rightArm(rad(-34), rad(-8), rad(14)).leftArm(rad(18), rad(8), rad(-10)).legs(rad(22), rad(-22)))
        );

        reg("run_sword", true,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(24), rad(-22), 0).rightArm(rad(35), rad(-35), rad(28)).leftArm(rad(-30), rad(22), rad(-20)).legs(rad(38), rad(-34)).weapon(rad(20), 0, rad(15))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(28), rad(-18), 0).rightArm(rad(42), rad(-32), rad(30)).leftArm(rad(-15), rad(24), rad(-22)).legs(rad(-34), rad(38)).weapon(rad(24), 0, rad(18))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(24), rad(-22), 0).rightArm(rad(35), rad(-35), rad(28)).leftArm(rad(-30), rad(22), rad(-20)).legs(rad(38), rad(-34)).weapon(rad(20), 0, rad(15)))
        );

        reg("run_staff", true,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(20), rad(-12), 0).rightArm(rad(-25), rad(-15), rad(18)).leftArm(rad(-35), rad(20), rad(-18)).legs(rad(32), rad(-30)).weapon(rad(35), 0, rad(-10))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(22), rad(-8), 0).rightArm(rad(-18), rad(-12), rad(22)).leftArm(rad(-20), rad(22), rad(-20)).legs(rad(-30), rad(32)).weapon(rad(38), 0, rad(-12))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(20), rad(-12), 0).rightArm(rad(-25), rad(-15), rad(18)).leftArm(rad(-35), rad(20), rad(-18)).legs(rad(32), rad(-30)).weapon(rad(35), 0, rad(-10)))
        );

        reg("jump_combat", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-12), rad(-10), 0).rightArm(rad(-75), rad(-20), rad(25)).leftArm(rad(-50), rad(20), rad(-20)).legs(rad(-35), rad(18))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(8), rad(-15), 0).rightArm(rad(-55), rad(-10), rad(20)).leftArm(rad(-32), rad(18), rad(-15)).legs(rad(-20), rad(28)))
        );

        // ===== SWORD M1 COMBO (5 UNIQUE HITS) =====
        reg("sword_m1_1", false, // Right-to-left horizontal slash
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(8), rad(-42), 0).rightArm(rad(-72), rad(-68), rad(32)).leftArm(rad(-20), rad(18), rad(-16)).weapon(rad(-15), rad(10), rad(35))),
                new Keyframe(0.45f, AnimationPose.neutral().body(rad(14), rad(48), 0).rightArm(rad(-68), rad(62), rad(-24)).leftArm(rad(22), rad(-10), rad(-18)).weapon(rad(-40), rad(-20), rad(-30))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(6), rad(24), 0).rightArm(rad(-45), rad(35), rad(-10)).weapon(rad(-12), 0, rad(-10)))
        );

        reg("sword_m1_2", false, // Left-to-right reverse slash
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(10), rad(48), 0).rightArm(rad(-68), rad(68), rad(-34)).leftArm(rad(-32), rad(24), rad(-22)).weapon(rad(-25), rad(-20), rad(-40))),
                new Keyframe(0.45f, AnimationPose.neutral().body(rad(14), rad(-46), 0).rightArm(rad(-74), rad(-64), rad(38)).leftArm(rad(25), rad(-12), rad(-20)).weapon(rad(-45), rad(25), rad(38))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(8), rad(-22), 0).rightArm(rad(-42), rad(-30), rad(18)).weapon(rad(-18), 0, rad(15)))
        );

        reg("sword_m1_3", false, // Rising diagonal uppercut
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(22), rad(-30), 0).rightArm(rad(18), rad(-38), rad(22)).leftArm(rad(-15), rad(20), rad(-18)).weapon(rad(20), 0, rad(20))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(-14), rad(35), 0).rightArm(rad(-128), rad(28), rad(-15)).leftArm(rad(-35), rad(12), rad(-20)).weapon(rad(-65), 0, rad(-20))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(-6), rad(18), 0).rightArm(rad(-98), rad(18), rad(-8)).weapon(rad(-40), 0, rad(-10)))
        );

        reg("sword_m1_4", false, // 360 Spin cleave
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(12), rad(-90), 0).rightArm(rad(-82), rad(-60), rad(40)).leftArm(rad(-70), rad(45), rad(-35)).weapon(rad(-30), rad(20), rad(45))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(16), rad(90), 0).rightArm(rad(-85), rad(40), rad(-30)).leftArm(rad(-60), rad(-20), rad(-30)).weapon(rad(-45), rad(-25), rad(-30))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(10), rad(18), 0).rightArm(rad(-52), rad(18), rad(-12)).weapon(rad(-20), 0, 0))
        );

        reg("sword_m1_5", false, // Overhead Anime Finisher Slam
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-20), rad(-10), 0).rightArm(rad(-162), rad(-12), rad(18)).leftArm(rad(-145), rad(25), rad(-15)).legs(rad(-22), rad(18)).weapon(rad(-55), 0, 0)),
                new Keyframe(0.45f, AnimationPose.neutral().body(rad(34), rad(14), 0).rightArm(rad(-18), rad(16), rad(-8)).leftArm(rad(24), rad(-18), rad(-20)).legs(rad(28), rad(-26)).weapon(rad(52), 0, rad(-10))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(20), rad(8), 0).rightArm(rad(-35), rad(10), 0).weapon(rad(22), 0, 0))
        );

        // ===== STAFF M1 COMBO (4 UNIQUE CASTS) =====
        reg("staff_m1_1", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(5), rad(-22), 0).rightArm(rad(-78), rad(-32), rad(18)).weapon(rad(20), 0, rad(-10))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(10), rad(18), 0).rightArm(rad(-92), rad(14), rad(-8)).weapon(rad(-35), 0, 0)),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(4), rad(6), 0).rightArm(rad(-68), rad(6), 0).weapon(rad(-12), 0, 0))
        );

        reg("staff_m1_2", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(6), rad(24), 0).rightArm(rad(-82), rad(34), rad(-20)).leftArm(rad(-40), rad(12), rad(-15))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(10), rad(-18), 0).rightArm(rad(-95), rad(-18), rad(14)).leftArm(rad(-58), rad(-10), rad(-10))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(5), rad(-8), 0).rightArm(rad(-64), rad(-8), rad(6)))
        );

        reg("staff_m1_3", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-10), rad(-15), 0).rightArm(rad(-115), rad(-15), rad(25)).leftArm(rad(-95), rad(22), rad(-20))),
                new Keyframe(0.55f, AnimationPose.neutral().body(rad(14), rad(12), 0).rightArm(rad(-95), rad(8), rad(-10)).leftArm(rad(-78), rad(-12), rad(-8))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(6), rad(4), 0).rightArm(rad(-68), rad(4), 0))
        );

        reg("staff_m1_4", false, // Heavy Arcane Slam
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-18), 0, 0).rightArm(rad(-155), rad(-8), rad(10)).leftArm(rad(-135), rad(18), rad(-15)).weapon(rad(-30), 0, 0)),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(26), 0, 0).rightArm(rad(-45), 0, 0).leftArm(rad(-38), rad(12), rad(-12)).weapon(rad(48), 0, 0)),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(12), 0, 0).rightArm(rad(-62), 0, 0).weapon(rad(15), 0, 0))
        );

        // ===== SKILLS & ULTIMATES =====
        reg("skill_cast_sword", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(12), rad(-36), 0).rightArm(rad(-110), rad(-45), rad(25)).leftArm(rad(-65), rad(35), rad(-25)).weapon(rad(-35), 0, rad(20))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(16), rad(-42), 0).rightArm(rad(-122), rad(-50), rad(32)).leftArm(rad(-75), rad(42), rad(-28)).weapon(rad(-42), 0, rad(24)))
        );

        reg("skill_cast_staff", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-8), 0, 0).rightArm(rad(-130), rad(-12), rad(15)).leftArm(rad(-118), rad(20), rad(-18))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(-14), 0, 0).rightArm(rad(-148), rad(-10), rad(18)).leftArm(rad(-132), rad(22), rad(-20)))
        );

        reg("skill_quick_thrust", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(18), rad(-28), 0).rightArm(rad(-85), rad(-28), rad(18)).weapon(rad(-20), 0, 0)),
                new Keyframe(0.4f, AnimationPose.neutral().body(rad(28), rad(18), 0).rightArm(rad(-92), rad(12), rad(-6)).legs(rad(35), rad(-30)).weapon(rad(-82), 0, 0)),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(14), rad(8), 0).rightArm(rad(-62), rad(6), 0).weapon(rad(-24), 0, 0))
        );

        reg("skill_aoe_spin", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(15), rad(-120), 0).rightArm(rad(-88), rad(-75), rad(45)).leftArm(rad(-82), rad(65), rad(-40))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(18), rad(120), 0).rightArm(rad(-88), rad(75), rad(-45)).leftArm(rad(-82), rad(-65), rad(40))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(10), 0, 0).rightArm(rad(-52), 0, rad(15)))
        );

        reg("skill_special_channel", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-6), 0, 0).rightArm(rad(-115), rad(-22), rad(35)).leftArm(rad(-115), rad(22), rad(-35))),
                new Keyframe(0.5f, AnimationPose.neutral().body(rad(-12), 0, 0).rightArm(rad(-145), rad(-10), rad(42)).leftArm(rad(-145), rad(10), rad(-42))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(4), 0, 0).rightArm(rad(-85), rad(-15), rad(22)).leftArm(rad(-85), rad(15), rad(-22)))
        );

        reg("skill_dash", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(38), rad(-18), 0).rightArm(rad(52), rad(-28), rad(32)).leftArm(rad(-45), rad(20), rad(-25)).legs(rad(42), rad(-40))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(22), rad(12), 0).rightArm(rad(-68), rad(18), rad(-14)).leftArm(rad(20), rad(-12), rad(-18)))
        );

        reg("ultimate_sword_cinematic", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-18), rad(-25), 0).rightArm(rad(-165), rad(-20), rad(22)).leftArm(rad(-155), rad(25), rad(-22)).weapon(rad(-45), 0, 0)),
                new Keyframe(0.45f, AnimationPose.neutral().body(rad(-24), rad(20), 0).rightArm(rad(-175), rad(10), rad(-10)).leftArm(rad(-165), rad(15), rad(-12)).weapon(rad(-60), 0, 0)),
                new Keyframe(0.7f, AnimationPose.neutral().body(rad(38), rad(22), 0).rightArm(rad(-10), rad(22), rad(-12)).leftArm(rad(30), rad(-20), rad(-25)).legs(rad(36), rad(-32)).weapon(rad(60), 0, 0)),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(24), rad(12), 0).rightArm(rad(-32), rad(10), 0).weapon(rad(26), 0, 0))
        );

        reg("ultimate_staff_cinematic", false,
                new Keyframe(0.0f, AnimationPose.neutral().body(rad(-15), 0, 0).rightArm(rad(-168), rad(-12), rad(24)).leftArm(rad(-158), rad(24), rad(-24))),
                new Keyframe(0.55f, AnimationPose.neutral().body(rad(-22), 0, 0).rightArm(rad(-178), 0, rad(32)).leftArm(rad(-168), 0, rad(-32)).legs(rad(-18), rad(14))),
                new Keyframe(0.78f, AnimationPose.neutral().body(rad(26), 0, 0).rightArm(rad(-48), 0, 0).leftArm(rad(-42), rad(14), rad(-14)).weapon(rad(42), 0, 0)),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(10), 0, 0).rightArm(rad(-68), 0, 0))
        );

        // ===== HIT REACTION & VICTORY POSE =====
        reg("hit_reaction", false,
                new Keyframe(0.0f, AnimationPose.neutral().head(rad(-18), rad(12), rad(8)).body(rad(-16), rad(10), rad(6)).rightArm(rad(22), 0, rad(28)).leftArm(rad(18), 0, rad(-28))),
                new Keyframe(1.0f, AnimationPose.neutral())
        );

        reg("victory_pose", false,
                new Keyframe(0.0f, AnimationPose.neutral().head(rad(-6), rad(-12), 0).body(rad(-4), rad(-14), 0).rightArm(rad(-135), rad(-18), rad(16)).leftArm(rad(-18), rad(18), rad(-32))),
                new Keyframe(0.6f, AnimationPose.neutral().head(rad(-10), rad(-16), 0).body(rad(-8), rad(-18), 0).rightArm(rad(-152), rad(-14), rad(22)).leftArm(rad(-22), rad(22), rad(-38))),
                new Keyframe(1.0f, AnimationPose.neutral().body(rad(-4), rad(-10), 0).rightArm(rad(-65), rad(-10), rad(12)))
        );
    }

    public static AnimationClip get(String id) {
        return CLIPS.get(id);
    }
}
