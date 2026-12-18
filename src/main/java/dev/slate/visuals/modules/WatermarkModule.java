package dev.slate.visuals.modules;

import dev.slate.visuals.SlateVisualsClient;
import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.BoolSetting;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.AnimUtil;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class WatermarkModule extends Module {
    private final SliderSetting posX = add(new SliderSetting("x", "X Offset", 10f, 0f, 600f, 1f));
    private final SliderSetting posY = add(new SliderSetting("y", "Y Offset", 10f, 0f, 400f, 1f));
    private final BoolSetting showFps = add(new BoolSetting("fps", "Show FPS", true));
    private final BoolSetting showUser = add(new BoolSetting("user", "Show Nick", true));

    public WatermarkModule() {
        super("watermark", "Watermark", "Floating Slate island with FPS and username", Category.HUD, true);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int x = Math.round(posX.get());
        int y = Math.round(posY.get());

        StringBuilder sb = new StringBuilder(48);
        sb.append("SLATE");
        if (showUser.get()) {
            sb.append("  |  ").append(mc.player.getName().getString());
        }
        if (showFps.get()) {
            sb.append("  |  ").append(mc.getFps()).append(" FPS");
        }
        String text = sb.toString();

        int tw = mc.font.width(text);
        int w = tw + 18;
        int h = 19;

        g.fill(x, y, x + w, y + h, AnimUtil.withAlpha(theme.bg, 0.90f));
        g.renderOutline(x, y, w, h, theme.border);
        g.fill(x, y, x + 2, y + h, theme.accent);
        g.drawString(mc.font, text, x + 9, y + 6, theme.text, false);
    }
}
