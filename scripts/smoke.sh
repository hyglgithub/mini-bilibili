#!/usr/bin/env bash
# 冒烟验证：唯一 /api/v1 契约与 {code,msg,data} 响应体
# 用法：BASE=http://127.0.0.1:8081 bash scripts/smoke.sh
set -uo pipefail

BASE="${BASE:-http://127.0.0.1:8081}"
USER="${SMOKE_USER:-admin}"
PASS="${SMOKE_PASS:-123456}"
fail=0

pass() { echo "[PASS] $1"; }
failmsg() { echo "[FAIL] $1 -> $2"; fail=$((fail+1)); }

assert_ok() {
  if python -c '
import sys, json
d = json.loads(sys.argv[1])
sys.exit(0 if set(d) == {"code","msg","data"} and d["code"] == 200 and d["data"] is not None else 1)
' "$2"; then pass "$1"; else failmsg "$1" "$2"; fi
}

assert_records() {
  if python -c '
import sys, json
d = json.loads(sys.argv[1])
recs = (d.get("data") or {}).get("records") or []
sys.exit(0 if set(d) == {"code","msg","data"} and d["code"] == 200 and len(recs) >= int(sys.argv[2]) else 1)
' "$2" "$3"; then pass "$1"; else failmsg "$1" "$2"; fi
}

echo "== 冒烟测试 $BASE =="

login=$(curl -sS --max-time 15 -X POST "$BASE/api/v1/auth/login?username=$USER&password=$PASS" || true)
assert_ok "登录接口" "$login"
TOKEN=$(echo "$login" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
if [ -n "$TOKEN" ]; then pass "登录拿到 token"; else failmsg "登录拿 token" "$login"; fi
AUTH="Authorization: Bearer $TOKEN"

page=$(curl -sS --max-time 15 "$BASE/api/v1/videos/page?pageNo=1&pageSize=10" -H "$AUTH" || true)
assert_records "GET /api/v1/videos/page?pageNo=1&pageSize=10" "$page" 10

detail=$(curl -sS --max-time 15 "$BASE/api/v1/videos/1" -H "$AUTH" || true)
assert_ok "GET /api/v1/videos/1" "$detail"

comments=$(curl -sS --max-time 15 "$BASE/api/v1/comments/page?videoId=1" -H "$AUTH" || true)
assert_records "GET /api/v1/comments/page?videoId=1" "$comments" 1

DOC_USER="${DOC_USER:-admin}"
DOC_PASS="${DOC_PASS:-123456}"
doc_code=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 15 -u "$DOC_USER:$DOC_PASS" "$BASE/doc.html" || true)
if [ "$doc_code" = "200" ]; then pass "文档页 doc.html"; else failmsg "文档页" "HTTP $doc_code"; fi

web_body=$(curl -sS --max-time 15 "$BASE/" || true)
if echo "$web_body" | grep -q "<!DOCTYPE html>"; then pass "前端首页（匿名 HTML）"; else failmsg "前端首页" "${web_body:0:120}"; fi

if [ "$fail" -gt 0 ]; then echo "失败 $fail 项"; exit 1; fi
echo "全部通过"
