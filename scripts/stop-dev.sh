
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"

command -v docker >/dev/null || {
  echo "ERROR: Docker CLI is required." >&2
  exit 1
}
[[ -f "$COMPOSE_FILE" ]] || {
  echo "ERROR: Compose file not found: $COMPOSE_FILE" >&2
  exit 1
}

echo "==> Stopping development containers (volumes are preserved)"
docker compose -f "$COMPOSE_FILE" stop

echo "Development containers stopped."
