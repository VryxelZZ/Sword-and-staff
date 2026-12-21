package com.swordandstaff.client.animation;

public class AnimationPose {
    public float headPitch, headYaw, headRoll;
    public float bodyPitch, bodyYaw, bodyRoll;
    public float rightArmPitch, rightArmYaw, rightArmRoll;
    public float leftArmPitch, leftArmYaw, leftArmRoll;
    public float rightLegPitch, leftLegPitch;
    public float weaponPitch, weaponYaw, weaponRoll;

    public static AnimationPose neutral() {
        return new AnimationPose();
    }

    public AnimationPose head(float p, float y, float r) { headPitch = p; headYaw = y; headRoll = r; return this; }
    public AnimationPose body(float p, float y, float r) { bodyPitch = p; bodyYaw = y; bodyRoll = r; return this; }
    public AnimationPose rightArm(float p, float y, float r) { rightArmPitch = p; rightArmYaw = y; rightArmRoll = r; return this; }
    public AnimationPose leftArm(float p, float y, float r) { leftArmPitch = p; leftArmYaw = y; leftArmRoll = r; return this; }
    public AnimationPose legs(float r, float l) { rightLegPitch = r; leftLegPitch = l; return this; }
    public AnimationPose weapon(float p, float y, float r) { weaponPitch = p; weaponYaw = y; weaponRoll = r; return this; }

    public static AnimationPose lerp(AnimationPose a, AnimationPose b, float t) {
        AnimationPose out = new AnimationPose();
        out.headPitch = l(a.headPitch, b.headPitch, t);
        out.headYaw = l(a.headYaw, b.headYaw, t);
        out.headRoll = l(a.headRoll, b.headRoll, t);
        out.bodyPitch = l(a.bodyPitch, b.bodyPitch, t);
        out.bodyYaw = l(a.bodyYaw, b.bodyYaw, t);
        out.bodyRoll = l(a.bodyRoll, b.bodyRoll, t);
        out.rightArmPitch = l(a.rightArmPitch, b.rightArmPitch, t);
        out.rightArmYaw = l(a.rightArmYaw, b.rightArmYaw, t);
        out.rightArmRoll = l(a.rightArmRoll, b.rightArmRoll, t);
        out.leftArmPitch = l(a.leftArmPitch, b.leftArmPitch, t);
        out.leftArmYaw = l(a.leftArmYaw, b.leftArmYaw, t);
        out.leftArmRoll = l(a.leftArmRoll, b.leftArmRoll, t);
        out.rightLegPitch = l(a.rightLegPitch, b.rightLegPitch, t);
        out.leftLegPitch = l(a.leftLegPitch, b.leftLegPitch, t);
        out.weaponPitch = l(a.weaponPitch, b.weaponPitch, t);
        out.weaponYaw = l(a.weaponYaw, b.weaponYaw, t);
        out.weaponRoll = l(a.weaponRoll, b.weaponRoll, t);
        return out;
    }

    private static float l(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
