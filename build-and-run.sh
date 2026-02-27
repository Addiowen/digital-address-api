#!/bin/bash
# ─────────────────────────────────────────────────────────────
# build-and-run.sh
# Builds the API jar and React frontend locally, then starts
# all services via Docker Compose.
# ─────────────────────────────────────────────────────────────
set -e  # exit on any error

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║   Digital Address Kenya — Local Build    ║"
echo "╚══════════════════════════════════════════╝"
echo ""

# ── Step 1: Build Spring Boot jar ──────────────────────────
echo "▶ Step 1/3 — Building Spring Boot API (this takes ~2 min first time)..."
cd "$ROOT_DIR"
mvn clean package -DskipTests -q
echo "  ✅ JAR built: target/digital-address-api.jar"

# ── Step 2: Build React frontend ───────────────────────────
echo ""
echo "▶ Step 2/3 — Building React admin portal..."
cd "$ROOT_DIR/frontend"
npm install --silent
npm run build --silent
echo "  ✅ React build complete: frontend/build/"

# ── Step 3: Docker Compose up ──────────────────────────────
echo ""
echo "▶ Step 3/3 — Starting Docker services..."
cd "$ROOT_DIR/docker"
docker-compose up -d --build

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║           All services running!          ║"
echo "╠══════════════════════════════════════════╣"
echo "║  API:        http://localhost:8080       ║"
echo "║  Swagger:    http://localhost:8080/      ║"
echo "║              swagger-ui.html            ║"
echo "║  Health:     http://localhost:8080/      ║"
echo "║              actuator/health            ║"
echo "║  Admin UI:   http://localhost:3000       ║"
echo "╚══════════════════════════════════════════╝"
echo ""
echo "Logs: cd docker && docker-compose logs -f api"
echo "Stop: cd docker && docker-compose down"
