"""强制唯一 /api 路由契约：规范路径可用、历史路径与版本前缀不可用、响应与认证头唯一。"""
import json
import os
import urllib.error
import urllib.request

BASE = os.environ.get("BASE", "http://127.0.0.1:8081")


def req(method, path, token=None, headers=None):
    h = dict(headers or {})
    if token:
        h["Authorization"] = "Bearer " + token
    r = urllib.request.Request(BASE + path, headers=h, method=method)
    try:
        with urllib.request.urlopen(r, timeout=15) as resp:
            return resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode(errors="replace")


def as_json(raw):
    try:
        return json.loads(raw)
    except json.JSONDecodeError:
        return None


status, raw = req("POST", "/api/auth/login?username=admin&password=123456")
login = as_json(raw)
assert status == 200 and set(login or {}) == {"code", "msg", "data"} and login["code"] == 200, (status, raw)
token = login["data"]["token"]
print("[PASS] 规范登录与唯一响应字段 {code,msg,data}")

CANONICAL = [
    ("GET", "/api/videos/page?pageNo=1&pageSize=10"),
    ("GET", "/api/videos/1"),
    ("GET", "/api/videos/batch/1,2"),
    ("GET", "/api/videos/operation/1"),
    ("GET", "/api/comments/page?videoId=1"),
    ("GET", "/api/collections/list"),
    ("GET", "/api/video-sections/list"),
    ("GET", "/api/video-statuses/list"),
    ("GET", "/api/video-tags/list"),
    ("GET", "/api/video-types/list"),
    ("GET", "/api/discovery/hot-videos/push"),
    ("GET", "/api/discovery/hot-videos/rank"),
    ("GET", "/api/discovery/recommendations/1"),
    ("GET", "/api/user-action-records/1"),
    ("GET", "/api/products/list"),
    ("GET", "/api/hello"),
]

LEGACY = [
    ("POST", "/login/name?username=admin&password=123456"),
    ("GET", "/video/page?pageNo=1&pageSize=10"),
    ("POST", "/video/page"),
    ("GET", "/video/1"),
    ("GET", "/video/batch/1,2"),
    ("GET", "/video/operation/1"),
    ("GET", "/video-comments/page?videoId=1"),
    ("GET", "/video-collections/list"),
    ("GET", "/video-section/list"),
    ("GET", "/video-status/list"),
    ("GET", "/video-tags/list"),
    ("GET", "/video-type/list"),
    ("GET", "/api/hot-videos/push"),
    ("GET", "/api/hot-videos/rank"),
    ("GET", "/api/recommendations/1"),
    ("GET", "/user-action-records/1"),
    ("GET", "/product/list"),
    ("GET", "/hello"),
    ("GET", "/oss_sts/getOssSts_image?type=avatar&suffix=jpg"),
    ("POST", "/api/v1/auth/login?username=admin&password=123456"),
    ("GET", "/api/v1/videos/page?pageNo=1&pageSize=10"),
    ("GET", "/api/v1/hello"),
]

for method, path in CANONICAL:
    status, raw = req(method, path, token)
    body = as_json(raw)
    ok = status == 200 and (not isinstance(body, dict) or "code" not in body or
                            (set(body) == {"code", "msg", "data"} and body["code"] == 200))
    assert ok, (method, path, status, raw[:200])
    print(f"[PASS] 规范路径 {method} {path}")

for method, path in LEGACY:
    status, raw = req(method, path, token)
    body = as_json(raw)
    assert not (status == 200 and isinstance(body, dict) and body.get("code") == 200), (method, path, status, raw[:200])
    print(f"[PASS] 旧路径已拒绝 {method} {path}")

status, raw = req("GET", "/api/collections/list", headers={"token": token})
assert as_json(raw).get("code") == 401, (status, raw[:200])
print("[PASS] 旧 token 头已拒绝")

print(f"\n唯一契约验证: {1 + len(CANONICAL) + len(LEGACY) + 1} 通过, 0 失败")
