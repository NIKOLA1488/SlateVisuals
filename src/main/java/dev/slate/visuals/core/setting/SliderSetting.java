package dev.slate.visuals.core.setting;

public final class SliderSetting extends Setting<Float> {
    public final float min;
    public final float max;
    public final float step;

    public SliderSetting(String id, String name, float defaultValue, float min, float max, float step) {
        super(id, name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public void set(Float value) {
        float clamped = Math.max(min, Math.min(max, value));
        float snapped = Math.round(clamped / step) * step;
        super.set(Math.max(min, Math.min(max, snapped)));
    }
}
