
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHART="$ROOT_DIR/infra/helm/dynamic-gpu-marketplace"

RELEASE="${RELEASE_NAME:-dgcm}"
NAMESPACE="${NAMESPACE:-dynamic-gpu-marketplace}"
VALUES_FILE="${VALUES_FILE:-$CHART/values-prod.yaml}"
IMAGE_TAG="${IMAGE_TAG:-}"

command -v helm >/dev/null || {
  echo "ERROR: Helm is required." >&2
  exit 1
}
command -v kubectl >/dev/null || {
  echo "ERROR: kubectl is required." >&2
  exit 1
}
[[ -f "$CHART/Chart.yaml" ]] || {
  echo "ERROR: Helm chart not found: $CHART" >&2
  exit 1
}
[[ -f "$VALUES_FILE" ]] || {
  echo "ERROR: values file not found: $VALUES_FILE" >&2
  exit 1
}

kubectl cluster-info >/dev/null
kubectl get namespace "$NAMESPACE" >/dev/null 2>&1 ||
  kubectl create namespace "$NAMESPACE"

args=(
  upgrade --install "$RELEASE" "$CHART"
  --namespace "$NAMESPACE"
  --values "$VALUES_FILE"
  --wait
  --timeout "${DEPLOY_TIMEOUT:-10m}"
  --history-max 10
)

if [[ -n "$IMAGE_TAG" ]]; then
  args+=(--set-string "imageTag=$IMAGE_TAG")
fi

if [[ "${DRY_RUN:-0}" == "1" ]]; then
  args+=(--dry-run)
fi

echo "==> Deploying release '$RELEASE' to namespace '$NAMESPACE'"
helm "${args[@]}"

if [[ "${DRY_RUN:-0}" != "1" ]]; then
  helm status "$RELEASE" --namespace "$NAMESPACE"
  kubectl get pods,services --namespace "$NAMESPACE"
fi

echo "Deploy command completed."
