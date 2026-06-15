#!/usr/bin/env bash
# ===================================================================
# 部署 my-blog：构建镜像并滚动重启服务
#   - 设置 GIT_PULL=true 可在部署前拉取最新代码（默认不拉取，避免覆盖本地改动）
#   用法：  ./deploy.sh           # 用当前代码重新构建并部署
#          GIT_PULL=true ./deploy.sh  # 先 git pull 再部署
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

# 首次部署自动生成 .env
if [ ! -f .env ] && [ -f .env.example ]; then
  echo "[INFO] 未找到 .env，已从 .env.example 生成，请按需修改后重新部署。"
  cp .env.example .env
fi

# 可选：拉取最新代码
if [ "${GIT_PULL:-false}" = "true" ]; then
  echo "[INFO] 拉取最新代码 (git pull --ff-only)..."
  git pull --ff-only
fi

echo "[INFO] 构建镜像..."
$DC build --pull

echo "[INFO] 滚动重启服务..."
$DC up -d

echo "[INFO] 清理悬空镜像..."
docker image prune -f >/dev/null 2>&1 || true

echo "[INFO] 当前服务状态："
$DC ps

echo "[INFO] 部署完成。查看应用日志： $DC logs -f blog"
