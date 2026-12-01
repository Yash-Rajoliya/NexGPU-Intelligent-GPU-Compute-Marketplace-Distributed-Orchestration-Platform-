
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"
FAILED=0

run() {
  echo "==> $*"
  if "$@"; then
    :
  else
    FAILED=1
  fi
}

if command -v golangci-lint >/dev/null &&
   [[ -f agents/provider-agent/go.mod ]]; then
  run bash -c 'cd agents/provider-agent && golangci-lint run'
elif [[ -f agents/provider-agent/go.mod ]]; then
  echo "SKIP: install golangci-lint to lint Go code"
fi

if command -v ruff >/dev/null; then
  for dir in services/prediction-service simulator; do
    [[ -d "$dir" ]] && run ruff check "$dir"
  done
else
  echo "SKIP: ruff not installed"
fi

for dir in services/* runtimes/kubernetes-scheduler; do
  [[ -f "$dir/pom.xml" ]] || continue
  if [[ -f "$dir/checkstyle.xml" ]]; then
    run bash -c 'cd "$1" && mvn -B checkstyle:check' _ "$dir"
  else
    echo "INFO: no checkstyle.xml in $dir"
  fi
done

for app in apps/*; do
  [[ -f "$app/package.json" ]] || continue
  if node -e "const p=require('./$app/package.json'); process.exit(p.scripts?.lint ? 0 : 1)" 2>/dev/null; then
    run npm --prefix "$app" run lint
  else
    echo "SKIP: no lint script in $app/package.json"
  fi
done

if command -v helm >/dev/null &&
   [[ -f infra/helm/dynamic-gpu-marketplace/Chart.yaml ]]; then
  run helm lint infra/helm/dynamic-gpu-marketplace
fi

if (( FAILED != 0 )); then
  echo "Lint checks failed." >&2
  exit 1
fi

echo "Lint checks completed."
