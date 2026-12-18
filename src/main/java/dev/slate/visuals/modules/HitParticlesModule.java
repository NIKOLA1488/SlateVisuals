package dev.slate.visuals.modules;

import dev.slate.visuals.core.Category;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.setting.ModeSetting;
import dev.slate.visuals.core.setting.SliderSetting;
import dev.slate.visuals.render.ParticlePool;
import net.minecraft.client.Minecraft;

public final class HitParticlesModule extends Module {
    public final SliderSetting count = add(new SliderSetting("count", "Count", 8f, 2f, 24f, 1f));
    public final SliderSetting life = add(new SliderSetting("life", "Lifetime", 0.55f, 0.2f, 1.4f, 0.05f));
    public final ModeSetting style = add(new ModeSetting("style", "Style", "Spark", "Spark", "Dot", "Cross"));

    // Fixed primitive pool: zero GC pressure during heavy PvP
    public final ParticlePool pool = new ParticlePool(256);

    public HitParticlesModule() {
        super("hit_particles", "Hit Particles", "Batched zero-allocation particles on hit", Category.COMBAT, true);
    }

    @Override
    public void onTick(Minecraft client) {
        pool.step(0.05f, 6.5f, 0.90f);
    }

    @Override
    protected void onDisable() {
        pool.clear();
    }
}
