package dev.slate.visuals.modules;

import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.ParticlePool;
import net.minecraft.client.Minecraft;

public final class JumpCirclesModule extends Module {
    public final SliderSetting radius = add(new SliderSetting("radius", "Radius", 1.15f, 0.5f, 2.2f, 0.05f));
    public final SliderSetting duration = add(new SliderSetting("duration", "Duration", 0.65f, 0.25f, 1.5f, 0.05f));

    // Reuse the same primitive pool for ring origins/ages
    public final ParticlePool rings = new ParticlePool(24);
    private boolean wasOnGround = true;

    public JumpCirclesModule() {
        super("jump_circles", "Jump Circles", "Clean radial ring when jumping off ground", Category.WORLD, true);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null) return;
        boolean onGround = client.player.onGround();
        if (wasOnGround && !onGround && client.player.getDeltaMovement().y > 0.05) {
            rings.spawn(
                    (float) client.player.getX(),
                    (float) client.player.getY() + 0.02f,
                    (float) client.player.getZ(),
                    0f, 0f, 0f,
                    duration.get(),
                    radius.get(),
                    0xFFFFFFFF
            );
        }
        wasOnGround = onGround;
        rings.step(0.05f, 0.0f, 1.0f);
    }

    @Override
    protected void onDisable() {
        rings.clear();
    }
}
