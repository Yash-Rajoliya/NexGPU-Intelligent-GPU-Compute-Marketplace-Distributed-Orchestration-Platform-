#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STATE_DIR="${LOCAL_STATE_DIR:-$ROOT_DIR/.local}"
PID_FILE="$STATE_DIR/pids.env"
LOG_DIR="$STATE_DIR/logs"

mkdir -p "$LOG_DIR"

if [[ -f "$PID_FILE" ]]; then
  echo "ERROR: Local runtime state already exists at $PID_FILE. Run scripts/stop-local.sh first." >&2
  exit 1
fi

if [[ "${RUN_MIGRATIONS:-0}" == "1" ]]; then
  "$ROOT_DIR/scripts/migrate-db.sh"
fi

if [[ "${RUN_SEEDS:-0}" == "1" ]]; then
  "$ROOT_DIR/scripts/seed-db.sh"
fi

started_any=0
: > "$PID_FILE"

start_process() {
  local name="$1"
  local workdir="$2"
  shift 2

  [[ -d "$workdir" ]] || {
    echo "SKIP: $name (directory missing: $workdir)"
    return 0
  }

  local log_file="$LOG_DIR/${name}.log"
  echo "==> Starting $name (logs: $log_file)"
  (
    cd "$workdir"
    nohup "$@" >"$log_file" 2>&1 &
    local pid=$!
    sleep 0.2
    if kill -0 "$pid" 2>/dev/null; then
      printf '%s=%s\n' "$name" "$pid"
    else
      echo "ERROR: $name exited immediately; see $log_file" >&2
      exit 1
    fi
  ) >> "$PID_FILE"
  started_any=1
}

if [[ -f "$ROOT_DIR/services/prediction-service/pyproject.toml" ]]; then
  if command -v uv >/dev/null 2>&1; then
    start_process "prediction-service" "$ROOT_DIR/services/prediction-service" \
      uv run uvicorn app.main:app --host "${PREDICTION_HOST:-127.0.0.1}" --port "${PREDICTION_PORT:-8081}"
  elif command -v uvicorn >/dev/null 2>&1; then
    start_process "prediction-service" "$ROOT_DIR/services/prediction-service" \
      uvicorn app.main:app --host "${PREDICTION_HOST:-127.0.0.1}" --port "${PREDICTION_PORT:-8081}"
  else
    echo "SKIP: prediction-service (neither uv nor uvicorn found)"
  fi
fi

if [[ -f "$ROOT_DIR/apps/web-console/package.json" ]] && command -v npm >/dev/null 2>&1; then
  start_process "web-console" "$ROOT_DIR/apps/web-console" \
    npm run dev -- --host "${WEB_HOST:-127.0.0.1}" --port "${WEB_PORT:-3000}"
fi

if (( started_any == 0 )); then
  rm -f "$PID_FILE"
  echo "No local background services were started."
  exit 0
fi

echo "Local development services started. State stored in $PID_FILE."