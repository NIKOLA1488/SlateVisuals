package dev.slate.visuals.gui;

import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.ModuleManager;
import dev.slate.visuals.core.config.ConfigManager;
import dev.slate.visuals.core.setting.BoolSetting;
import dev.slate.visuals.core.setting.ModeSetting;
import dev.slate.visuals.core.setting.Setting;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * HappyVisual-inspired menu for Slate Visuals 0.2.0 (Minecraft 1.21.11 Mojang mappings):
 * - Category tabs (All / World / Combat / HUD / UI)
 * - Live search typing + Tab to expand first match
 * - LMB: toggle, RMB: inline settings drawer, MMB: hotkey bind
 * - Scroll wheel: scroll modules list, Ctrl+Scroll: scale GUI
 * - Bottom-right chip: cycle 6 themes (Cyan, Graphite, Moss, Violet, Crimson, Warm)
 */
public final class SlateScreen extends Screen {
    private static final int PANEL_W = 336;
    private static final int PANEL_H = 310;

    private final ModuleManager modules;
    private final ConfigManager config;

    private String search = "";
    private Category activeCategory = null;
    private int scrollOffset = 0;
    private Module expandedModule = null;
    private Module bindingModule = null;
    private SliderSetting draggingSlider = null;
    private int dragSliderX = 0;
    private int dragSliderW = 72;

    public SlateScreen(ModuleManager modules, ConfigManager config) {
        super(Component.literal("Slate Visuals"));
        this.modules = modules;
        this.config = config;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<Module> filtered() {
        String q = search.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules.getAll()) {
            if (activeCategory != null && m.getCategory() != activeCategory) continue;
            if (!q.isEmpty()
                    && !m.getName().toLowerCase(Locale.ROOT).contains(q)
                    && !m.getDescription().toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            out.add(m);
        }
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Palette.Theme t = config.getTheme();
        float scale = config.getGuiScale();

        g.fill(0, 0, this.width, this.height, 0x6008090C);

        g.pose().pushMatrix();
        float cx = this.width / 2.0f;
        float cy = this.height / 2.0f;
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.pose().translate(-cx, -cy);

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        g.fill(px, py, px + PANEL_W, py + PANEL_H, t.bg);
        g.renderOutline(px, py, PANEL_W, PANEL_H, t.border);
        g.fill(px, py, px + PANEL_W, py + 2, t.accent);

        g.drawString(this.font, "SLATE VISUALS", px + 12, py + 11, t.text, false);
        String hint = search.isEmpty() ? "Type to search · Tab opts" : search;
        int hintColor = search.isEmpty() ? t.muted : t.accent;
        g.drawString(this.font, hint, px + PANEL_W - 12 - this.font.width(hint), py + 11, hintColor, false);
        g.fill(px, py + 27, px + PANEL_W, py + 28, t.border);

        int tabX = px + 10;
        int tabY = py + 33;
        tabX = drawTab(g, tabX, tabY, "All", activeCategory == null, t, mouseX, mouseY, cx, cy, scale);
        for (Category cat : Category.values()) {
            tabX = drawTab(g, tabX, tabY, cat.label, activeCategory == cat, t, mouseX, mouseY, cx, cy, scale);
        }
        g.fill(px, py + 53, px + PANEL_W, py + 54, t.border);

        int listTop = py + 59;
        int listBottom = py + PANEL_H - 28;
        int contentH = computeContentHeight();
        int visibleH = listBottom - listTop;
        int maxScroll = Math.max(0, contentH - visibleH);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
        if (scrollOffset < 0) scrollOffset = 0;

        int y = listTop - scrollOffset;
        for (Module m : filtered()) {
            int cardH = 30;
            if (y + cardH >= listTop && y <= listBottom) {
                boolean hovered = isInside(mouseX, mouseY, px + 10, Math.max(y, listTop), PANEL_W - 20, cardH, cx, cy, scale);
                int cardBg = m.isEnabled() ? t.card : (hovered ? t.card : 0x7012141A);

                g.fill(px + 10, Math.max(y, listTop), px + PANEL_W - 10, Math.min(y + cardH, listBottom), cardBg);
                if (y >= listTop && y + cardH <= listBottom) {
                    g.renderOutline(px + 10, y, PANEL_W - 20, cardH, m.isEnabled() ? t.accent : t.border);
                    if (m.isEnabled()) {
                        g.fill(px + 10, y + 6, px + 12, y + cardH - 6, t.accent);
                    }
                    g.drawString(this.font, m.getName(), px + 19, y + 6, m.isEnabled() ? t.text : t.muted, false);
                    String desc = m.getDescription();
                    if (desc.length() > 38) desc = desc.substring(0, 37) + "…";
                    g.drawString(this.font, desc, px + 19, y + 17, t.muted, false);

                    String rightLabel = (bindingModule == m) ? "[...]"
                            : (m.getKeyBind() != -1 ? "[" + GLFW.glfwGetKeyName(m.getKeyBind(), 0) + "]" : (m.isEnabled() ? "ON" : "OFF"));
                    if (rightLabel != null) {
                        int rw = this.font.width(rightLabel);
                        g.drawString(this.font, rightLabel, px + PANEL_W - 18 - rw, y + 11,
                                (bindingModule == m || m.isEnabled()) ? t.accent : t.muted, false);
                    }
                }
            }
            y += cardH + 4;

            if (expandedModule == m) {
                for (Setting<?> s : m.getSettings()) {
                    int rowH = 19;
                    if (y >= listTop && y + rowH <= listBottom) {
                        g.fill(px + 18, y, px + PANEL_W - 10, y + rowH, 0xCC101217);
                        g.renderOutline(px + 18, y, PANEL_W - 28, rowH, t.border);
                        g.drawString(this.font, s.getName(), px + 24, y + 5, t.muted, false);

                        if (s instanceof BoolSetting b) {
                            String val = b.get() ? "ON" : "OFF";
                            g.drawString(this.font, val, px + PANEL_W - 18 - this.font.width(val), y + 5, b.get() ? t.accent : t.muted, false);
                        } else if (s instanceof ModeSetting md) {
                            String val = md.get();
                            g.drawString(this.font, val, px + PANEL_W - 18 - this.font.width(val), y + 5, t.text, false);
                        } else if (s instanceof SliderSetting sl) {
                            String val = String.format(Locale.ROOT, sl.step >= 1f ? "%.0f" : "%.2f", sl.get());
                            int vw = this.font.width(val);
                            g.drawString(this.font, val, px + PANEL_W - 18 - vw, y + 5, t.text, false);

                            int barW = 72;
                            int barX = px + PANEL_W - 24 - vw - barW;
                            int barY = y + 9;
                            float frac = (sl.get() - sl.min) / Math.max(0.0001f, sl.max - sl.min);
                            g.fill(barX, barY, barX + barW, barY + 2, t.border);
                            g.fill(barX, barY, barX + Math.round(barW * frac), barY + 2, t.accent);
                        }
                    }
                    y += rowH + 2;
                }
                y += 4;
            }
        }

        g.fill(px, py + PANEL_H - 26, px + PANEL_W, py + PANEL_H - 25, t.border);
        g.drawString(this.font, "LMB toggle · RMB opts · MMB bind · Scroll", px + 10, py + PANEL_H - 17, t.muted, false);

        String themeTxt = "Theme: " + t.label;
        int tw = this.font.width(themeTxt) + 12;
        int tx = px + PANEL_W - tw - 10;
        int ty = py + PANEL_H - 20;
        g.fill(tx, ty, tx + tw, ty + 14, t.card);
        g.renderOutline(tx, ty, tw, 14, t.accent);
        g.drawString(this.font, themeTxt, tx + 6, ty + 3, t.text, false);

        g.pose().popMatrix();
    }

    private int drawTab(GuiGraphics g, int x, int y, String label, boolean active, Palette.Theme t, int mx, int my, float cx, float cy, float scale) {
        int w = this.font.width(label) + 14;
        boolean hovered = isInside(mx, my, x, y, w, 15, cx, cy, scale);
        g.fill(x, y, x + w, y + 15, active ? t.accent : (hovered ? t.card : 0x5512141A));
        g.renderOutline(x, y, w, 15, active ? t.accent : t.border);
        g.drawString(this.font, label, x + 7, y + 4, active ? 0xFF0A0D12 : t.text, false);
        return x + w + 5;
    }

    private int computeContentHeight() {
        int h = 0;
        for (Module m : filtered()) {
            h += 34;
            if (expandedModule == m) {
                h += m.getSettings().size() * 21 + 4;
            }
        }
        return h;
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h, float cx, float cy, float scale) {
        double smx = (mx - cx) / scale + cx;
        double smy = (my - cy) / scale + cy;
        return smx >= x && smx <= x + w && smy >= y && smy <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        float scale = config.getGuiScale();
        float cx = this.width / 2.0f;
        float cy = this.height / 2.0f;
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        int tabX = px + 10;
        int tabY = py + 33;
        int allW = this.font.width("All") + 14;
        if (isInside(mx, my, tabX, tabY, allW, 15, cx, cy, scale)) {
            activeCategory = null;
            scrollOffset = 0;
            return true;
        }
        tabX += allW + 5;
        for (Category cat : Category.values()) {
            int cw = this.font.width(cat.label) + 14;
            if (isInside(mx, my, tabX, tabY, cw, 15, cx, cy, scale)) {
                activeCategory = cat;
                scrollOffset = 0;
                return true;
            }
            tabX += cw + 5;
        }

        Palette.Theme t = config.getTheme();
        String themeTxt = "Theme: " + t.label;
        int tw = this.font.width(themeTxt) + 12;
        int tx = px + PANEL_W - tw - 10;
        int ty = py + PANEL_H - 20;
        if (isInside(mx, my, tx, ty, tw, 14, cx, cy, scale)) {
            Palette.Theme[] all = Palette.Theme.values();
            config.setTheme(all[(t.ordinal() + 1) % all.length]);
            config.save();
            return true;
        }

        int listTop = py + 59;
        int listBottom = py + PANEL_H - 28;
        int y = listTop - scrollOffset;
        for (Module m : filtered()) {
            int cardH = 30;
            if (y >= listTop && y + cardH <= listBottom && isInside(mx, my, px + 10, y, PANEL_W - 20, cardH, cx, cy, scale)) {
                if (button == 0) {
                    m.toggle();
                    modules.rebuildActiveCache();
                    config.save();
                } else if (button == 1) {
                    expandedModule = (expandedModule == m) ? null : m;
                } else if (button == 2) {
                    bindingModule = (bindingModule == m) ? null : m;
                }
                return true;
            }
            y += cardH + 4;

            if (expandedModule == m) {
                for (Setting<?> s : m.getSettings()) {
                    int rowH = 19;
                    if (y >= listTop && y + rowH <= listBottom && isInside(mx, my, px + 18, y, PANEL_W - 28, rowH, cx, cy, scale)) {
                        if (s instanceof BoolSetting b) {
                            b.toggle();
                            config.save();
                        } else if (s instanceof ModeSetting md) {
                            md.cycle(button == 1 ? -1 : 1);
                            config.save();
                        } else if (s instanceof SliderSetting sl) {
                            String val = String.format(Locale.ROOT, sl.step >= 1f ? "%.0f" : "%.2f", sl.get());
                            int vw = this.font.width(val);
                            int barW = 72;
                            int barX = px + PANEL_W - 24 - vw - barW;
                            draggingSlider = sl;
                            dragSliderX = barX;
                            dragSliderW = barW;
                            updateSlider(mx, cx, scale);
                        }
                        return true;
                    }
                    y += rowH + 2;
                }
                y += 4;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingSlider != null) {
            updateSlider(event.x(), this.width / 2.0f, config.getGuiScale());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlider != null) {
            draggingSlider = null;
            config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    private void updateSlider(double mx, float cx, float scale) {
        double smx = (mx - cx) / scale + cx;
        float frac = (float) ((smx - dragSliderX) / dragSliderW);
        frac = Math.max(0.0f, Math.min(1.0f, frac));
        draggingSlider.set(draggingSlider.min + frac * (draggingSlider.max - draggingSlider.min));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (this.minecraft != null && this.minecraft.hasControlDown()) {
            config.setGuiScale(config.getGuiScale() + (float) sy * 0.08f);
            config.save();
            return true;
        }
        scrollOffset -= (int) (sy * 20);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingModule.setKeyBind(-1);
            } else {
                bindingModule.setKeyBind(keyCode);
            }
            bindingModule = null;
            config.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scrollOffset = 0;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB && !search.isEmpty()) {
            List<Module> list = filtered();
            if (!list.isEmpty()) {
                expandedModule = list.get(0);
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int codePoint = event.codepoint();
        if (bindingModule == null && codePoint >= 32 && search.length() < 24) {
            search += (char) codePoint;
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }
}
