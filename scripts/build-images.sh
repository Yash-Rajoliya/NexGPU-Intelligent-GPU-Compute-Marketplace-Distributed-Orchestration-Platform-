
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

REGISTRY="${IMAGE_REGISTRY:-ghcr.io/REPLACE_WITH_ORG/dynamic-gpu-marketplace}"
TAG="${IMAGE_TAG:-dev}"
PLATFORM="${IMAGE_PLATFORM:-}"
TARGETS="${IMAGE_TARGETS:-services apps agents/provider-agent}"

command -v docker >/dev/null || {
  echo "ERROR: Docker CLI is required." >&2
  exit 1
}

for group in $TARGETS; do
  case "$group" in
    services|apps)
      [[ -d "$group" ]] || continue
      while IFS= read -r -d '' dockerfile; do
        context="$(dirname "$dockerfile")"
        name="${context##*/}"
        image="$REGISTRY/$name:$TAG"
        args=(build --file "$dockerfile" --tag "$image")
        [[ -n "$PLATFORM" ]] && args+=(--platform "$PLATFORM")
        args+=("$context")
        echo "==> Building $image"
        docker "${args[@]}"
      done < <(find "$group" -mindepth 2 -maxdepth 3 \
        -type f -name Dockerfile -print0 | sort -z)
      ;;
    agents/provider-agent)
      if [[ -f agents/provider-agent/Dockerfile ]]; then
        image="$REGISTRY/provider-agent:$TAG"
        args=(build -f agents/provider-agent/Dockerfile -t "$image")
        [[ -n "$PLATFORM" ]] && args+=(--platform "$PLATFORM")
        args+=(agents/provider-agent)
        echo "==> Building $image"
        docker "${args[@]}"
      else
        echo "SKIP: agents/provider-agent/Dockerfile not found"
      fi
      ;;
    *)
      echo "WARNING: unknown image target '$group'; skipping" >&2
      ;;
  esac
done

echo "Image build pass completed."
