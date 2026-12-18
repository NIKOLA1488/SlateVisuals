package dev.slate.visuals.modules;

import dev.slate.visuals.SlateVisualsClient;
import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.AnimUtil;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class TargetHudModule extends Module {
    private final SliderSetting posX = add(new SliderSetting("x", "X Offset", 14f, 0f, 600f, 1f));
    private final SliderSetting posY = add(new SliderSetting("y", "Y Offset", 14f, 0f, 400f, 1f));

    private float smoothHp = 20.0f;
    private float alpha = 0.0f;
    private String lastName = "";
    private float lastMaxHp = 20.0f;

    public TargetHudModule() {
        super("target_hud", "Target HUD", "Compact readout for the entity under crosshair", Category.HUD, true);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        LivingEntity target = null;
        if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le) {
            target = le;
        }

        if (target != null) {
            lastName = target.getName().getString();
            lastMaxHp = Math.max(1.0f, target.getMaxHealth());
            smoothHp = AnimUtil.damp(smoothHp, target.getHealth(), 14.0f, dt);
            alpha = AnimUtil.damp(alpha, 1.0f, 16.0f, dt);
        } else {
            alpha = AnimUtil.damp(alpha, 0.0f, 10.0f, dt);
        }

        if (alpha < 0.02f || lastName.isEmpty()) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int x = Math.round(posX.get());
        int y = Math.round(posY.get());
        int w = 136;
        int h = 34;

        // Single clean surface + 1px border (no heavy blur spam)
        int bg = AnimUtil.withAlpha(theme.bg, alpha * 0.90f);
        int border = AnimUtil.withAlpha(theme.border, alpha);
        int text = AnimUtil.withAlpha(theme.text, alpha);
        int accent = AnimUtil.withAlpha(theme.accent, alpha);
        int track = AnimUtil.withAlpha(theme.border, alpha * 0.7f);

        g.fill(x, y, x + w, y + h, bg);
        g.renderOutline(x, y, w, h, border);

        String name = lastName.length() > 14 ? lastName.substring(0, 13) + "…" : lastName;
        g.drawString(mc.font, name, x + 8, y + 7, text, false);

        String hpText = String.format("%.1f", Math.max(0.0f, smoothHp));
        int hpW = mc.font.width(hpText);
        g.drawString(mc.font, hpText, x + w - 8 - hpW, y + 7, AnimUtil.withAlpha(theme.muted, alpha), false);

        float ratio = Math.max(0.0f, Math.min(1.0f, smoothHp / lastMaxHp));
        int barX = x + 8;
        int barY = y + h - 10;
        int barW = w - 16;
        g.fill(barX, barY, barX + barW, barY + 3, track);
        g.fill(barX, barY, barX + Math.round(barW * ratio), barY + 3, accent);
    }
}
