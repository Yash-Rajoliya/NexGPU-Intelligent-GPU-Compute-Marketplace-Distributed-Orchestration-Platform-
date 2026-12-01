
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

CHECK="${CHECK:-0}"
if [[ "$CHECK" == "1" ]]; then
  GO_MODE="--check"
  PY_MODE="--check"
  PRETTIER_MODE="--check"
else
  GO_MODE=""
  PY_MODE=""
  PRETTIER_MODE="--write"
fi

if command -v gofmt >/dev/null; then
  while IFS= read -r -d '' file; do
    if [[ "$CHECK" == "1" ]]; then
      diff -u "$file" <(gofmt "$file") || true
      gofmt -d "$file" | grep -q . && {
        echo "Formatting required: $file" >&2
        exit 1
      } || true
    else
      gofmt -w "$file"
    fi
  done < <(find agents runtimes -type f -name '*.go' -print0 2>/dev/null || true)
fi

if command -v ruff >/dev/null; then
  if [[ "$CHECK" == "1" ]]; then
    ruff format --check services/prediction-service simulator
  else
    ruff format services/prediction-service simulator
  fi
fi

if command -v prettier >/dev/null; then
  mapfile -t FILES < <(
    find apps docs infra events config -type f \
      \( -name '*.json' -o -name '*.yaml' -o -name '*.yml' \
      -o -name '*.md' -o -name '*.ts' -o -name '*.tsx' \
      -o -name '*.js' -o -name '*.css' \) 2>/dev/null || true
  )
  if ((${#FILES[@]})); then
    prettier "$PRETTIER_MODE" "${FILES[@]}"
  fi
else
  echo "INFO: prettier not installed; skipping frontend/docs formatting"
fi

echo "Formatting step completed."
