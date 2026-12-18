package dev.slate.visuals.modules;

import dev.slate.visuals.SlateVisualsClient;
import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.render.AnimUtil;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public final class ArrayListModule extends Module {
    public ArrayListModule() {
        super("array_list", "ArrayList", "Compact list of enabled modules in the top-right corner", Category.INTERFACE, true);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        List<Module> all = SlateVisualsClient.modules().getAll();
        int screenW = g.guiWidth();
        int y = 8;

        for (int i = 0, n = all.size(); i < n; i++) {
            Module m = all.get(i);
            if (!m.isEnabled() || m == this) continue;

            String name = m.getName();
            int tw = mc.font.width(name);
            int x = screenW - tw - 12;

            g.fill(x - 3, y, screenW - 6, y + 12, AnimUtil.withAlpha(theme.bg, 0.78f));
            g.fill(screenW - 6, y, screenW - 4, y + 12, theme.accent);
            g.drawString(mc.font, name, x + 1, y + 2, theme.text, false);
            y += 13;
        }
    }
}
