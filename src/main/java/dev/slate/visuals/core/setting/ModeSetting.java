package dev.slate.visuals.core.setting;

public final class ModeSetting extends Setting<String> {
    public final String[] modes;

    public ModeSetting(String id, String name, String defaultMode, String... modes) {
        super(id, name, defaultMode);
        this.modes = modes;
    }

    public void cycle(int dir) {
        int idx = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(get())) {
                idx = i;
                break;
            }
        }
        int next = (idx + dir + modes.length) % modes.length;
        set(modes[next]);
    }
}
