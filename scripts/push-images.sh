
#!/usr/bin/env bash
set -Eeuo pipefail

REGISTRY="${IMAGE_REGISTRY:-ghcr.io/REPLACE_WITH_ORG/dynamic-gpu-marketplace}"
TAG="${IMAGE_TAG:-dev}"

if [[ "$REGISTRY" == *"REPLACE_WITH_ORG"* ]]; then
  echo "ERROR: set IMAGE_REGISTRY to a real registry path." >&2
  exit 1
fi

command -v docker >/dev/null || {
  echo "ERROR: Docker CLI is required." >&2
  exit 1
}

if [[ -n "${IMAGE_NAMES:-}" ]]; then
  read -r -a names <<< "$IMAGE_NAMES"
else
  names=(
    api-gateway identity-service workload-service marketplace-service
    capacity-service scheduler-service checkpoint-service billing-service
    prediction-service provider-agent web-console provider-console operator-console
  )
fi

for name in "${names[@]}"; do
  image="$REGISTRY/$name:$TAG"
  docker image inspect "$image" >/dev/null 2>&1 || {
    echo "ERROR: image not found locally: $image" >&2
    exit 1
  }
  echo "==> Pushing $image"
  docker push "$image"
done

echo "Image push pass completed."
