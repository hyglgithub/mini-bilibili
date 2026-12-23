#!/usr/bin/env bash
# BiLike 回归门禁：构建 + 可执行规范契约测试 + 冒烟 + 唯一路由契约 + 核心接口
# 用法：
#   bash scripts/verify.sh                 # 全量（含 mvn clean install）
#   SKIP_BUILD=1 bash scripts/verify.sh     # 仅验证已启动的服务
set -eo pipefail

cd "$(dirname "$0")/.."

if [ "${SKIP_BUILD:-0}" != "1" ]; then
  SETTINGS="-s workspace/refactor/settings-public.xml"
  [ -f workspace/refactor/settings-public.xml ] || SETTINGS=""
  echo "== 1/4 Maven 构建与单元测试 =="
  mvn $SETTINGS clean install
fi

echo "== 2/4 冒烟验证 =="
bash scripts/smoke.sh

echo "== 3/4 唯一 /api/v1 路由与认证契约验证 =="
python scripts/verify_routes.py

echo "== 4/4 核心接口验证 =="
python scripts/verify_core.py

echo "== 5/5 管理端权限与统计验证 =="
python scripts/verify_admin.py

echo "全部回归门禁通过"
