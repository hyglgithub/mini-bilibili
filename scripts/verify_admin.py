"""Admin service auth and stats verification (port 8080)."""
import json
import os
import urllib.error
import urllib.request

WEB = os.environ.get("WEB_BASE", "http://127.0.0.1:8081")
ADMIN = os.environ.get("ADMIN_BASE", "http://127.0.0.1:8080")


def req(base, method, path, token=None):
    headers = {"Authorization": "Bearer " + token} if token else {}
    r = urllib.request.Request(base + path, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=15) as resp:
            return resp.status, json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode())


_, login = req(WEB, "POST", "/api/v1/auth/login?username=admin&password=123456")
token = (login.get("data") or {}).get("token")
assert token, f"login failed: {login}"

status, body = req(ADMIN, "GET", "/api/v1/admin/overview", token)
assert status == 200 and set(body) == {"code", "msg", "data"} and body["code"] == 200, (status, body)
assert set(body["data"]) == {"users", "videos", "comments", "collections"}, body
print("[PASS] 管理端统计接口（video:list 权限）")

for label, headers_token in [("匿名访问", None), ("非法 token", "invalid.jwt.token")]:
    status, body = req(ADMIN, "GET", "/api/v1/admin/overview", headers_token)
    assert body.get("code") == 401 and set(body) == {"code", "msg", "data"}, (label, status, body)
    print(f"[PASS] {label}被拒绝: code=401")

print("\n管理端验证: 3 通过, 0 失败")
