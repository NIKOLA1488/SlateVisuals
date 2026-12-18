package dev.slate.visuals.modules;

import dev.slate.visuals.SlateVisualsClient;
import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.BoolSetting;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class CrosshairModule extends Module {
    private final SliderSetting length = add(new SliderSetting("length", "Length", 5f, 2f, 14f, 1f));
    private final SliderSetting gap = add(new SliderSetting("gap", "Gap", 3f, 0f, 10f, 1f));
    private final SliderSetting thickness = add(new SliderSetting("thick", "Thickness", 1f, 1f, 3f, 1f));
    private final BoolSetting dot = add(new BoolSetting("dot", "Center Dot", true));

    public CrosshairModule() {
        super("crosshair", "Crosshair", "Minimal custom PvP crosshair using your active theme", Category.COMBAT, false);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int len = Math.round(length.get());
        int gp = Math.round(gap.get());
        int th = Math.round(thickness.get());
        int half = th / 2;
        int c = theme.accent;

        // Top, bottom, left, right
        g.fill(cx - half, cy - gp - len, cx - half + th, cy - gp, c);
        g.fill(cx - half, cy + gp + 1, cx - half + th, cy + gp + 1 + len, c);
        g.fill(cx - gp - len, cy - half, cx - gp, cy - half + th, c);
        g.fill(cx + gp + 1, cy - half, cx + gp + 1 + len, cy - half + th, c);

        if (dot.get()) {
            g.fill(cx - half, cy - half, cx - half + th, cy - half + th, theme.text);
        }
    }
}
