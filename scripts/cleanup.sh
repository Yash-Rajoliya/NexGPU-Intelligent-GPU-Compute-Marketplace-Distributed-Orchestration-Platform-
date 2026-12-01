
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "==> Removing local build and cache artifacts"

# Common Java, frontend, and Python build outputs.
find services runtimes apps agents simulator \
  -type d \( \
    -name target -o \
    -name dist -o \
    -name build -o \
    -name .pytest_cache -o \
    -name .ruff_cache -o \
    -name __pycache__ \
  \) -prune -exec rm -rf -- {} + 2>/dev/null || true

find . -type f \( \
  -name '*.pyc' -o \
  -name '*.pyo' \
\) -delete 2>/dev/null || true

if [[ "${CLEAN_DOCKER:-0}" == "1" ]]; then
  if [[ "${CONFIRM_DOCKER_CLEANUP:-}" != "yes" ]]; then
    echo "ERROR: Docker cleanup requires explicit confirmation." >&2
    echo "Set CONFIRM_DOCKER_CLEANUP=yes to continue." >&2
    exit 2
  fi

  command -v docker >/dev/null || {
    echo "ERROR: Docker CLI is required." >&2
    exit 1
  }

  echo "==> Removing stopped containers"
  docker container prune -f

  if [[ "${CLEAN_DANGLING_IMAGES:-0}" == "1" ]]; then
    echo "==> Removing dangling Docker images"
    docker image prune -f
  fi

  # Intentionally do not prune volumes or all unused images.
else
  echo "INFO: Docker cleanup skipped. Set CLEAN_DOCKER=1 to opt in."
fi

echo "Cleanup completed."
