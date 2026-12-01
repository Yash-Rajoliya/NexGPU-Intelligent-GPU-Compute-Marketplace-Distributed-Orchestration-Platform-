#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"
FAILED=0

run_cmd() {
  local label="$1"
  shift
  echo "==> $label"
  if "$@"; then
    :
  else
    echo "FAIL: $label" >&2
    FAILED=1
  fi
}

if [[ -f "agents/provider-agent/go.mod" ]]; then
  if command -v golangci-lint >/dev/null 2>&1; then
    run_cmd "golangci-lint (agents/provider-agent)" \
      bash -c 'cd "$1" && golangci-lint run' _ "agents/provider-agent"
  else
    echo "SKIP: install golangci-lint to lint Go code"
  fi
fi

if command -v ruff >/dev/null 2>&1; then
  for dir in "services/prediction-service" "simulator"; do
    if [[ -d "$dir" ]]; then
      run_cmd "ruff check ($dir)" ruff check "$dir"
    fi
  done
else
  echo "SKIP: ruff not installed"
fi

for dir in services/* "runtimes/kubernetes-scheduler"; do
  [[ -d "$dir" && -f "$dir/pom.xml" ]] || continue
  if [[ -f "$dir/checkstyle.xml" ]]; then
    if command -v mvn >/dev/null 2>&1; then
      run_cmd "checkstyle ($dir)" \
        bash -c 'cd "$1" && mvn -B checkstyle:check' _ "$dir"
    else
      echo "ERROR: mvn is required for checkstyle in $dir" >&2
      FAILED=1
    fi
  else
    echo "INFO: no checkstyle.xml in $dir"
  fi
done

for app in apps/*; do
  [[ -d "$app" && -f "$app/package.json" ]] || continue
  if command -v node >/dev/null 2>&1 && command -v npm >/dev/null 2>&1; then
    if node -e 'const fs=require("fs"); const p=JSON.parse(fs.readFileSync(process.argv[1],"utf8")); process.exit(p.scripts && p.scripts.lint ? 0 : 1);' "$app/package.json" 2>/dev/null; then
      run_cmd "npm lint ($app)" npm --prefix "$app" run lint
    else
      echo "SKIP: no lint script in $app/package.json"
    fi
  else
    echo "SKIP: node/npm not installed for $app"
  fi
done

if [[ -f "infra/helm/dynamic-gpu-marketplace/Chart.yaml" ]]; then
  if command -v helm >/dev/null 2>&1; then
    run_cmd "helm lint (infra/helm/dynamic-gpu-marketplace)" \
      helm lint "infra/helm/dynamic-gpu-marketplace"
  else
    echo "SKIP: helm not installed"
  fi
fi

if (( FAILED != 0 )); then
  echo "Lint checks failed." >&2
  exit 1
fi

echo "Lint checks completed."