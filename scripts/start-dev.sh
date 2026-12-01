
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"
WAIT_FOR_HEALTH="${WAIT_FOR_HEALTH:-1}"

command -v docker >/dev/null || {
  echo "ERROR: Docker CLI is required." >&2
  exit 1
}
docker info >/dev/null 2>&1 || {
  echo "ERROR: Docker daemon is not available." >&2
  exit 1
}
[[ -f "$COMPOSE_FILE" ]] || {
  echo "ERROR: Compose file not found: $COMPOSE_FILE" >&2
  exit 1
}

echo "==> Validating Compose configuration"
docker compose -f "$COMPOSE_FILE" config --quiet

echo "==> Starting development environment"
docker compose -f "$COMPOSE_FILE" up -d --build

if [[ "$WAIT_FOR_HEALTH" == "1" ]]; then
  echo "==> Waiting for containers to settle"
  deadline=$((SECONDS + ${HEALTH_TIMEOUT_SECONDS:-120}))

  while (( SECONDS < deadline )); do
    unhealthy="$(docker compose -f "$COMPOSE_FILE" ps --format json |
      python3 -c '
import json,sys
raw=sys.stdin.read().strip()
if not raw: raise SystemExit(0)
try:
    data=json.loads(raw)
    if isinstance(data, dict): data=[data]
    for item in data:
        health=item.get("Health", item.get("health", ""))
        state=item.get("State", item.get("state", ""))
        if health == "unhealthy" or state == "exited":
            print(item.get("Name", item.get("name", "unknown")))
except Exception:
    pass
' || true)"

    if [[ -n "$unhealthy" ]]; then
      echo "ERROR: unhealthy or exited containers detected:" >&2
      echo "$unhealthy" >&2
      docker compose -f "$COMPOSE_FILE" ps
      exit 1
    fi

    running="$(docker compose -f "$COMPOSE_FILE" ps --status running -q)"
    total="$(docker compose -f "$COMPOSE_FILE" ps -q)"
    if [[ -n "$running" && "$(wc -l <<< "$running")" -eq "$(wc -l <<< "$total")" ]]; then
      break
    fi
    sleep 3
  done
fi

docker compose -f "$COMPOSE_FILE" ps
echo "Development environment start command completed."
