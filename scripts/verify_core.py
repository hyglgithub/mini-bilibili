"""5-module core endpoint verification (read-only + non-destructive)."""
import base64
import json
import os
import re
import time
import urllib.error
import urllib.request
from pathlib import Path

BASE = os.environ.get("BASE", "http://127.0.0.1:8081")
LOG = Path(__file__).resolve().parent.parent / "web/logs/slf4j-SpringTest.log"
CODE_RE = re.compile(r"收件人=test@example\.com, 主题=验证码, 内容=您的验证码为：(\d{6})")


def latest_code():
    if not LOG.exists():
        return None
    raw = LOG.read_bytes()
    for encoding in ("gb18030", "utf-8"):
        try:
            codes = CODE_RE.findall(raw.decode(encoding))
            if codes:
                return codes[-1]
        except UnicodeDecodeError:
            continue
    return None


def call(method, path, token=None, body=None, basic=None):
    data = json.dumps(body).encode() if body is not None else None
    headers = {}
    if token:
        headers["Authorization"] = "Bearer " + token
    if basic:
        headers["Authorization"] = "Basic " + base64.b64encode(basic.encode()).decode()
    if data:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            raw = r.read().decode(errors="replace")
            try:
                return r.status, json.loads(raw)
            except Exception:
                return r.status, raw
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode(errors="replace")
    except Exception as e:
        return 0, str(e)


passed = 0
failed = []


def check(name, method, path, expect_json=True, **kw):
    global passed
    code, body = call(method, path, **kw)
    ok = code == 200 and (not expect_json or (
        isinstance(body, (dict, list)) and
        (not isinstance(body, dict) or "code" not in body or
         (set(body) == {"code", "msg", "data"} and body.get("code") == 200))))
    if ok:
        passed += 1
        print(f"[PASS] {name} ({path})")
    else:
        failed.append((name, code, str(body)[:200]))
        print(f"[FAIL] {name} ({path}) -> {code} {str(body)[:160]}")


_, login = call("POST", "/api/v1/auth/login?username=admin&password=123456")
token = (login.get("data") or {}).get("token") if isinstance(login, dict) else None
assert token, f"login failed: {login}"
check("账号登录", "POST", "/api/v1/auth/login?username=admin&password=123456", expect_json=False)

for name, path in [
    # hello 返回纯文本，不按 JSON 校验

    ("视频分页", "/api/v1/videos/page?pageNo=1&pageSize=10"),
    ("视频详情", "/api/v1/videos/1"),
    ("视频批量", "/api/v1/videos/batch/1,2"),
    ("评论分页", "/api/v1/comments/page?videoId=1"),
    ("评论详情", "/api/v1/comments/1"),
    ("收藏夹列表", "/api/v1/collections/list"),
    ("视频分区", "/api/v1/video-sections/list"),
    ("视频状态", "/api/v1/video-statuses/list"),
    ("视频标签", "/api/v1/video-tags/list"),
    ("视频类型", "/api/v1/video-types/list"),
    ("热门推送", "/api/v1/discovery/hot-videos/push"),
    ("热门排行", "/api/v1/discovery/hot-videos/rank"),
    ("个性化推荐", "/api/v1/discovery/recommendations/1"),
    ("用户行为记录", "/api/v1/user-action-records/1"),
    ("产品列表", "/api/v1/products/list"),
    ("视频操作状态", "/api/v1/videos/operation/1"),
]:
    check(name, "GET", path, token=token)

check("hello", "GET", "/api/v1/hello", expect_json=False, token=token)
check("首次观看(重复调用受业务限制)", "GET", "/api/v1/videos/first-view", expect_json=False, token=token)
previous_code = latest_code()
check("验证码(限频受业务限制)", "GET", "/api/v1/auth/email-code?email=test@example.com", expect_json=False, token=token)
code = None
for _ in range(20):
    code = latest_code()
    if code and (previous_code is None or code != previous_code):
        break
    time.sleep(0.2)
code = code or previous_code
assert code, "no verification code found in application log"
check("文档页", "GET", "/doc.html", expect_json=False, basic="admin:123456")
check("前端首页", "GET", "/", expect_json=False, token=token)
check("POST 验证码校验", "POST", f"/api/v1/auth/verify-email-code?email=test@example.com&code={code}", token=token)

print(f"\n结果: {passed} 通过, {len(failed)} 失败")
for f in failed:
    print("  ", f)
raise SystemExit(1 if failed else 0)
