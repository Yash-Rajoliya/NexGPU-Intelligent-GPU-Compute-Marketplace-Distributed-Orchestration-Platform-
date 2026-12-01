#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

CHECK="${CHECK:-0}"
FAILED=0

if [[ "$CHECK" == "1" ]]; then
  PY_ARGS=("format" "--check")
  PRETTIER_ARGS=("--check")
else
  PY_ARGS=("format")
  PRETTIER_ARGS=("--write")
fi

if command -v gofmt >/dev/null 2>&1; then
  go_files=()
  while IFS= read -r -d '' file; do
    go_files+=("$file")
  done < <(find agents runtimes -type f -name '*.go' -print0 2>/dev/null | LC_ALL=C sort -z || true)

  for file in "${go_files[@]}"; do
    if [[ "$CHECK" == "1" ]]; then
      diff -u "$file" <(gofmt "$file") || true
      if gofmt -d "$file" | grep -q .; then
        echo "Formatting required: $file" >&2
        FAILED=1
      fi
    else
      if ! gofmt -w "$file"; then
        echo "Failed to format: $file" >&2
        FAILED=1
      fi
    fi
  done
fi

if command -v ruff >/dev/null 2>&1; then
  py_targets=()
  for dir in "services/prediction-service" "simulator"; do
    [[ -d "$dir" ]] && py_targets+=("$dir")
  done
  if ((${#py_targets[@]} > 0)); then
    if ! ruff "${PY_ARGS[@]}" "${py_targets[@]}"; then
      FAILED=1
    fi
  fi
fi

if command -v prettier >/dev/null 2>&1; then
  prettier_files=()
  while IFS= read -r -d '' file; do
    prettier_files+=("$file")
  done < <(
    find apps docs infra events config -type f \
      \( -name '*.json' -o -name '*.yaml' -o -name '*.yml' \
      -o -name '*.md' -o -name '*.ts' -o -name '*.tsx' \
      -o -name '*.js' -o -name '*.css' \) -print0 2>/dev/null | LC_ALL=C sort -z || true
  )

  if ((${#prettier_files[@]} > 0)); then
    if ! prettier "${PRETTIER_ARGS[@]}" "${prettier_files[@]}"; then
      FAILED=1
    fi
  fi
else
  echo "INFO: prettier not installed; skipping frontend/docs formatting"
fi

if (( FAILED != 0 )); then
  echo "Formatting check or update failed." >&2
  exit 1
fi

echo "Formatting step completed."