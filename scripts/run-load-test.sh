#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOAD_DIR="${LOAD_TEST_DIR:-$ROOT_DIR/tests/load}"
RESULTS_DIR="${LOAD_RESULTS_DIR:-$ROOT_DIR/.local/load-test}"
TARGET_URL="${TARGET_URL:-http://127.0.0.1:8080}"
VUS="${VUS:-25}"
DURATION="${DURATION:-30s}"

mkdir -p "$RESULTS_DIR"

if command -v k6 >/dev/null 2>&1; then
  script_path="${K6_SCRIPT:-$LOAD_DIR/k6.js}"
  [[ -f "$script_path" ]] || {
    echo "ERROR: k6 script not found: $script_path" >&2
    exit 1
  }
  echo "==> Running k6 load test against $TARGET_URL (VUs: $VUS, duration: $DURATION)"
  k6 run \
    --vus "$VUS" \
    --duration "$DURATION" \
    -e "TARGET_URL=$TARGET_URL" \
    --summary-export "$RESULTS_DIR/k6-summary.json" \
    "$script_path"
elif command -v hey >/dev/null 2>&1; then
  echo "==> Running hey load test against $TARGET_URL (concurrency: $VUS, duration: $DURATION)"
  hey -c "$VUS" -z "$DURATION" "$TARGET_URL" | tee "$RESULTS_DIR/hey-report.txt"
else
  echo "ERROR: Install k6 or hey to execute load tests." >&2
  exit 1
fi

echo "Load test completed. Artifacts saved in $RESULTS_DIR."