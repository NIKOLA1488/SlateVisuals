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

public final class CoordinatesModule extends Module {
    private final SliderSetting posX = add(new SliderSetting("x", "X Offset", 10f, 0f, 600f, 1f));
    private final SliderSetting posY = add(new SliderSetting("y", "Y Offset", 130f, 0f, 400f, 1f));
    private final BoolSetting showDir = add(new BoolSetting("dir", "Show Facing", true));

    public CoordinatesModule() {
        super("coords", "Coordinates", "Compact XYZ coordinates and facing direction", Category.HUD, false);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int x = Math.round(posX.get());
        int y = Math.round(posY.get());

        int px = (int) Math.floor(mc.player.getX());
        int py = (int) Math.floor(mc.player.getY());
        int pz = (int) Math.floor(mc.player.getZ());

        String text = showDir.get()
                ? px + ", " + py + ", " + pz + "  [" + mc.player.getDirection().getName().toUpperCase() + "]"
                : px + ", " + py + ", " + pz;

        int w = mc.font.width(text) + 16;
        int h = 18;
        g.fill(x, y, x + w, y + h, AnimUtil.withAlpha(theme.bg, 0.88f));
        g.renderOutline(x, y, w, h, theme.border);
        g.fill(x, y, x + 2, y + h, theme.accent);
        g.drawString(mc.font, text, x + 8, y + 5, theme.text, false);
    }
}
