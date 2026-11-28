# J.A.R.V.I.S. Windows Companion

Python FastAPI service that accepts **authenticated WebSocket** commands from the Android app over LAN.

## Setup

```powershell
cd D:\JANVO\companion\windows
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python main.py
```

On first run a pairing token is written to `pairing_token.txt` (or use env `JARVIS_PC_TOKEN`).  
Copy that token into the Android **PC Link** screen — it is stored in `SecureCredentialStore` (Android Keystore).

Default port: **8765** (`JARVIS_PC_PORT` to override).

## Protocol

- Endpoint: `ws://<pc-ip>:8765/jarvis`
- Auth: `Authorization: Bearer <token>` on connect **or** first JSON message `{"type":"auth","token":"..."}`
- Success reply: `{"type":"auth_ok","success":true}`

### Allowlisted commands

| type | payload | notes |
|------|---------|-------|
| `ping` | — | returns pong |
| `status` | — | CPU / RAM / disk / battery metrics |
| `launch` | `path` | start an app/exe |
| `open_url` | `url` | http/https only |
| `open_folder` | `path` | must be an existing directory |
| `open_path` | `path` | open file/folder via shell |
| `lock` | — | `LockWorkStation` |
| `shutdown` / `shutdown_request` | `confirm=true` | **refused** unless confirm is true; schedules `shutdown /s /t 30` |

Unknown types are rejected. There is **no** arbitrary shell command channel.

## HTTP helpers

- `GET /health` — liveness
- `GET /status` — metrics (Bearer required)
- `GET /activity` — recent activity log (Bearer required)

## Security notes

- Bind is `0.0.0.0` for LAN use; only use on trusted networks.
- Prefer firewall rules limiting inbound TCP 8765 to your phone.
- Shutdown always requires an explicit confirm flag from the client.
