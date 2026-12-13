#!/usr/bin/env python3
"""Report a build to Telegram.

1.9.0 — the whole point is that a phone-only user never has to open GitHub again: every build
says what it is, whether it passed, what the APK is, and where to get it.

Design rules that come from the Telegram Bot API itself:
  * `sendDocument` with a multipart body is capped at 50 MB, so this script refuses anything larger
    and says so instead of failing with a 400 from Telegram.
  * Text is capped at 4 096 characters; we send the summary, never the log.
  * 429 means flood control: read `parameters.retry_after` and wait exactly that long.
  * The token lives in the request URL, so it is never printed, logged or echoed.

Usage:
  python3 tools/telegram_report.py --status success --title "..." --file path.apk --body notes.md
Exit codes: 0 when the message was sent (or when Telegram is not configured), 1 on a real failure.
"""
from __future__ import annotations

import argparse
import hashlib
import http.client
import json
import socket
import mimetypes
import os
import sys
import time
import urllib.error
import urllib.request
import uuid

API = "https://api.telegram.org/bot{token}/{method}"
MAX_DOC = 50 * 1024 * 1024   # Bot API multipart upload ceiling
MAX_TEXT = 4096


def _call(token: str, method: str, payload: dict | None = None, files: dict | None = None) -> dict:
    url = API.format(token=token, method=method)
    if files:
        boundary = "----purrsi" + uuid.uuid4().hex
        body = bytearray()
        for k, v in (payload or {}).items():
            body += f"--{boundary}\r\nContent-Disposition: form-data; name=\"{k}\"\r\n\r\n{v}\r\n".encode()
        for field, path in files.items():
            name = os.path.basename(path)
            ctype = mimetypes.guess_type(name)[0] or "application/octet-stream"
            body += (
                f"--{boundary}\r\nContent-Disposition: form-data; name=\"{field}\"; filename=\"{name}\"\r\n"
                f"Content-Type: {ctype}\r\n\r\n"
            ).encode()
            with open(path, "rb") as fh:
                body += fh.read()
            body += b"\r\n"
        body += f"--{boundary}--\r\n".encode()
        req = urllib.request.Request(url, data=bytes(body))
        req.add_header("Content-Type", f"multipart/form-data; boundary={boundary}")
    else:
        data = json.dumps(payload or {}).encode()
        req = urllib.request.Request(url, data=data)
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
        try:
            parsed = json.loads(raw)
        except Exception:
            parsed = {"ok": False, "description": raw[:200], "error_code": e.code}
        # Flood control: honour retry_after instead of guessing (Bot FAQ).
        if e.code == 429:
            wait = int(parsed.get("parameters", {}).get("retry_after", 3))
            time.sleep(min(wait, 30))
            return _call(token, method, payload, files)
        return parsed


def _post_multipart(url: str, fields: dict, file_field: str, path: str, extra_files: dict | None = None) -> dict:
    """Stream the file as a real multipart body.

    2.0.0 — the previous version built the body in memory as `bytes` and then mutated it in a loop
    (`bytes += …`), which is quadratic and made a 2.0 s upload exceed the 120 s timeout. The APK went
    out as a text message instead. HTTPS is also the one place where a reset is worth retrying, so this
    retries a dropped connection twice with the same boundary.
    """
    name = os.path.basename(path)
    ctype = mimetypes.guess_type(name)[0] or "application/octet-stream"
    size = os.path.getsize(path)
    boundary = "----purrsi" + hashlib.sha256(os.urandom(16)).hexdigest()[:24]
    head = b""
    for k, v in fields.items():
        head += (f"--{boundary}\r\nContent-Disposition: form-data; name=\"{k}\"\r\n\r\n{v}\r\n").encode()
    head += (
        f"--{boundary}\r\nContent-Disposition: form-data; name=\"{file_field}\"; filename=\"{name}\"\r\n"
        f"Content-Type: {ctype}\r\n\r\n"
    ).encode()
    # 2.1.4 — `sendMediaGroup` attaches several files in one multipart body, each by its own field name
    # (`attach://p0`, `attach://p1`, …). They are appended after the primary file.
    tail = f"\r\n--{boundary}--\r\n".encode()
    extra_parts: list[bytes] = []
    extra_payload = 0
    if extra_files:
        extra_heads = []
        for field, fpath in extra_files.items():
            fname = os.path.basename(fpath)
            ftype = mimetypes.guess_type(fname)[0] or "application/octet-stream"
            extra_heads.append((
                f"\r\n--{boundary}\r\nContent-Disposition: form-data; name=\"{field}\"; filename=\"{fname}\"\r\n"
                f"Content-Type: {ftype}\r\n\r\n"
            ).encode())
            extra_payload += len(extra_heads[-1]) + os.path.getsize(fpath)
        extra_parts = extra_heads
    length = len(head) + size + len(tail) + extra_payload

    last = None
    for attempt in range(3):
        try:
            conn = http.client.HTTPSConnection("api.telegram.org", timeout=180)
            conn.putrequest("POST", url)
            conn.putheader("Content-Type", f"multipart/form-data; boundary={boundary}")
            conn.putheader("Content-Length", str(length))
            conn.endheaders()
            conn.send(head)
            with open(path, "rb") as fh:
                for chunk in iter(lambda: fh.read(1 << 20), b""):
                    conn.send(chunk)
            if extra_files:
                for part, (field, fpath) in zip(extra_parts, extra_files.items()):
                    conn.send(part)
                    with open(fpath, "rb") as fh:
                        for chunk in iter(lambda: fh.read(1 << 20), b""):
                            conn.send(chunk)
                conn.send(tail)
            else:
                conn.send(tail)
            resp = conn.getresponse()
            raw = resp.read().decode()
            conn.close()
            try:
                return json.loads(raw)
            except Exception:
                return {"ok": False, "description": raw[:200], "error_code": resp.status}
        except (http.client.HTTPException, OSError, socket.timeout) as e:
            last = e
            time.sleep(3 * (attempt + 1))
    raise last  # type: ignore[misc]


def build_text(status: str, title: str, body: str = "", apk: str | None = None) -> str:
    mark = {"success": "✅", "failure": "❌", "cancelled": "⚪️"}.get(status, "🛠")
    lines = [f"{mark} {title}".strip()]
    if body:
        lines.append("")
        lines.append(body.strip())
    if apk:
        size = os.path.getsize(apk) / 1024 / 1024
        lines.append("")
        lines.append(f"📦 {os.path.basename(apk)} — {size:.1f} MB")
    text = "\n".join(lines)
    return text if len(text) <= MAX_TEXT else text[: MAX_TEXT - 1] + "…"


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--status", default="success")
    ap.add_argument("--title", required=True)
    ap.add_argument("--body", default="")
    ap.add_argument("--body-file", default="")
    ap.add_argument("--file", default="")
    # 2.1.4 — photos go out as photos. The user judges everything by screenshots and a PNG sent as a
    # *document* renders as a file card on a phone, which is why "عکس وجود ندارد" kept coming back even
    # though the file had been uploaded. sendPhoto renders inline; the report text becomes its caption.
    ap.add_argument("--photo", action="append", default=[], help="image to send inline (repeatable)")
    ap.add_argument("--chat", default=os.environ.get("TELEGRAM_CHAT_ID", ""))
    args = ap.parse_args()

    token = os.environ.get("TELEGRAM_BOT_TOKEN", "").strip()
    chat = (args.chat or "").strip()
    if not token or not chat:
        print("[telegram] not configured — skipping (this is not an error)")
        return 0

    body = args.body
    if args.body_file and os.path.exists(args.body_file):
        body = open(args.body_file, encoding="utf-8").read()

    text = build_text(args.status, args.title, body, args.file or None)

    # 2.1.4 — a *contact sheet* built in CI was fragile (it needed pillow at runtime and, when the import
    # failed, the build sent no picture at all — which is how "عکس وجود ندارد" happened twice). The images
    # themselves are just sent: `sendMediaGroup` renders up to ten of them as one album in the chat.
    photos = [p for p in args.photo if p and os.path.exists(p)]
    photos.sort(key=lambda f: os.path.getsize(f))
    if len(photos) > 1:
        ok = 0
        for start in range(0, len(photos), 10):
            chunk = photos[start:start + 10]
            media = []
            files = {}
            for i, photo in enumerate(chunk):
                key = f"p{start + i}"
                files[key] = photo
                entry = {"type": "photo", "media": f"attach://{key}"}
                if start == 0 and i == 0:
                    entry["caption"] = text[:1024]
                media.append(entry)
            res = _post_multipart(
                f"/bot{token}/sendMediaGroup",
                {"chat_id": chat, "media": json.dumps(media)},
                "file",
                chunk[0],
                extra_files=files,
            )
            if res.get("ok"):
                ok += len(chunk)
            else:
                print(f"[telegram] album failed: {res.get('description')}", file=sys.stderr)
        if ok:
            print(f"[telegram] sent {ok} photo(s) as album(s)")
            if len(text) > 1024:
                _call(token, "sendMessage", {"chat_id": chat, "text": text[:MAX_TEXT], "disable_web_page_preview": True})
            if not args.file:
                return 0
        photos = []

    if photos:
        sent = 0
        for photo in photos:
            caption = text if sent == 0 else ""
            res = _post_multipart(
                f"/bot{token}/sendPhoto",
                {"chat_id": chat, "caption": caption[:1024]},
                "photo",
                photo,
            )
            if res.get("ok"):
                sent += 1
            else:
                # A 10 MB PNG is outside sendPhoto's limit (and a wide contact sheet is not a "photo" for
                # everyone), so fall back to a document rather than losing the image entirely.
                res2 = _post_multipart(
                    f"/bot{token}/sendDocument",
                    {"chat_id": chat, "caption": caption[:1024]},
                    "document",
                    photo,
                )
                if res2.get("ok"):
                    sent += 1
                else:
                    print(f"[telegram] {os.path.basename(photo)}: "
                          f"{res.get('description')} / {res2.get('description')}", file=sys.stderr)
        if sent == 0:
            _call(token, "sendMessage", {"chat_id": chat, "text": text[:MAX_TEXT], "disable_web_page_preview": True})
            return 1
        if len(text) > 1024:
            _call(token, "sendMessage", {"chat_id": chat, "text": text[:MAX_TEXT], "disable_web_page_preview": True})
        print(f"[telegram] sent {sent}/{len(photos)} image(s)")
        if not args.file:
            return 0

    if args.file and os.path.exists(args.file):
        size = os.path.getsize(args.file)
        if size > MAX_DOC:
            # Never let Telegram answer with an opaque 400. Say it plainly and send the text instead.
            note = f"\n\n⚠️ فایل برای تلگرام بزرگ است ({size / 1024 / 1024:.0f}MB > 50MB)."
            _call(token, "sendMessage", {"chat_id": chat, "text": (text + note)[:MAX_TEXT],
                                         "disable_web_page_preview": True})
            print("[telegram] file too large for the Bot API; sent the report only")
            return 0
        res = _post_multipart(
            f"/bot{token}/sendDocument", {"chat_id": chat, "caption": text[:1024]}, "document", args.file
        )
        if not res.get("ok"):
            print(f"[telegram] sendDocument failed: {res.get('description')}", file=sys.stderr)
            return 1
        # The caption is short; follow with the full summary so the report is readable on a phone.
        if len(text) > 1024:
            _call(token, "sendMessage", {"chat_id": chat, "text": text[:MAX_TEXT], "disable_web_page_preview": True})
        print("[telegram] sent document + report")
        return 0

    res = _call(token, "sendMessage", {"chat_id": chat, "text": text, "disable_web_page_preview": True})
    if not res.get("ok"):
        print(f"[telegram] sendMessage failed: {res.get('description')}", file=sys.stderr)
        return 1
    print("[telegram] sent report")
    return 0


if __name__ == "__main__":
    sys.exit(main())
