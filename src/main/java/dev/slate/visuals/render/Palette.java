package dev.slate.visuals.render;

/**
 * Curated dark palettes matching Slate Launcher v8 (default: Cyan).
 */
public final class Palette {
    private Palette() {}

    public enum Theme {
        CYAN("Cyan",
                0xEB0F1115, // window bg
                0xF2171A21, // card bg
                0xFF262C38, // border 1px
                0xFFF2F5F9, // text primary
                0xFF8E98A8, // text muted
                0xFF38BDF8  // cyan accent matching Slate icon
        ),
        GRAPHITE("Graphite",
                0xEB141518,
                0xF21B1D22,
                0xFF282B33,
                0xFFF2F3F5,
                0xFF9BA1AE,
                0xFF7FA6FF
        ),
        MOSS("Moss",
                0xEB131614,
                0xF21A1F1C,
                0xFF27302B,
                0xFFEDF2EE,
                0xFF8FA095,
                0xFF34D399
        ),
        VIOLET("Violet",
                0xEB131218,
                0xF21B1923,
                0xFF2D293A,
                0xFFF3F1F8,
                0xFF9B95AD,
                0xFFA78BFA
        ),
        CRIMSON("Crimson",
                0xEB171214,
                0xF221191D,
                0xFF362830,
                0xFFF7F0F2,
                0xFFA8929A,
                0xFFFB7185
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
