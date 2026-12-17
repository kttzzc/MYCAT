package com.mycat.mycat.client.animation;

import net.minecraft.util.Mth;

/**
 * Lightweight native keyframe animation engine with smoothstep (cubic Hermite) interpolation.
 * Evaluates 3D rotation keyframes (xRot, yRot, zRot in radians) along normalized time t in [0, 1].
 */
public final class KeyframeTrack {
    public record Keyframe(float time, float x, float y, float z) {}
    public record Sample(float x, float y, float z) {}

    private final Keyframe[] frames;

    public KeyframeTrack(Keyframe... frames) {
        this.frames = frames;
    }

    public static Keyframe kf(float time, float x, float y, float z) {
        return new Keyframe(time, x, y, z);
    }

    public Sample sample(float t) {
        if (frames.length == 0) {
            return new Sample(0.0F, 0.0F, 0.0F);
        }
        float clamped = Mth.clamp(t, 0.0F, 1.0F);
        if (clamped <= frames[0].time()) {
            Keyframe f = frames[0];
            return new Sample(f.x(), f.y(), f.z());
        }
        Keyframe last = frames[frames.length - 1];
        if (clamped >= last.time()) {
            return new Sample(last.x(), last.y(), last.z());
        }
        for (int i = 0; i < frames.length - 1; i++) {
            Keyframe a = frames[i];
            Keyframe b = frames[i + 1];
            if (clamped >= a.time() && clamped <= b.time()) {
                float span = Math.max(0.0001F, b.time() - a.time());
                float raw = (clamped - a.time()) / span;
                // Cubic smoothstep easing: 3u^2 - 2u^3
                float u = raw * raw * (3.0F - 2.0F * raw);
                return new Sample(
                        Mth.lerp(u, a.x(), b.x()),
                        Mth.lerp(u, a.y(), b.y()),
                        Mth.lerp(u, a.z(), b.z())
                );
            }
        }
        return new Sample(last.x(), last.y(), last.z());
    }
}
