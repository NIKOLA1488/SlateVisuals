package dev.slate.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import dev.slate.visuals.core.ModuleManager;
import dev.slate.visuals.core.config.ConfigManager;
import dev.slate.visuals.gui.SlateScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class SlateVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "slatevisuals";

    private static KeyMapping openGuiKey;
    private static ModuleManager moduleManager;
    private static ConfigManager configManager;

    @Override
    public void onInitializeClient() {
        moduleManager = new ModuleManager();
        configManager = new ConfigManager(moduleManager);
        configManager.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.slatevisuals.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.consumeClick()) {
                client.setScreen(new SlateScreen(moduleManager, configManager));
            }

            moduleManager.onClientTick(client);
        });

        HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {
            float dt = Math.min(deltaTracker.getGameTimeDeltaPartialTick(false) * 0.05f, 0.05f);
            moduleManager.onHudRender(guiGraphics, dt);
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> configManager.save());
    }

    public static ModuleManager modules() {
        return moduleManager;
    }

    public static ConfigManager config() {
        return configManager;
    }
}
