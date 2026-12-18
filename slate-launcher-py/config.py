import json
import os
from dataclasses import dataclass, asdict
from pathlib import Path


def default_config_path() -> Path:
    if os.name == "nt":
        base = Path(os.environ.get("APPDATA", Path.home()))
    else:
        base = Path.home() / ".config"
    return base / "SlateLauncher" / "config.json"


def default_game_dir() -> str:
    if os.name == "nt":
        base = Path(os.environ.get("APPDATA", Path.home()))
        return str(base / ".slatevisuals")
    return str(Path.home() / ".slatevisuals")


@dataclass
class LauncherConfig:
    username: str = "Player"
    mc_version: str = "1.21.11"
    fabric_loader: str = "0.18.1"
    ram_mb: int = 4096
    game_dir: str = ""
    java_path: str = ""
    jvm_args: str = (
        "-XX:+UseG1GC -XX:+ParallelRefProcEnabled "
        "-XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions"
    )
    close_on_launch: bool = False

    def __post_init__(self) -> None:
        if not self.game_dir:
            self.game_dir = default_game_dir()


def load_config() -> LauncherConfig:
    path = default_config_path()
    if path.exists():
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
            valid = {k: v for k, v in data.items() if k in LauncherConfig.__dataclass_fields__}
            return LauncherConfig(**valid)
        except Exception:
            pass
    return LauncherConfig()


def save_config(cfg: LauncherConfig) -> None:
    path = default_config_path()
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(asdict(cfg), indent=2, ensure_ascii=False), encoding="utf-8")
