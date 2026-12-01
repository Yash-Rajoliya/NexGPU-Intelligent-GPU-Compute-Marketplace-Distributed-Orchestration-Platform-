
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

FAILED=0

run_step() {
  local label="$1"
  shift
  echo
  echo "==> $label"
  if "$@"; then
    echo "PASS: $label"
  else
    echo "FAIL: $label"
    FAILED=1
  fi
}

for dir in services/* runtimes/kubernetes-scheduler; do
  [[ -f "$dir/pom.xml" ]] || continue
  if command -v mvn >/dev/null; then
    run_step "Maven tests: $dir" bash -c \
      'cd "$1" && mvn -B test' _ "$dir"
  else
    echo "ERROR: Maven is required." >&2
    exit 1
  fi
done

if [[ -f agents/provider-agent/go.mod ]]; then
  command -v go >/dev/null || {
    echo "ERROR: Go is required." >&2
    exit 1
  }
  run_step "Provider agent Go tests" \
    bash -c 'cd agents/provider-agent && go test ./...'
fi

if [[ -f services/prediction-service/pyproject.toml ]]; then
  if command -v uv >/dev/null; then
    run_step "Prediction service Python tests" \
      bash -c 'cd services/prediction-service && uv run pytest'
  elif command -v pytest >/dev/null; then
    run_step "Prediction service Python tests" \
      bash -c 'cd services/prediction-service && pytest'
  else
    echo "SKIP: pytest/uv not installed"
  fi
fi

if command -v pytest >/dev/null && [[ -d simulator ]]; then
  run_step "Simulator Python tests" pytest -q tests/unit
fi

for app in apps/*; do
  [[ -f "$app/package.json" ]] || continue
  if command -v npm >/dev/null; then
    run_step "Frontend tests: $app" \
      bash -c 'cd "$1" && npm test -- --run' _ "$app"
  else
    echo "ERROR: npm is required for frontend tests." >&2
    exit 1
  fi
done

if (( FAILED != 0 )); then
  echo "One or more test steps failed." >&2
  exit 1
fi

echo "All discovered test steps passed."
