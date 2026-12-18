import os
import shutil
import subprocess
import sys
from dataclasses import dataclass
from pathlib import Path
from typing import List


@dataclass
class ModEntry:
    name: str
    path: Path
    enabled: bool


def get_mods_dir(game_dir: str) -> Path:
    d = Path(game_dir) / "mods"
    d.mkdir(parents=True, exist_ok=True)
    return d


def list_mods(game_dir: str) -> List[ModEntry]:
    mods_dir = get_mods_dir(game_dir)
    entries: List[ModEntry] = []
    for p in mods_dir.iterdir():
        if not p.is_file():
            continue
        low = p.name.lower()
        if low.endswith(".jar"):
            entries.append(ModEntry(name=p.name, path=p, enabled=True))
        elif low.endswith(".jar.disabled"):
            entries.append(ModEntry(name=p.name[:-9], path=p, enabled=False))
    entries.sort(key=lambda e: e.name.lower())
    return entries


def toggle_mod(entry: ModEntry) -> None:
    if not entry.path.exists():
        return
    if entry.enabled:
        target = entry.path.with_name(entry.path.name + ".disabled")
    else:
        target = entry.path.with_name(entry.path.name[:-9])
    if not target.exists():
        entry.path.rename(target)


def add_mod(game_dir: str, src_jar: str) -> None:
    src = Path(src_jar)
    if not src.exists():
        return
    dst = get_mods_dir(game_dir) / src.name
    shutil.copy2(src, dst)


def open_mods_folder(game_dir: str) -> None:
    folder = str(get_mods_dir(game_dir))
    if os.name == "nt":
        os.startfile(folder)  # type: ignore[attr-defined]
    elif sys.platform == "darwin":
        subprocess.Popen(["open", folder])
    else:
        subprocess.Popen(["xdg-open", folder])
