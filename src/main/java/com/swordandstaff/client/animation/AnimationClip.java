package com.swordandstaff.client.animation;

import java.util.List;

public record AnimationClip(String id, boolean looping, List<Keyframe> keyframes) {
    public AnimationPose sample(float normalizedTime) {
        if (keyframes.isEmpty()) return AnimationPose.neutral();
        float t = looping ? (normalizedTime % 1.0f) : Math.max(0f, Math.min(1f, normalizedTime));
        Keyframe prev = keyframes.getFirst();
        Keyframe next = keyframes.getLast();

        for (int i = 0; i < keyframes.size() - 1; i++) {
            Keyframe a = keyframes.get(i);
            Keyframe b = keyframes.get(i + 1);
            if (t >= a.timeNormalized() && t <= b.timeNormalized()) {
                prev = a;
                next = b;
                break;
            }
        }

        float span = next.timeNormalized() - prev.timeNormalized();
        float localT = span <= 0.0001f ? 0f : (t - prev.timeNormalized()) / span;
        // Smooth cubic ease-in-out for anime combat fluidity
        float eased = localT * localT * (3f - 2f * localT);
        return AnimationPose.lerp(prev.pose(), next.pose(), eased);
    }
}
