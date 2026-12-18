package dev.slate.visuals.core;

import dev.slate.visuals.modules.HitParticlesModule;
import dev.slate.visuals.modules.JumpCirclesModule;
import dev.slate.visuals.modules.SwingAnimationModule;
import dev.slate.visuals.modules.TargetHudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final List<Module> activeCache = new ArrayList<>();

    public ModuleManager() {
        register(new TargetHudModule());
        register(new HitParticlesModule());
        register(new JumpCirclesModule());
        register(new SwingAnimationModule());
    }

    public void register(Module module) {
        modules.add(module);
        rebuildActiveCache();
    }

    public void rebuildActiveCache() {
        activeCache.clear();
        for (int i = 0, n = modules.size(); i < n; i++) {
            Module m = modules.get(i);
            if (m.isEnabled()) activeCache.add(m);
        }
    }

    public void onClientTick(Minecraft client) {
        for (int i = 0, n = modules.size(); i < n; i++) {
            Module m = modules.get(i);
            if (m.isEnabled()) m.onTick(client);
        }
    }

    public void onHudRender(GuiGraphics graphics, float dt) {
        // Indexed loop avoids Iterator allocations every frame
        for (int i = 0, n = modules.size(); i < n; i++) {
            Module m = modules.get(i);
            if (m.isEnabled()) m.onHudRender(graphics, dt);
        }
    }

    public List<Module> getAll() {
        return modules;
    }

    public Module byId(String id) {
        for (int i = 0, n = modules.size(); i < n; i++) {
            Module m = modules.get(i);
            if (m.getId().equals(id)) return m;
        }
        return null;
    }
}
