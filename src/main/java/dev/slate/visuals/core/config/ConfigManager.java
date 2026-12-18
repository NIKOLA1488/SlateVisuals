package dev.slate.visuals.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.slate.visuals.core.Module;
import dev.slate.visuals.core.ModuleManager;
import dev.slate.visuals.core.setting.*;
import dev.slate.visuals.render.Palette;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final ModuleManager modules;
    private final Path file;

    private Palette.Theme theme = Palette.Theme.GRAPHITE;
    private float guiScale = 1.0f;

    public ConfigManager(ModuleManager modules) {
        this.modules = modules;
        this.file = FabricLoader.getInstance().getConfigDir().resolve("slatevisuals.json");
    }

    public Palette.Theme getTheme() { return theme; }
    public void setTheme(Palette.Theme theme) { this.theme = theme; }
    public float getGuiScale() { return guiScale; }
    public void setGuiScale(float scale) { this.guiScale = Math.max(0.75f, Math.min(1.5f, scale)); }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("theme", theme.name());
        root.addProperty("guiScale", guiScale);

        JsonObject modsObj = new JsonObject();
        for (Module m : modules.getAll()) {
            JsonObject mObj = new JsonObject();
            mObj.addProperty("enabled", m.isEnabled());
            mObj.addProperty("key", m.getKeyBind());

            JsonObject sObj = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                if (s instanceof BoolSetting b) sObj.addProperty(s.getId(), b.get());
                else if (s instanceof SliderSetting sl) sObj.addProperty(s.getId(), sl.get());
                else if (s instanceof ModeSetting md) sObj.addProperty(s.getId(), md.get());
                else if (s instanceof ColorSetting c) sObj.addProperty(s.getId(), c.get());
            }
            mObj.add("settings", sObj);
            modsObj.add(m.getId(), mObj);
        }
        root.add("modules", modsObj);

        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root));
        } catch (IOException ignored) {
        }
    }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if (root.has("theme")) {
                try {
                    theme = Palette.Theme.valueOf(root.get("theme").getAsString());
                } catch (IllegalArgumentException ignored) {}
            }
            if (root.has("guiScale")) {
                setGuiScale(root.get("guiScale").getAsFloat());
            }
            if (!root.has("modules")) return;

            JsonObject modsObj = root.getAsJsonObject("modules");
            for (Module m : modules.getAll()) {
                if (!modsObj.has(m.getId())) continue;
                JsonObject mObj = modsObj.getAsJsonObject(m.getId());
                if (mObj.has("enabled")) m.setEnabled(mObj.get("enabled").getAsBoolean());
                if (mObj.has("key")) m.setKeyBind(mObj.get("key").getAsInt());

                if (!mObj.has("settings")) continue;
                JsonObject sObj = mObj.getAsJsonObject("settings");
                for (Setting<?> s : m.getSettings()) {
                    if (!sObj.has(s.getId())) continue;
                    JsonElement el = sObj.get(s.getId());
                    if (s instanceof BoolSetting b) b.set(el.getAsBoolean());
                    else if (s instanceof SliderSetting sl) sl.set(el.getAsFloat());
                    else if (s instanceof ModeSetting md) md.set(el.getAsString());
                    else if (s instanceof ColorSetting c) c.set(el.getAsInt());
                }
            }
            modules.rebuildActiveCache();
        } catch (Exception ignored) {
        }
    }
}
