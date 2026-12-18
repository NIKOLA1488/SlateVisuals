package dev.slate.visuals.render;

public final class AnimUtil {
    private AnimUtil() {}

    /** Frame-rate independent exponential smoothing (no bounce, no jitter). */
    public static float damp(float current, float target, float speed, float dt) {
        float t = 1.0f - (float) Math.exp(-speed * dt);
        return current + (target - current) * t;
    }

    public static float easeOutCubic(float t) {
        float inv = 1.0f - Math.max(0.0f, Math.min(1.0f, t));
        return 1.0f - inv * inv * inv;
    }

    public static int withAlpha(int rgbOrArgb, float alpha01) {
        int a = Math.max(0, Math.min(255, (int) (alpha01 * 255.0f)));
        return (a << 24) | (rgbOrArgb & 0x00FFFFFF);
    }
}
