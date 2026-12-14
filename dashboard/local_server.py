"""
Local Test Server for Ved Calendar Admin Dashboard + Android Emulator Sync.
Serves:
  - Dashboard UI at http://localhost:8090/
  - Data files at http://localhost:8090/data/v2/... (and http://10.0.2.2:8090/data/v2/... for Android Emulator)
  - POST /api/local-save to write/delete files inside dashboard/data/ safely (never touches Live GitHub)
"""

import base64
import json
import os
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import unquote

ROOT_DIR = Path(__file__).resolve().parent
DATA_DIR = ROOT_DIR / "data"
PORT = int(os.environ.get("VED_LOCAL_PORT", "8090"))


def safe_resolve_data_path(rel_path: str) -> Path:
    clean = rel_path.replace("\\", "/").lstrip("/")
    if clean.startswith("data/"):
        clean = clean[5:]
    target = (DATA_DIR / clean).resolve()
    if DATA_DIR.resolve() not in target.parents and target != DATA_DIR.resolve():
        raise ValueError(f"Unsafe path: {rel_path}")
    return target


class LocalDashboardHandler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT_DIR), **kwargs)

    def end_headers(self):
        self.send_header("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
        self.send_header("Pragma", "no-cache")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type")
        super().end_headers()

    def do_OPTIONS(self):
        self.send_response(204)
        self.end_headers()

    def do_POST(self):
        if self.path.split("?")[0] != "/api/local-save":
            self.send_error(404, "Not Found")
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))
            raw_body = self.rfile.read(length)
            payload = json.loads(raw_body.decode("utf-8"))
            files = payload.get("files") or []
            delete_files = payload.get("deleteFiles") or []

            saved = []
            deleted = []

            for item in files:
                name = item.get("name", "").strip()
                content_b64 = item.get("contentBase64", "")
                if not name:
                    continue
                target = safe_resolve_data_path(name)
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(base64.b64decode(content_b64))
                saved.append(name)

            for del_name in delete_files:
                if not del_name:
                    continue
                target = safe_resolve_data_path(del_name)
                if target.exists() and target.is_file():
                    target.unlink()
                    deleted.append(del_name)

            resp = json.dumps({"ok": True, "saved": saved, "deleted": deleted}).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(resp)))
            self.end_headers()
            self.wfile.write(resp)
        except Exception as exc:
            err = json.dumps({"ok": False, "error": str(exc)}).encode("utf-8")
            self.send_response(500)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(err)))
            self.end_headers()
            self.wfile.write(err)

    def translate_path(self, path: str) -> str:
        clean = unquote(path.split("?")[0].split("#")[0])
        return super().translate_path(clean)


def main():
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    server = ThreadingHTTPServer(("0.0.0.0", PORT), LocalDashboardHandler)
    print(f"Ved Local Test Server running at http://localhost:{PORT} (Emulator: http://10.0.2.2:{PORT}/data/v2/)")
    server.serve_forever()


if __name__ == "__main__":
    main()
