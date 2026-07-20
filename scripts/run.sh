#!/bin/bash
# One-command startup for Sportsball Shop.
# Usage: ./scripts/run.sh [--rebuild] [--reset]
#   --rebuild  force a rebuild of all images (docker compose up --build)
#   --reset    also wipe data volumes first (docker compose down -v)
set -e

cd "$(dirname "$0")/.."

REBUILD=false
RESET=false
for arg in "$@"; do
  case "$arg" in
    --rebuild) REBUILD=true ;;
    --reset) RESET=true ;;
    *) echo "Unknown option: $arg"; exit 1 ;;
  esac
done

echo "🏐 Sportsball Shop — startup"
echo ""

# --- Prerequisite checks ------------------------------------------------
if ! command -v docker &> /dev/null; then
  echo "❌ Docker is not installed or not on PATH. Install Docker first: https://docs.docker.com/get-docker/"
  exit 1
fi

if ! docker compose version &> /dev/null; then
  echo "❌ Docker Compose v2 not found. This script needs 'docker compose' (not the old 'docker-compose')."
  exit 1
fi

if ! docker info &> /dev/null; then
  echo "❌ Docker daemon isn't running. Start Docker Desktop (or the docker service) and try again."
  exit 1
fi

# --- Environment setup ---------------------------------------------------
if [ ! -f .env ]; then
  echo "📄 No .env found — copying .env.example → .env"
  cp .env.example .env
else
  echo "📄 Using existing .env"
fi

# --- Optional reset --------------------------------------------------
if [ "$RESET" = true ]; then
  echo "🗑  Tearing down existing containers and volumes..."
  docker compose down -v
fi

# --- Build + start -----------------------------------------------------
if [ "$REBUILD" = true ]; then
  echo "🔨 Building images and starting stack..."
  docker compose up --build -d
else
  echo "🚀 Starting stack (use --rebuild to force a fresh build)..."
  docker compose up -d
fi

# --- Wait for core services to report healthy --------------------------
echo ""
echo "⏳ Waiting for backend services to become healthy (this can take ~60-90s on first boot)..."

SERVICES=(sportsball-product-service sportsball-order-service sportsball-inventory-service sportsball-notification-service)
MAX_WAIT=180
ELAPSED=0

while true; do
  ALL_HEALTHY=true
  for svc in "${SERVICES[@]}"; do
    status=$(docker inspect --format='{{.State.Health.Status}}' "$svc" 2>/dev/null || echo "missing")
    if [ "$status" != "healthy" ]; then
      ALL_HEALTHY=false
    fi
  done

  if [ "$ALL_HEALTHY" = true ]; then
    echo "✅ All backend services healthy."
    break
  fi

  if [ "$ELAPSED" -ge "$MAX_WAIT" ]; then
    echo "⚠️  Still waiting after ${MAX_WAIT}s — services may still be starting."
    echo "   Check status with: docker compose ps"
    echo "   Check logs with:    docker compose logs -f"
    break
  fi

  sleep 5
  ELAPSED=$((ELAPSED + 5))
  echo "   ...still waiting (${ELAPSED}s elapsed)"
done

# --- Done ----------------------------------------------------------------
echo ""
echo "🏐 Sportsball Shop is up:"
echo ""
echo "   Storefront          http://localhost"
echo "   Kafka UI            http://localhost:8085"
echo "   Grafana             http://localhost:3000"
echo "   Prometheus          http://localhost:9090"
echo ""
echo "   Stop with:  docker compose down"
echo "   Logs with:  docker compose logs -f [service-name]"
echo ""
