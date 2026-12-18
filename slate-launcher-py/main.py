import threading
import tkinter as tk
from tkinter import filedialog, messagebox, ttk

from config import LauncherConfig, load_config, save_config
from launcher_core import launch_fabric
from mods_manager import add_mod, get_mods_dir, list_mods, open_mods_folder, toggle_mod

# Calm graphite palette matching Slate Visuals
BG = "#141518"
SURFACE = "#1B1D22"
SURFACE_HOVER = "#22252C"
BORDER = "#282B33"
TEXT = "#F2F3F5"
MUTED = "#9BA1AE"
ACCENT = "#7FA6FF"
ACCENT_HOVER = "#95B6FF"
ACCENT_TEXT = "#0E1014"


class SlateLauncher(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.cfg: LauncherConfig = load_config()
        self._launching = False
        self._active_tab = "play"

        self.title("Slate Launcher")
        self.geometry("760x460")
        self.minsize(680, 420)
        self.configure(bg=BG)

        self._setup_styles()
        self._build_layout()
        self._switch_tab("play")

    def _setup_styles(self) -> None:
        style = ttk.Style(self)
        try:
            style.theme_use("clam")
        except tk.TclError:
            pass

        style.configure(
            "Slate.Horizontal.TProgressbar",
            troughcolor=BORDER,
            background=ACCENT,
            bordercolor=BORDER,
            lightcolor=ACCENT,
            darkcolor=ACCENT,
            thickness=4,
        )
        style.configure(
            "Slate.Horizontal.TScale",
            background=SURFACE,
            troughcolor=BORDER,
        )

    def _build_layout(self) -> None:
        # Left navigation rail
        nav = tk.Frame(self, bg=SURFACE, width=156, highlightbackground=BORDER, highlightthickness=1)
        nav.pack(side="left", fill="y")
        nav.pack_propagate(False)

        brand = tk.Frame(nav, bg=SURFACE)
        brand.pack(fill="x", padx=14, pady=(16, 18))
        tk.Label(brand, text="SLATE", bg=SURFACE, fg=TEXT, font=("Segoe UI", 12, "bold")).pack(side="left")
        tk.Label(brand, text=" PY", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(side="left", pady=(2, 0))

        self.nav_buttons = {}
        for key, label in [("play", "Play"), ("mods", "Mods"), ("settings", "Settings")]:
            btn = tk.Button(
                nav,
                text=label,
                anchor="w",
                padx=14,
                pady=8,
                bg=SURFACE,
                fg=MUTED,
                activebackground=SURFACE_HOVER,
                activeforeground=TEXT,
                relief="flat",
                bd=0,
                cursor="hand2",
                font=("Segoe UI", 10),
                command=lambda k=key: self._switch_tab(k),
            )
            btn.pack(fill="x", padx=8, pady=2)
            self.nav_buttons[key] = btn

        footer = tk.Frame(nav, bg=SURFACE)
        footer.pack(side="bottom", fill="x", padx=14, pady=14)
        tk.Label(footer, text="Target", bg=SURFACE, fg=MUTED, font=("Segoe UI", 8)).pack(anchor="w")
        tk.Label(
            footer,
            text=f"Fabric {self.cfg.mc_version}",
            bg=SURFACE,
            fg=TEXT,
            font=("Segoe UI", 9, "bold"),
        ).pack(anchor="w", pady=(1, 0))

        # Main content container
        self.content = tk.Frame(self, bg=BG)
        self.content.pack(side="left", fill="both", expand=True, padx=24, pady=20)

        self.views = {
            "play": self._build_play_view(),
            "mods": self._build_mods_view(),
            "settings": self._build_settings_view(),
        }

    def _switch_tab(self, tab: str) -> None:
        self._active_tab = tab
        for key, view in self.views.items():
            if key == tab:
                view.pack(fill="both", expand=True)
            else:
                view.pack_forget()

        for key, btn in self.nav_buttons.items():
            if key == tab:
                btn.configure(bg=SURFACE_HOVER, fg=ACCENT)
            else:
                btn.configure(bg=SURFACE, fg=MUTED)

        if tab == "mods":
            self._refresh_mods()

    def _make_entry(self, parent: tk.Widget, initial: str = "") -> tk.Entry:
        e = tk.Entry(
            parent,
            bg=BG,
            fg=TEXT,
            insertbackground=ACCENT,
            relief="flat",
            highlightbackground=BORDER,
            highlightcolor=ACCENT,
            highlightthickness=1,
            font=("Segoe UI", 10),
        )
        e.insert(0, initial)
        return e

    def _build_play_view(self) -> tk.Frame:
        f = tk.Frame(self.content, bg=BG)

        tk.Label(f, text="Slate Visuals", bg=BG, fg=TEXT, font=("Segoe UI", 19, "bold")).pack(anchor="w")
        tk.Label(
            f,
            text=f"Minecraft {self.cfg.mc_version} · Fabric {self.cfg.fabric_loader} · Offline profile",
            bg=BG,
            fg=MUTED,
            font=("Segoe UI", 9),
        ).pack(anchor="w", pady=(2, 18))

        card = tk.Frame(f, bg=SURFACE, highlightbackground=BORDER, highlightthickness=1, padx=18, pady=16)
        card.pack(fill="x")

        tk.Label(card, text="Nickname", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(anchor="w")
        self.username_entry = self._make_entry(card, self.cfg.username)
        self.username_entry.pack(fill="x", ipady=6, pady=(4, 14))

        ram_row = tk.Frame(card, bg=SURFACE)
        ram_row.pack(fill="x")
        tk.Label(ram_row, text="Memory (RAM)", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(side="left")
        self.ram_label = tk.Label(ram_row, text=f"{self.cfg.ram_mb} MB", bg=SURFACE, fg=ACCENT, font=("Segoe UI", 9))
        self.ram_label.pack(side="right")

        self.ram_var = tk.IntVar(value=self.cfg.ram_mb)
        ram_scale = tk.Scale(
            card,
            from_=2048,
            to=16384,
            resolution=512,
            orient="horizontal",
            variable=self.ram_var,
            showvalue=False,
            bg=SURFACE,
            troughcolor=BORDER,
            activebackground=ACCENT,
            highlightthickness=0,
            bd=0,
            command=self._on_ram_change,
        )
        ram_scale.pack(fill="x", pady=(6, 0))

        # Bottom action bar
        bottom = tk.Frame(f, bg=BG)
        bottom.pack(side="bottom", fill="x")

        left_status = tk.Frame(bottom, bg=BG)
        left_status.pack(side="left", fill="x", expand=True, padx=(0, 16))
        self.status_label = tk.Label(left_status, text="Ready", bg=BG, fg=MUTED, font=("Segoe UI", 9))
        self.status_label.pack(anchor="w")
        self.progress = ttk.Progressbar(
            left_status,
            style="Slate.Horizontal.TProgressbar",
            mode="determinate",
            maximum=100,
        )
        self.progress.pack(fill="x", pady=(6, 0))

        self.play_btn = tk.Button(
            bottom,
            text="PLAY",
            bg=ACCENT,
            fg=ACCENT_TEXT,
            activebackground=ACCENT_HOVER,
            activeforeground=ACCENT_TEXT,
            relief="flat",
            bd=0,
            padx=28,
            pady=10,
            cursor="hand2",
            font=("Segoe UI", 10, "bold"),
            command=self._on_play,
        )
        self.play_btn.pack(side="right")

        return f

    def _build_mods_view(self) -> tk.Frame:
        f = tk.Frame(self.content, bg=BG)

        header = tk.Frame(f, bg=BG)
        header.pack(fill="x", pady=(0, 14))

        left = tk.Frame(header, bg=BG)
        left.pack(side="left")
        tk.Label(left, text="Mods", bg=BG, fg=TEXT, font=("Segoe UI", 17, "bold")).pack(anchor="w")
        self.mods_path_label = tk.Label(left, text="", bg=BG, fg=MUTED, font=("Segoe UI", 8))
        self.mods_path_label.pack(anchor="w")

        btns = tk.Frame(header, bg=BG)
        btns.pack(side="right")
        tk.Button(
            btns,
            text="Add .jar",
            bg=SURFACE,
            fg=TEXT,
            activebackground=SURFACE_HOVER,
            activeforeground=TEXT,
            relief="flat",
            highlightbackground=BORDER,
            highlightthickness=1,
            padx=12,
            pady=5,
            cursor="hand2",
            font=("Segoe UI", 9),
            command=self._on_add_mod,
        ).pack(side="left", padx=(0, 6))
        tk.Button(
            btns,
            text="Open Folder",
            bg=SURFACE,
            fg=TEXT,
            activebackground=SURFACE_HOVER,
            activeforeground=TEXT,
            relief="flat",
            highlightbackground=BORDER,
            highlightthickness=1,
            padx=12,
            pady=5,
            cursor="hand2",
            font=("Segoe UI", 9),
            command=lambda: open_mods_folder(self.cfg.game_dir),
        ).pack(side="left")

        self.mods_box = tk.Frame(f, bg=SURFACE, highlightbackground=BORDER, highlightthickness=1, padx=8, pady=8)
        self.mods_box.pack(fill="both", expand=True)
        return f

    def _build_settings_view(self) -> tk.Frame:
        f = tk.Frame(self.content, bg=BG)
        tk.Label(f, text="Settings", bg=BG, fg=TEXT, font=("Segoe UI", 17, "bold")).pack(anchor="w", pady=(0, 14))

        card = tk.Frame(f, bg=SURFACE, highlightbackground=BORDER, highlightthickness=1, padx=18, pady=16)
        card.pack(fill="x")

        tk.Label(card, text="Game directory", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(anchor="w")
        self.dir_entry = self._make_entry(card, self.cfg.game_dir)
        self.dir_entry.pack(fill="x", ipady=5, pady=(4, 12))

        tk.Label(card, text="Java executable (optional)", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(anchor="w")
        self.java_entry = self._make_entry(card, self.cfg.java_path)
        self.java_entry.pack(fill="x", ipady=5, pady=(4, 12))

        tk.Label(card, text="Extra JVM arguments", bg=SURFACE, fg=MUTED, font=("Segoe UI", 9)).pack(anchor="w")
        self.jvm_entry = self._make_entry(card, self.cfg.jvm_args)
        self.jvm_entry.pack(fill="x", ipady=5, pady=(4, 12))

        self.close_var = tk.BooleanVar(value=self.cfg.close_on_launch)
        tk.Checkbutton(
            card,
            text="Close launcher after Minecraft starts",
            variable=self.close_var,
            bg=SURFACE,
            fg=TEXT,
            selectcolor=BG,
            activebackground=SURFACE,
            activeforeground=TEXT,
            font=("Segoe UI", 9),
        ).pack(anchor="w", pady=(0, 14))

        tk.Button(
            card,
            text="Save settings",
            bg=ACCENT,
            fg=ACCENT_TEXT,
            activebackground=ACCENT_HOVER,
            relief="flat",
            bd=0,
            padx=18,
            pady=8,
            cursor="hand2",
            font=("Segoe UI", 9, "bold"),
            command=self._on_save_settings,
        ).pack(anchor="w")
        return f

    def _on_ram_change(self, val: str) -> None:
        mb = int(float(val))
        self.cfg.ram_mb = mb
        self.ram_label.configure(text=f"{mb} MB")

    def _sync_cfg(self) -> None:
        self.cfg.username = self.username_entry.get().strip() or "Player"
        self.cfg.ram_mb = int(self.ram_var.get())
        self.cfg.game_dir = self.dir_entry.get().strip() or self.cfg.game_dir
        self.cfg.java_path = self.java_entry.get().strip()
        self.cfg.jvm_args = self.jvm_entry.get().strip()
        self.cfg.close_on_launch = bool(self.close_var.get())
        save_config(self.cfg)

    def _on_save_settings(self) -> None:
        self._sync_cfg()
        self.status_label.configure(text="Settings saved")

    def _refresh_mods(self) -> None:
        for w in self.mods_box.winfo_children():
            w.destroy()

        self.mods_path_label.configure(text=str(get_mods_dir(self.cfg.game_dir)))
        entries = list_mods(self.cfg.game_dir)

        if not entries:
            tk.Label(
                self.mods_box,
                text='No mods yet. Use "Add .jar" to drop slatevisuals into mods/.',
                bg=SURFACE,
                fg=MUTED,
                font=("Segoe UI", 9),
            ).pack(anchor="w", padx=8, pady=10)
            return

        for entry in entries:
            row = tk.Frame(self.mods_box, bg=BG, highlightbackground=BORDER, highlightthickness=1, padx=12, pady=7)
            row.pack(fill="x", pady=2)

            tk.Label(
                row,
                text=entry.name,
                bg=BG,
                fg=TEXT if entry.enabled else MUTED,
                font=("Segoe UI", 9),
            ).pack(side="left")

            tk.Button(
                row,
                text="Enabled" if entry.enabled else "Disabled",
                bg=SURFACE,
                fg=ACCENT if entry.enabled else MUTED,
                activebackground=SURFACE_HOVER,
                relief="flat",
                highlightbackground=BORDER,
                highlightthickness=1,
                padx=10,
                pady=2,
                cursor="hand2",
                font=("Segoe UI", 8),
                command=lambda e=entry: (toggle_mod(e), self._refresh_mods()),
            ).pack(side="right")

    def _on_add_mod(self) -> None:
        files = filedialog.askopenfilenames(
            title="Select mod jars",
            filetypes=[("Minecraft Mods", "*.jar")],
        )
        for p in files:
            add_mod(self.cfg.game_dir, p)
        if files:
            self._refresh_mods()

    def _on_play(self) -> None:
        if self._launching:
            return
        self._launching = True
        self._sync_cfg()
        self.play_btn.configure(state="disabled")
        self.progress.configure(value=0)

        def set_status(msg: str) -> None:
            self.after(0, lambda: self.status_label.configure(text=msg))

        def set_progress(pct: float) -> None:
            self.after(0, lambda: self.progress.configure(value=pct))

        def worker() -> None:
            try:
                launch_fabric(self.cfg, set_status, set_progress)
                if self.cfg.close_on_launch:
                    self.after(0, self.destroy)
            except Exception as exc:
                self.after(0, lambda: (
                    self.status_label.configure(text=f"Error: {exc}"),
                    messagebox.showerror("Launch failed", str(exc)),
                ))
            finally:
                self._launching = False
                self.after(0, lambda: self.play_btn.configure(state="normal"))

        threading.Thread(target=worker, daemon=True).start()


if __name__ == "__main__":
    app = SlateLauncher()
    app.mainloop()
