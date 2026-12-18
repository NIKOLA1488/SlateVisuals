package dev.slate.visuals.modules;

import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.ModeSetting;
import dev.slate.visuals.core.setting.SliderSetting;

public final class SwingAnimationModule extends Module {
    public final ModeSetting preset = add(new ModeSetting("preset", "Preset", "Smooth", "Smooth", "Slash", "Snap"));
    public final SliderSetting speed = add(new SliderSetting("speed", "Speed", 1.0f, 0.5f, 2.0f, 0.05f));
    public final SliderSetting power = add(new SliderSetting("power", "Intensity", 0.75f, 0.2f, 1.4f, 0.05f));

    public SwingAnimationModule() {
        super("swing_anim", "Swing", "Subtle first-person swing presets", Category.COMBAT, false);
    }
}
