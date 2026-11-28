"""Pairing token authentication for the J.A.R.V.I.S. Windows companion."""

from __future__ import annotations

import hmac
import os
import secrets
from pathlib import Path

from fastapi import Header, HTTPException, WebSocket, status

TOKEN_ENV = "JARVIS_PC_TOKEN"
TOKEN_FILE = Path(__file__).resolve().parent / "pairing_token.txt"


def load_or_create_token() -> str:
    env = os.environ.get(TOKEN_ENV, "").strip()
    if env:
        return env
    if TOKEN_FILE.exists():
        token = TOKEN_FILE.read_text(encoding="utf-8").strip()
        if token:
            return token
    token = secrets.token_urlsafe(24)
    TOKEN_FILE.write_text(token + "\n", encoding="utf-8")
    return token


PAIRING_TOKEN = load_or_create_token()


def tokens_match(provided: str | None, expected: str = PAIRING_TOKEN) -> bool:
    if not provided:
        return False
    return hmac.compare_digest(provided.strip(), expected)


def require_http_bearer(authorization: str | None = Header(default=None)) -> None:
    if not authorization or not authorization.lower().startswith("bearer "):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Bearer token required")
    token = authorization.split(" ", 1)[1].strip()
    if not tokens_match(token):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid token")


async def authenticate_websocket(websocket: WebSocket) -> bool:
    """Accept the socket, then require an auth message or Authorization header."""
    auth_header = websocket.headers.get("authorization")
    if auth_header and auth_header.lower().startswith("bearer "):
        token = auth_header.split(" ", 1)[1].strip()
        if tokens_match(token):
            await websocket.accept()
            await websocket.send_json({"type": "auth_ok", "success": True})
            return True
        await websocket.close(code=4401)
        return False

    await websocket.accept()
    try:
        message = await websocket.receive_json()
    except Exception:
        await websocket.close(code=4401)
        return False

    if not isinstance(message, dict) or message.get("type") != "auth":
        await websocket.send_json({"type": "auth_fail", "success": False, "payload": {"reason": "auth required"}})
        await websocket.close(code=4401)
        return False

    if not tokens_match(str(message.get("token", ""))):
        await websocket.send_json({"type": "auth_fail", "success": False, "payload": {"reason": "invalid token"}})
        await websocket.close(code=4401)
        return False

    await websocket.send_json(
        {
            "type": "auth_ok",
            "success": True,
            "requestId": message.get("requestId"),
        }
    )
    return True
