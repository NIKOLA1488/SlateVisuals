import subprocess
import uuid
from typing import Callable

from config import LauncherConfig


def launch_fabric(
    cfg: LauncherConfig,
    on_status: Callable[[str], None],
    on_progress: Callable[[float], None],
) -> subprocess.Popen:
    import minecraft_launcher_lib as mclib

    game_dir = cfg.game_dir
    progress_max = {"value": 1}

    callbacks = {
        "setStatus": lambda text: on_status(str(text)),
        "setMax": lambda m: progress_max.__setitem__("value", max(1, int(m))),
        "setProgress": lambda v: on_progress(min(100.0, max(0.0, float(v) / progress_max["value"] * 100.0))),
    }

    on_status(f"Installing Fabric {cfg.fabric_loader} for {cfg.mc_version}...")
    mclib.fabric.install_fabric(
        cfg.mc_version,
        game_dir,
        loader_version=cfg.fabric_loader,
        callback=callbacks,
    )

    version_id = f"fabric-loader-{cfg.fabric_loader}-{cfg.mc_version}"
    username = cfg.username.strip() or "Player"
    offline_uuid = str(uuid.uuid3(uuid.NAMESPACE_DNS, f"OfflinePlayer:{username}"))

    jvm_args = [f"-Xmx{max(1024, int(cfg.ram_mb))}M", "-Xms512M"]
    if cfg.jvm_args.strip():
        jvm_args.extend(cfg.jvm_args.strip().split())

    options = {
        "username": username,
        "uuid": offline_uuid,
        "token": "0",
        "jvmArguments": jvm_args,
    }
    if cfg.java_path.strip():
        options["executablePath"] = cfg.java_path.strip()

    on_status("Starting Minecraft...")
    cmd = mclib.command.get_minecraft_command(version_id, game_dir, options)
    on_progress(100.0)
    proc = subprocess.Popen(cmd, cwd=game_dir)
    on_status(f"Launched ({version_id})")
    return proc
