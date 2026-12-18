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

public final class KeystrokesModule extends Module {
    private final SliderSetting posX = add(new SliderSetting("x", "X Offset", 10f, 0f, 600f, 1f));
    private final SliderSetting posY = add(new SliderSetting("y", "Y Offset", 40f, 0f, 400f, 1f));
    private final BoolSetting showMouse = add(new BoolSetting("mouse", "Show LMB/RMB", true));
    private final BoolSetting showSpace = add(new BoolSetting("space", "Show Space", true));

    private float aW, aA, aS, aD, aSpace, aLmb, aRmb;

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", "Smooth animated WASD, Space, and mouse keys HUD", Category.HUD, false);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int x = Math.round(posX.get());
        int y = Math.round(posY.get());
        int s = 22;
        int gap = 3;

        aW = AnimUtil.damp(aW, mc.options.keyUp.isDown() ? 1f : 0f, 18f, dt);
        aA = AnimUtil.damp(aA, mc.options.keyLeft.isDown() ? 1f : 0f, 18f, dt);
        aS = AnimUtil.damp(aS, mc.options.keyDown.isDown() ? 1f : 0f, 18f, dt);
        aD = AnimUtil.damp(aD, mc.options.keyRight.isDown() ? 1f : 0f, 18f, dt);
        aSpace = AnimUtil.damp(aSpace, mc.options.keyJump.isDown() ? 1f : 0f, 18f, dt);
        aLmb = AnimUtil.damp(aLmb, mc.options.keyAttack.isDown() ? 1f : 0f, 20f, dt);
        aRmb = AnimUtil.damp(aRmb, mc.options.keyUse.isDown() ? 1f : 0f, 20f, dt);

        drawKey(g, mc, theme, x + s + gap, y, s, s, "W", aW);
        drawKey(g, mc, theme, x, y + s + gap, s, s, "A", aA);
        drawKey(g, mc, theme, x + s + gap, y + s + gap, s, s, "S", aS);
        drawKey(g, mc, theme, x + (s + gap) * 2, y + s + gap, s, s, "D", aD);

        int curY = y + (s + gap) * 2;
        int fullW = s * 3 + gap * 2;
        if (showMouse.get()) {
            int halfW = (fullW - gap) / 2;
            drawKey(g, mc, theme, x, curY, halfW, 18, "LMB", aLmb);
            drawKey(g, mc, theme, x + halfW + gap, curY, fullW - halfW - gap, 18, "RMB", aRmb);
            curY += 18 + gap;
        }
        if (showSpace.get()) {
            drawKey(g, mc, theme, x, curY, fullW, 14, "___", aSpace);
        }
    }

    private static void drawKey(GuiGraphics g, Minecraft mc, Palette.Theme theme, int x, int y, int w, int h, String label, float active) {
        g.fill(x, y, x + w, y + h, AnimUtil.withAlpha(theme.bg, 0.85f));
        if (active > 0.02f) {
            g.fill(x, y, x + w, y + h, AnimUtil.withAlpha(theme.accent, active * 0.45f));
        }
        g.renderOutline(x, y, w, h, active > 0.3f ? theme.accent : theme.border);
        int tw = mc.font.width(label);
        g.drawString(mc.font, label, x + (w - tw) / 2, y + (h - 8) / 2, theme.text, false);
    }
}
