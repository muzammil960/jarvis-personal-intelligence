"""
J.A.R.V.I.S. Windows companion — FastAPI + authenticated WebSocket.

Allowlisted commands only. Destructive actions (shutdown) require confirm=true.
"""

from __future__ import annotations

import asyncio
import logging
import os
import subprocess
import webbrowser
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

import psutil
from fastapi import Depends, FastAPI, WebSocket, WebSocketDisconnect
from fastapi.responses import JSONResponse

from auth import PAIRING_TOKEN, authenticate_websocket, require_http_bearer

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
log = logging.getLogger("jarvis.companion")

DEFAULT_PORT = int(os.environ.get("JARVIS_PC_PORT", "8765"))

ALLOWED_COMMANDS = {
    "ping",
    "status",
    "launch",
    "open_url",
    "open_folder",
    "open_path",
    "lock",
    "shutdown",
    "shutdown_request",
}

ACTIVITY_LOG: list[dict[str, Any]] = []

app = FastAPI(
    title="J.A.R.V.I.S. Windows Companion",
    version="1.0.0",
    description="Allowlisted LAN companion for the Android J.A.R.V.I.S. app.",
)


def log_activity(event: str, detail: str = "", success: bool = True) -> None:
    ACTIVITY_LOG.append(
        {
            "ts": datetime.now(timezone.utc).isoformat(),
            "event": event,
            "detail": detail,
            "success": success,
        }
    )
    if len(ACTIVITY_LOG) > 200:
        del ACTIVITY_LOG[:-200]


def collect_status() -> dict[str, Any]:
    vm = psutil.virtual_memory()
    disk = psutil.disk_usage(os.path.abspath(os.sep))
    battery = None
    try:
        bat = psutil.sensors_battery()
        if bat is not None:
            battery = {"percent": bat.percent, "plugged": bat.power_plugged}
    except Exception:
        battery = None
    return {
        "hostname": os.environ.get("COMPUTERNAME") or os.environ.get("HOSTNAME") or "windows",
        "cpu_percent": psutil.cpu_percent(interval=0.1),
        "memory": {
            "total": vm.total,
            "available": vm.available,
            "percent": vm.percent,
        },
        "disk": {
            "total": disk.total,
            "free": disk.free,
            "percent": disk.percent,
        },
        "battery": battery,
        "boot_time": datetime.fromtimestamp(psutil.boot_time(), tz=timezone.utc).isoformat(),
    }


def _safe_path(path: str) -> Path | None:
    raw = (path or "").strip().strip('"')
    if not raw:
        return None
    # Reject null bytes / obvious traversal tricks into UNC weirdness
    if "\x00" in raw:
        return None
    p = Path(raw).expanduser()
    try:
        return p.resolve(strict=False)
    except Exception:
        return None


def cmd_launch(payload: dict[str, Any]) -> tuple[bool, str]:
    path = str(payload.get("path") or payload.get("app") or "").strip()
    if not path:
        return False, "path required"
    # Allow common launch targets: .exe names on PATH, or absolute paths
    try:
        subprocess.Popen(path, shell=False)  # noqa: S603 — allowlisted companion, no shell
        return True, f"launched {path}"
    except FileNotFoundError:
        # fallback for PATH lookups via shell-less where.exe style fails for bare names
        try:
            subprocess.Popen(["cmd", "/c", "start", "", path], shell=False)  # noqa: S603
            return True, f"launched via start: {path}"
        except Exception as exc:  # noqa: BLE001
            return False, str(exc)
    except Exception as exc:  # noqa: BLE001
        return False, str(exc)


def cmd_open_url(payload: dict[str, Any]) -> tuple[bool, str]:
    url = str(payload.get("url") or "").strip()
    if not url:
        return False, "url required"
    if not (url.startswith("http://") or url.startswith("https://")):
        return False, "only http/https URLs allowed"
    webbrowser.open(url)
    return True, f"opened {url}"


def cmd_open_folder(payload: dict[str, Any]) -> tuple[bool, str]:
    path = _safe_path(str(payload.get("path") or ""))
    if path is None:
        return False, "path required"
    if not path.exists() or not path.is_dir():
        return False, "folder not found"
    try:
        os.startfile(path)  # type: ignore[attr-defined]
        return True, f"opened folder {path}"
    except Exception as exc:  # noqa: BLE001
        return False, str(exc)


def cmd_open_path(payload: dict[str, Any]) -> tuple[bool, str]:
    path = _safe_path(str(payload.get("path") or ""))
    if path is None:
        return False, "path required"
    if not path.exists():
        return False, "path not found"
    try:
        os.startfile(path)  # type: ignore[attr-defined]
        return True, f"opened {path}"
    except Exception as exc:  # noqa: BLE001
        return False, str(exc)


def cmd_lock(_: dict[str, Any]) -> tuple[bool, str]:
    try:
        subprocess.run(["rundll32.exe", "user32.dll,LockWorkStation"], check=False)  # noqa: S603
        return True, "lock requested"
    except Exception as exc:  # noqa: BLE001
        return False, str(exc)


def cmd_shutdown(payload: dict[str, Any]) -> tuple[bool, str]:
    confirm = payload.get("confirm")
    confirmed = str(confirm).lower() in {"1", "true", "yes"}
    if not confirmed:
        return False, "shutdown refused — set confirm=true"
    try:
        # /t 30 gives the user a cancel window on the PC
        subprocess.run(["shutdown", "/s", "/t", "30"], check=False)  # noqa: S603
        return True, "shutdown scheduled in 30 seconds (shutdown /a to abort)"
    except Exception as exc:  # noqa: BLE001
        return False, str(exc)


def dispatch(command: str, payload: dict[str, Any]) -> tuple[bool, str, dict[str, Any] | None]:
    if command == "ping":
        return True, "pong", None
    if command == "status":
        return True, "ok", collect_status()
    if command == "launch":
        ok, msg = cmd_launch(payload)
        return ok, msg, None
    if command == "open_url":
        ok, msg = cmd_open_url(payload)
        return ok, msg, None
    if command in {"open_folder"}:
        ok, msg = cmd_open_folder(payload)
        return ok, msg, None
    if command == "open_path":
        ok, msg = cmd_open_path(payload)
        return ok, msg, None
    if command == "lock":
        ok, msg = cmd_lock(payload)
        return ok, msg, None
    if command in {"shutdown", "shutdown_request"}:
        ok, msg = cmd_shutdown(payload)
        return ok, msg, None
    return False, "command not allowlisted", None


@app.get("/health")
def health() -> dict[str, Any]:
    return {"ok": True, "service": "jarvis-windows-companion"}


@app.get("/pair")
def pair_info(_: None = Depends(require_http_bearer)) -> dict[str, Any]:
    return {
        "port": DEFAULT_PORT,
        "websocket": "/jarvis",
        "token_hint": PAIRING_TOKEN[:2] + "…" + PAIRING_TOKEN[-2:],
    }


@app.get("/status")
def http_status(_: None = Depends(require_http_bearer)) -> dict[str, Any]:
    return collect_status()


@app.get("/activity")
def activity(_: None = Depends(require_http_bearer)) -> JSONResponse:
    return JSONResponse({"items": ACTIVITY_LOG[-50:]})


@app.websocket("/jarvis")
async def jarvis_socket(websocket: WebSocket) -> None:
    ok = await authenticate_websocket(websocket)
    if not ok:
        log_activity("auth_fail", success=False)
        return
    log_activity("auth_ok", "websocket connected")
    try:
        while True:
            data = await websocket.receive_json()
            if not isinstance(data, dict):
                await websocket.send_json({"type": "error", "success": False, "payload": {"message": "invalid json"}})
                continue
            cmd = str(data.get("type") or "").strip()
            request_id = data.get("requestId")
            payload = data.get("payload") if isinstance(data.get("payload"), dict) else {}
            if cmd == "auth":
                await websocket.send_json({"type": "auth_ok", "success": True, "requestId": request_id})
                continue
            if cmd not in ALLOWED_COMMANDS:
                log_activity("reject", cmd, success=False)
                await websocket.send_json(
                    {
                        "type": "error",
                        "success": False,
                        "requestId": request_id,
                        "payload": {"message": f"command not allowlisted: {cmd}"},
                    }
                )
                continue
            success, message, result_payload = await asyncio.to_thread(dispatch, cmd, payload)
            log_activity(cmd, message, success=success)
            response: dict[str, Any] = {
                "type": "pong" if cmd == "ping" else ("status" if cmd == "status" else "result"),
                "success": success,
                "requestId": request_id,
                "payload": {"message": message, **(result_payload or {})},
            }
            if cmd == "status" and result_payload is not None:
                response["type"] = "status"
                response["payload"] = result_payload
            await websocket.send_json(response)
    except WebSocketDisconnect:
        log_activity("disconnect", "client closed")
    except Exception as exc:  # noqa: BLE001
        log.exception("websocket error")
        log_activity("error", str(exc), success=False)
        try:
            await websocket.close()
        except Exception:
            pass


def main() -> None:
    import uvicorn

    print("J.A.R.V.I.S. Windows Companion")
    print(f"Pairing token (save in Android SecureCredentialStore): {PAIRING_TOKEN}")
    print(f"WebSocket: ws://<this-pc-ip>:{DEFAULT_PORT}/jarvis")
    uvicorn.run("main:app", host="0.0.0.0", port=DEFAULT_PORT, reload=False)


if __name__ == "__main__":
    main()
