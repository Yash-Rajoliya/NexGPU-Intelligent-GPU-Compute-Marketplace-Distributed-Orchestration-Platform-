#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

JAVA_SERVICES=(
  api-gateway identity-service workload-service marketplace-service
  capacity-service scheduler-service checkpoint-service billing-service
)

HAS_GO=0
if [[ -f "agents/provider-agent/go.mod" ]]; then
  HAS_GO=1
fi

HAS_PY=0
if [[ -f "services/prediction-service/pyproject.toml" ]]; then
  HAS_PY=1
fi

command -v mvn >/dev/null 2>&1 || {
  echo "ERROR: Maven is required for Java builds." >&2
  exit 1
}

if (( HAS_GO == 1 )); then
  command -v go >/dev/null 2>&1 || {
    echo "ERROR: Go is required to build provider-agent." >&2
    exit 1
  }
fi

if (( HAS_PY == 1 )); then
  if ! command -v uv >/dev/null 2>&1 && ! command -v python3 >/dev/null 2>&1; then
    echo "ERROR: Python 3 or uv is required." >&2
    exit 1
  fi
fi

build_maven() {
  local dir="$1"
  if [[ -d "$dir" && -f "$dir/pom.xml" ]]; then
    echo "==> Maven build: $dir"
    (cd "$dir" && mvn -B -DskipTests package)
  else
    echo "SKIP: $dir/pom.xml not found"
  fi
}

build_node() {
  local dir="$1"
  if [[ -d "$dir" && -f "$dir/package.json" ]]; then
    command -v npm >/dev/null 2>&1 || {
      echo "ERROR: npm is required to build $dir." >&2
      exit 1
    }
    echo "==> Frontend build: $dir"
    (
      cd "$dir"
      if [[ -f "package-lock.json" ]]; then
        npm ci
      else
        npm install
      fi
      npm run build
    )
  else
    echo "SKIP: $dir/package.json not found"
  fi
}

for service in "${JAVA_SERVICES[@]}"; do
  build_maven "services/$service"
done

build_maven "runtimes/kubernetes-scheduler"

if (( HAS_GO == 1 )); then
  echo "==> Go build: agents/provider-agent"
  (cd "agents/provider-agent" && go build ./...)
fi

if (( HAS_PY == 1 )); then
  echo "==> Python project detected: services/prediction-service"
  if command -v uv >/dev/null 2>&1; then
    (cd "services/prediction-service" && uv run python -m compileall .)
  else
    (cd "services/prediction-service" && python3 -m compileall .)
  fi
fi

for app in web-console provider-console operator-console; do
  build_node "apps/$app"
done

echo "Build script completed."