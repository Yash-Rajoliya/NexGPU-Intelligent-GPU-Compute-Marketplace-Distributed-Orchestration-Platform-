#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STATE_DIR="${LOCAL_STATE_DIR:-$ROOT_DIR/.local}"
PID_FILE="$STATE_DIR/pids.env"

if [[ ! -f "$PID_FILE" ]]; then
  echo "No active local runtime PID file found at $PID_FILE."
  exit 0
fi

FAILED=0

while IFS='=' read -r name pid; do
  [[ -n "${pid:-}" ]] || continue
  if kill -0 "$pid" 2>/dev/null; then
    echo "==> Stopping $name (PID $pid)"
    kill "$pid" 2>/dev/null || true

    waited=0
    while kill -0 "$pid" 2>/dev/null && (( waited < 50 )); do
      sleep 0.1
      waited=$((waited + 1))
    done

    if kill -0 "$pid" 2>/dev/null; then
      echo "==> Force-killing $name (PID $pid)"
      if ! kill -9 "$pid" 2>/dev/null; then
        echo "ERROR: Failed to stop $name (PID $pid)" >&2
        FAILED=1
      fi
    fi
  else
    echo "INFO: $name (PID $pid) already stopped"
  fi
done < "$PID_FILE"

rm -f "$PID_FILE"

if (( FAILED != 0 )); then
  echo "One or more local services could not be stopped cleanly." >&2
  exit 1
fi

echo "Local development services stopped."