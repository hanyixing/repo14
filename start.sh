#!/bin/bash
# ============================================================
# start.sh - Start the my-blog application
# Usage:
#   ./start.sh              # Start with default (prod) profile
#   ./start.sh dev          # Start with dev profile
#   ./start.sh docker       # Start via docker-compose
# ============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_NAME="my-blog"
JAR_FILE="${SCRIPT_DIR}/target/${APP_NAME}.jar"
LOG_DIR="/var/log/${APP_NAME}"
PID_FILE="${SCRIPT_DIR}/${APP_NAME}.pid"
PROFILE="${1:-prod}"

# ---- Docker mode ----
if [ "$1" = "docker" ]; then
    echo "[INFO] Starting services via docker-compose..."
    cd "${SCRIPT_DIR}"
    docker-compose up -d
    echo "[INFO] Services started. Checking status..."
    docker-compose ps
    exit 0
fi

# ---- JAR mode ----
# Check if JAR exists
if [ ! -f "${JAR_FILE}" ]; then
    echo "[ERROR] JAR file not found: ${JAR_FILE}"
    echo "[INFO]  Please build first: mvn clean package -P ${PROFILE}"
    exit 1
fi

# Check if already running
if [ -f "${PID_FILE}" ]; then
    PID=$(cat "${PID_FILE}")
    if kill -0 "${PID}" 2>/dev/null; then
        echo "[WARN] ${APP_NAME} is already running (PID: ${PID})"
        exit 0
    else
        echo "[INFO] Stale PID file found, removing..."
        rm -f "${PID_FILE}"
    fi
fi

# Create log directory
mkdir -p "${LOG_DIR}" 2>/dev/null || true

# JVM options
JAVA_OPTS="-Xms256m -Xmx512m"
JAVA_OPTS="${JAVA_OPTS} -XX:+UseG1GC"
JAVA_OPTS="${JAVA_OPTS} -XX:+HeapDumpOnOutOfMemoryError"
JAVA_OPTS="${JAVA_OPTS} -XX:HeapDumpPath=${LOG_DIR}/"
JAVA_OPTS="${JAVA_OPTS} -Djava.security.egd=file:/dev/./urandom"

echo "[INFO] Starting ${APP_NAME} with profile: ${PROFILE}"
echo "[INFO] JAVA_OPTS: ${JAVA_OPTS}"

nohup java ${JAVA_OPTS} \
    -jar "${JAR_FILE}" \
    --spring.profiles.active="${PROFILE}" \
    > "${LOG_DIR}/startup.log" 2>&1 &

PID=$!
echo "${PID}" > "${PID_FILE}"

# Wait for startup
echo "[INFO] Waiting for ${APP_NAME} to start (PID: ${PID})..."
for i in $(seq 1 60); do
    if curl -sf http://localhost:28083/ > /dev/null 2>&1; then
        echo "[INFO] ${APP_NAME} started successfully!"
        echo "[INFO] PID: ${PID}"
        echo "[INFO] Profile: ${PROFILE}"
        echo "[INFO] URL: http://localhost:28083/"
        exit 0
    fi
    sleep 2
done

echo "[WARN] ${APP_NAME} may not have started properly. Check logs:"
echo "       tail -f ${LOG_DIR}/startup.log"
