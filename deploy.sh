#!/bin/bash
# ============================================================
# deploy.sh - Full deployment script for my-blog
# Usage:
#   ./deploy.sh              # Build + deploy JAR (prod profile)
#   ./deploy.sh dev          # Build + deploy with dev profile
#   ./deploy.sh docker       # Build + deploy via docker-compose
#   ./deploy.sh rollback     # Rollback to previous version
# ============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_NAME="my-blog"
BACKUP_DIR="${SCRIPT_DIR}/backup"
PROFILE="${1:-prod}"
MAVEN_PROFILE="${PROFILE}"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)

echo "============================================================"
echo "  ${APP_NAME} Deployment"
echo "  Profile: ${PROFILE}"
echo "  Time:    $(date)"
echo "============================================================"

# ---- Docker deployment mode ----
if [ "$1" = "docker" ]; then
    echo ""
    echo "[STEP 1/3] Building Docker image..."
    cd "${SCRIPT_DIR}"
    docker-compose build --no-cache

    echo ""
    echo "[STEP 2/3] Stopping existing services..."
    docker-compose down

    echo ""
    echo "[STEP 3/3] Starting services..."
    docker-compose up -d

    echo ""
    echo "[INFO] Waiting for services to be healthy..."
    sleep 10
    docker-compose ps
    echo ""
    echo "[INFO] Deployment complete!"
    exit 0
fi

# ---- Rollback mode ----
if [ "$1" = "rollback" ]; then
    LATEST_BACKUP=$(ls -t "${BACKUP_DIR}"/*.jar 2>/dev/null | head -1)
    if [ -z "${LATEST_BACKUP}" ]; then
        echo "[ERROR] No backup found in ${BACKUP_DIR}"
        exit 1
    fi
    echo "[INFO] Rolling back to: ${LATEST_BACKUP}"
    bash "${SCRIPT_DIR}/stop.sh"
    cp "${LATEST_BACKUP}" "${SCRIPT_DIR}/target/${APP_NAME}.jar"
    bash "${SCRIPT_DIR}/start.sh" "${PROFILE}"
    echo "[INFO] Rollback complete!"
    exit 0
fi

# ---- JAR deployment mode ----

# Step 1: Build
echo ""
echo "[STEP 1/4] Building project (profile: ${MAVEN_PROFILE})..."
cd "${SCRIPT_DIR}"
mvn clean package -P "${MAVEN_PROFILE}" -B

JAR_FILE="${SCRIPT_DIR}/target/${APP_NAME}.jar"
if [ ! -f "${JAR_FILE}" ]; then
    echo "[ERROR] Build failed: JAR not found at ${JAR_FILE}"
    exit 1
fi
echo "[INFO] Build successful."

# Step 2: Backup current version
echo ""
echo "[STEP 2/4] Backing up current version..."
mkdir -p "${BACKUP_DIR}"
if [ -f "${JAR_FILE}" ]; then
    BACKUP_FILE="${BACKUP_DIR}/${APP_NAME}_${TIMESTAMP}.jar"
    cp "${JAR_FILE}" "${BACKUP_FILE}" 2>/dev/null && \
        echo "[INFO] Backup created: ${BACKUP_FILE}" || \
        echo "[WARN] No existing JAR to backup (first deployment)."
fi

# Step 3: Stop existing instance
echo ""
echo "[STEP 3/4] Stopping existing instance..."
bash "${SCRIPT_DIR}/stop.sh"

# Step 4: Start new instance
echo ""
echo "[STEP 4/4] Starting new instance..."
bash "${SCRIPT_DIR}/start.sh" "${PROFILE}"

echo ""
echo "============================================================"
echo "  Deployment complete!"
echo "  Profile: ${PROFILE}"
echo "  JAR:     ${JAR_FILE}"
echo "============================================================"
