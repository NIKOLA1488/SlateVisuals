package dev.slate.visuals.modules;

import dev.slate.visuals.SlateVisualsClient;
import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.AnimUtil;
import dev.slate.visuals.render.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHudModule extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };
    private static final String[] LABELS = { "H", "C", "L", "B" };

    private final SliderSetting posX = add(new SliderSetting("x", "X Offset", 10f, 0f, 600f, 1f));
    private final SliderSetting posY = add(new SliderSetting("y", "Y Offset", 156f, 0f, 400f, 1f));

    public ArmorHudModule() {
        super("armor_hud", "Armor HUD", "Clean durability readout for equipped armor slots", Category.HUD, false);
    }

    @Override
    public void onHudRender(GuiGraphics g, float dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Palette.Theme theme = SlateVisualsClient.config().getTheme();
        int x = Math.round(posX.get());
        int y = Math.round(posY.get());
        int w = 88;
        int rowH = 14;
        int rows = 0;

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            rows++;
        }
        if (rows == 0) return;

        int h = rows * rowH + 6;
        g.fill(x, y, x + w, y + h, AnimUtil.withAlpha(theme.bg, 0.88f));
        g.renderOutline(x, y, w, h, theme.border);

        int cy = y + 4;
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;

            int max = Math.max(1, stack.getMaxDamage());
            int rem = Math.max(0, max - stack.getDamageValue());
            float pct = (float) rem / max;

            g.drawString(mc.font, LABELS[i], x + 6, cy + 2, theme.muted, false);
            int barX = x + 18;
            int barW = 42;
            g.fill(barX, cy + 5, barX + barW, cy + 7, theme.border);
            g.fill(barX, cy + 5, barX + Math.round(barW * pct), cy + 7, pct < 0.25f ? 0xFFFB7185 : theme.accent);

            String pctStr = Math.round(pct * 100f) + "%";
            g.drawString(mc.font, pctStr, x + 64, cy + 2, theme.text, false);
            cy += rowH;
        }
    }
}
