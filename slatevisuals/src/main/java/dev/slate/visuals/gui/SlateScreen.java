package dev.slate.visuals.gui;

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
 * HappyVisual-inspired ergonomics with a calmer, cleaner aesthetic:
 * - LMB: toggle module
 * - RMB: expand/collapse inline settings drawer
 * - MMB: bind/unbind hotkey
 * - Typing: live search (Tab opens settings for first match)
 * - Ctrl + Scroll: scale GUI smoothly
 * - Bottom-right chip: cycle calm theme preset
 */
public final class SlateScreen extends Screen {
    private final ModuleManager modules;
    private final ConfigManager config;

    private String search = "";
    private Module expandedModule = null;
    private Module bindingModule = null;
    private SliderSetting draggingSlider = null;
    private int dragSliderX = 0;
    private int dragSliderW = 100;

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
        if (search.isEmpty()) return modules.getAll();
        String q = search.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules.getAll()) {
            if (m.getName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getDescription().toLowerCase(Locale.ROOT).contains(q)) {
                out.add(m);
            }
        }
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Palette.Theme t = config.getTheme();
        float scale = config.getGuiScale();

        // Subtle dark scrim instead of heavy fullscreen blur
        g.fill(0, 0, this.width, this.height, 0x5A0A0B0E);

        g.pose().pushMatrix();
        float cx = this.width / 2.0f;
        float cy = this.height / 2.0f;
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.pose().translate(-cx, -cy);

        int panelW = 300;
        int panelH = 260;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        g.fill(px, py, px + panelW, py + panelH, t.bg);
        g.renderOutline(px, py, panelW, panelH, t.border);

        // Header + search bar
        g.drawString(this.font, "SLATE", px + 12, py + 11, t.text, false);
        String hint = search.isEmpty() ? "Type to search · Tab settings" : search;
        int hintColor = search.isEmpty() ? t.muted : t.accent;
        int hintW = this.font.width(hint);
        g.drawString(this.font, hint, px + panelW - 12 - hintW, py + 11, hintColor, false);
        g.fill(px, py + 28, px + panelW, py + 29, t.border);

        // Modules list
        int y = py + 36;
        for (Module m : filtered()) {
            int cardH = 28;
            boolean hovered = isInside(mouseX, mouseY, px + 10, y, panelW - 20, cardH, cx, cy, scale);
            int cardBg = m.isEnabled() ? t.card : (hovered ? t.card : 0x60141518);

            g.fill(px + 10, y, px + panelW - 10, y + cardH, cardBg);
            g.renderOutline(px + 10, y, panelW - 20, cardH, m.isEnabled() ? t.accent : t.border);

            // Indicator dot (2px strip)
            if (m.isEnabled()) {
                g.fill(px + 10, y + 6, px + 12, y + cardH - 6, t.accent);
            }

            g.drawString(this.font, m.getName(), px + 19, y + 10, m.isEnabled() ? t.text : t.muted, false);

            String rightLabel = (bindingModule == m) ? "[...]"
                    : (m.getKeyBind() != -1 ? "[" + GLFW.glfwGetKeyName(m.getKeyBind(), 0) + "]" : m.getCategory().label);
            if (rightLabel != null) {
                int rw = this.font.width(rightLabel);
                g.drawString(this.font, rightLabel, px + panelW - 18 - rw, y + 10,
                        bindingModule == m ? t.accent : t.muted, false);
            }
            y += cardH + 4;

            if (expandedModule == m) {
                for (Setting<?> s : m.getSettings()) {
                    int rowH = 18;
                    g.fill(px + 18, y, px + panelW - 10, y + rowH, 0xCC111216);
                    g.drawString(this.font, s.getName(), px + 24, y + 5, t.muted, false);

                    if (s instanceof BoolSetting b) {
                        String val = b.get() ? "ON" : "OFF";
                        int vw = this.font.width(val);
                        g.drawString(this.font, val, px + panelW - 18 - vw, y + 5, b.get() ? t.accent : t.muted, false);
                    } else if (s instanceof ModeSetting md) {
                        String val = md.get();
                        int vw = this.font.width(val);
                        g.drawString(this.font, val, px + panelW - 18 - vw, y + 5, t.text, false);
                    } else if (s instanceof SliderSetting sl) {
                        int barW = 84;
                        int barX = px + panelW - 18 - barW;
                        int barY = y + 8;
                        float frac = (sl.get() - sl.min) / (sl.max - sl.min);
                        g.fill(barX, barY, barX + barW, barY + 2, t.border);
                        g.fill(barX, barY, barX + Math.round(barW * frac), barY + 2, t.accent);
                    }
                    y += rowH + 2;
                }
                y += 4;
            }
        }

        // Bottom-right theme switch
        String themeTxt = "Theme: " + t.label;
        int tw = this.font.width(themeTxt) + 12;
        int tx = px + panelW - tw - 10;
        int ty = py + panelH - 22;
        g.fill(tx, ty, tx + tw, ty + 14, t.card);
        g.renderOutline(tx, ty, tw, 14, t.border);
        g.drawString(this.font, themeTxt, tx + 6, ty + 3, t.muted, false);

        // Bottom-left quick legend
        g.drawString(this.font, "LMB toggle · RMB opts · MMB bind", px + 10, py + panelH - 19, t.muted, false);

        g.pose().popMatrix();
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
        int panelW = 300;
        int panelH = 260;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Theme cycle chip
        Palette.Theme t = config.getTheme();
        String themeTxt = "Theme: " + t.label;
        int tw = this.font.width(themeTxt) + 12;
        int tx = px + panelW - tw - 10;
        int ty = py + panelH - 22;
        if (isInside(mx, my, tx, ty, tw, 14, cx, cy, scale)) {
            Palette.Theme[] all = Palette.Theme.values();
            config.setTheme(all[(t.ordinal() + 1) % all.length]);
            config.save();
            return true;
        }

        int y = py + 36;
        for (Module m : filtered()) {
            int cardH = 28;
            if (isInside(mx, my, px + 10, y, panelW - 20, cardH, cx, cy, scale)) {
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
                    int rowH = 18;
                    if (isInside(mx, my, px + 18, y, panelW - 28, rowH, cx, cy, scale)) {
                        if (s instanceof BoolSetting b) {
                            b.toggle();
                            config.save();
                        } else if (s instanceof ModeSetting md) {
                            md.cycle(button == 1 ? -1 : 1);
                            config.save();
                        } else if (s instanceof SliderSetting sl) {
                            int barW = 84;
                            int barX = px + panelW - 18 - barW;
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
        return super.mouseScrolled(mx, my, sx, sy);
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
