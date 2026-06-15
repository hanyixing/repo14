#!/bin/bash
# ============================================================
# stop.sh - Stop the my-blog application
# Usage:
#   ./stop.sh              # Stop JAR-based deployment
#   ./stop.sh docker       # Stop docker-compose services
#   ./stop.sh force        # Force kill
# ============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_NAME="my-blog"
PID_FILE="${SCRIPT_DIR}/${APP_NAME}.pid"

# ---- Docker mode ----
if [ "$1" = "docker" ]; then
    echo "[INFO] Stopping docker-compose services..."
    cd "${SCRIPT_DIR}"
    docker-compose down
    echo "[INFO] Docker services stopped."
    exit 0
fi

# ---- JAR mode ----
stop_by_pid() {
    local pid=$1
    local force=${2:-false}

    if ! kill -0 "${pid}" 2>/dev/null; then
        echo "[INFO] Process ${pid} is not running."
        return 0
    fi

    if [ "${force}" = "true" ]; then
        echo "[INFO] Force killing ${APP_NAME} (PID: ${pid})..."
        kill -9 "${pid}" 2>/dev/null || true
    else
        echo "[INFO] Gracefully stopping ${APP_NAME} (PID: ${pid})..."
        kill "${pid}" 2>/dev/null || true

        # Wait for graceful shutdown (30s)
        for i in $(seq 1 30); do
            if ! kill -0 "${pid}" 2>/dev/null; then
                echo "[INFO] ${APP_NAME} stopped successfully."
                return 0
            fi
            sleep 1
        done

        echo "[WARN] Graceful shutdown timed out, force killing..."
        kill -9 "${pid}" 2>/dev/null || true
    fi
}

FORCE=false
if [ "$1" = "force" ]; then
    FORCE=true
fi

# Try PID file first
if [ -f "${PID_FILE}" ]; then
    PID=$(cat "${PID_FILE}")
    stop_by_pid "${PID}" "${FORCE}"
    rm -f "${PID_FILE}"
    echo "[INFO] ${APP_NAME} stopped."
    exit 0
fi

# Fallback: find process by jar name
PID=$(pgrep -f "${APP_NAME}.jar" 2>/dev/null || true)
if [ -n "${PID}" ]; then
    stop_by_pid "${PID}" "${FORCE}"
    echo "[INFO] ${APP_NAME} stopped (PID: ${PID})."
    exit 0
fi

echo "[INFO] ${APP_NAME} is not running."
