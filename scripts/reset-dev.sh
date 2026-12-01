
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"

if [[ "${CONFIRM_RESET:-}" != "yes" ]]; then
  cat >&2 <<'EOF'
Refusing to reset the development environment.

This operation removes Compose containers and named/anonymous volumes,
which may permanently delete local databases and test data.

To confirm, run:
  CONFIRM_RESET=yes ./scripts/reset-dev.sh
EOF
  exit 2
fi

command -v docker >/dev/null || {
  echo "ERROR: Docker CLI is required." >&2
  exit 1
}
[[ -f "$COMPOSE_FILE" ]] || {
  echo "ERROR: Compose file not found: $COMPOSE_FILE" >&2
  exit 1
}

docker compose -f "$COMPOSE_FILE" down --volumes --remove-orphans

echo "Development environment reset completed."
