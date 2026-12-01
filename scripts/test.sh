#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

FAILED=0
HAS_MAVEN=0
HAS_GO=0
HAS_NPM=0

for dir in services/* "runtimes/kubernetes-scheduler"; do
  if [[ -d "$dir" && -f "$dir/pom.xml" ]]; then
    HAS_MAVEN=1
    break
  fi
done

if [[ -f "agents/provider-agent/go.mod" ]]; then
  HAS_GO=1
fi

for app in apps/*; do
  if [[ -d "$app" && -f "$app/package.json" ]]; then
    HAS_NPM=1
    break
  fi
done

if (( HAS_MAVEN == 1 )) && ! command -v mvn >/dev/null 2>&1; then
  echo "ERROR: Maven is required." >&2
  exit 1
fi

if (( HAS_GO == 1 )) && ! command -v go >/dev/null 2>&1; then
  echo "ERROR: Go is required." >&2
  exit 1
fi

if (( HAS_NPM == 1 )) && ! command -v npm >/dev/null 2>&1; then
  echo "ERROR: npm is required for frontend tests." >&2
  exit 1
fi

run_step() {
  local label="$1"
  shift
  echo
  echo "==> $label"
  if "$@"; then
    echo "PASS: $label"
  else
    echo "FAIL: $label" >&2
    FAILED=1
  fi
}

for dir in services/* "runtimes/kubernetes-scheduler"; do
  [[ -d "$dir" && -f "$dir/pom.xml" ]] || continue
  run_step "Maven tests: $dir" bash -c 'cd "$1" && mvn -B test' _ "$dir"
done

if (( HAS_GO == 1 )); then
  run_step "Provider agent Go tests" \
    bash -c 'cd "$1" && go test ./...' _ "agents/provider-agent"
fi

if [[ -f "services/prediction-service/pyproject.toml" ]]; then
  if command -v uv >/dev/null 2>&1; then
    run_step "Prediction service Python tests" \
      bash -c 'cd "$1" && uv run pytest' _ "services/prediction-service"
  elif command -v pytest >/dev/null 2>&1; then
    run_step "Prediction service Python tests" \
      bash -c 'cd "$1" && pytest' _ "services/prediction-service"
  else
    echo "SKIP: pytest/uv not installed"
  fi
fi

if [[ -d "simulator" ]]; then
  if command -v pytest >/dev/null 2>&1; then
    run_step "Simulator Python tests" \
      bash -c 'cd "$1" && pytest -q tests/unit' _ "simulator"
  else
    echo "SKIP: pytest not installed for simulator"
  fi
fi

for app in apps/*; do
  [[ -d "$app" && -f "$app/package.json" ]] || continue
  run_step "Frontend tests: $app" \
    bash -c 'cd "$1" && npm test -- --run' _ "$app"
done

if (( FAILED != 0 )); then
  echo "One or more test steps failed." >&2
  exit 1
fi

echo "All discovered test steps passed."