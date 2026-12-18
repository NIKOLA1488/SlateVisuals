package dev.slate.visuals.core;

public enum Category {
    WORLD("World"),
    COMBAT("Combat"),
    HUD("HUD"),
    INTERFACE("UI");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
