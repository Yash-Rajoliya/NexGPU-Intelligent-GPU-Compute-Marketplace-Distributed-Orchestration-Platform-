
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

JAVA_SERVICES=(
  api-gateway identity-service workload-service marketplace-service
  capacity-service scheduler-service checkpoint-service billing-service
)

build_maven() {
  local dir="$1"
  if [[ -f "$dir/pom.xml" ]]; then
    echo "==> Maven build: $dir"
    (cd "$dir" && mvn -B -DskipTests package)
  else
    echo "SKIP: $dir/pom.xml not found"
  fi
}

build_node() {
  local dir="$1"
  if [[ -f "$dir/package.json" ]]; then
    echo "==> Frontend build: $dir"
    (
      cd "$dir"
      if [[ -f package-lock.json ]]; then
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

command -v mvn >/dev/null || {
  echo "ERROR: Maven is required for Java builds." >&2
  exit 1
}

for service in "${JAVA_SERVICES[@]}"; do
  build_maven "services/$service"
done

build_maven "runtimes/kubernetes-scheduler"

if [[ -f agents/provider-agent/go.mod ]]; then
  command -v go >/dev/null || {
    echo "ERROR: Go is required to build provider-agent." >&2
    exit 1
  }
  echo "==> Go build: agents/provider-agent"
  (cd agents/provider-agent && go build ./...)
fi

if [[ -f services/prediction-service/pyproject.toml ]]; then
  echo "==> Python project detected: services/prediction-service"
  if command -v uv >/dev/null; then
    (cd services/prediction-service && uv run python -m compileall .)
  elif command -v python3 >/dev/null; then
    (cd services/prediction-service && python3 -m compileall .)
  else
    echo "ERROR: Python 3 or uv is required." >&2
    exit 1
  fi
fi

for app in web-console provider-console operator-console; do
  build_node "apps/$app"
done

echo "Build script completed."
