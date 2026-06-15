#!/usr/bin/env bash
# ===================================================================
# 启动 my-blog 全部服务（MySQL + 博客应用）
# ===================================================================
set -euo pipefail
cd "$(dirname "$0")"

# 兼容 docker compose (v2) 与 docker-compose (v1)
if docker compose version >/dev/null 2>&1; then
  DC="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  DC="docker-compose"
else
  echo "[ERROR] 未检测到 docker compose / docker-compose，请先安装 Docker。" >&2
  exit 1
fi

# 首次运行自动生成 .env
if [ ! -f .env ] && [ -f .env.example ]; then
  echo "[INFO] 未找到 .env，已从 .env.example 生成，请按需修改。"
  cp .env.example .env
fi

echo "[INFO] 正在启动服务..."
$DC up -d

echo "[INFO] 当前服务状态："
$DC ps

echo "[INFO] 启动完成。查看应用日志： $DC logs -f blog"
