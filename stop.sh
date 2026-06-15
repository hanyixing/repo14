#!/usr/bin/env bash
# ===================================================================
# 停止 my-blog 全部服务
#   默认：停止并移除容器/网络，保留数据卷（MySQL 数据不丢失）
#   传入 -v / --volumes 同时删除数据卷（会清空数据库，谨慎使用）
# ===================================================================
set -euo pipefail
cd "$(dirname "$0")"

if docker compose version >/dev/null 2>&1; then
  DC="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  DC="docker-compose"
else
  echo "[ERROR] 未检测到 docker compose / docker-compose，请先安装 Docker。" >&2
  exit 1
fi

if [ "${1:-}" = "-v" ] || [ "${1:-}" = "--volumes" ]; then
  echo "[WARN] 将同时删除数据卷，MySQL 数据会被清空！"
  $DC down --volumes
else
  echo "[INFO] 正在停止服务（保留数据卷）..."
  $DC down
fi

echo "[INFO] 已停止。"
