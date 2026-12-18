package dev.slate.visuals.render;

/**
 * Restrained palettes designed to avoid generic neon-purple/cyan gradients.
 * Subtle graphite/paper surfaces with a single calm accent color.
 */
public final class Palette {
    private Palette() {}

    public enum Theme {
        GRAPHITE("Graphite",
                0xEB141518, // window bg
                0xF21B1D22, // card bg
                0xFF282B33, // border 1px
                0xFFF2F3F5, // text primary
                0xFF9BA1AE, // text muted
                0xFF7FA6FF  // calm slate-blue accent
        ),
        MOSS("Moss",
                0xEB131614,
                0xF21A1F1C,
                0xFF27302B,
                0xFFEDF2EE,
                0xFF8FA095,
                0xFF86B89A
        ),
        WARM("Warm",
                0xEB171514,
                0xF2201C1A,
                0xFF312A26,
                0xFFF4EFEA,
                0xFFA89B90,
                0xFFD49A74
        );

        public final String label;
        public final int bg;
        public final int card;
        public final int border;
        public final int text;
        public final int muted;
        public final int accent;

        Theme(String label, int bg, int card, int border, int text, int muted, int accent) {
            this.label = label;
            this.bg = bg;
            this.card = card;
            this.border = border;
            this.text = text;
            this.muted = muted;
            this.accent = accent;
        }
    }
}
