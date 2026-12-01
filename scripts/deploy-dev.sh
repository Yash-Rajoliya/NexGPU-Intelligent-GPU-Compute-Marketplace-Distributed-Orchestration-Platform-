#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHART_DIR="$ROOT_DIR/infra/helm/dynamic-gpu-marketplace"
ENV_NAME="dev"
RELEASE_NAME="${HELM_RELEASE_NAME:-dynamic-gpu-marketplace-${ENV_NAME}}"
NAMESPACE="${KUBE_NAMESPACE:-gpu-marketplace-${ENV_NAME}}"
VALUES_FILE="${HELM_VALUES_FILE:-$CHART_DIR/values-${ENV_NAME}.yaml}"

command -v kubectl >/dev/null 2>&1 || {
  echo "ERROR: kubectl is required." >&2
  exit 1
}

command -v helm >/dev/null 2>&1 || {
  echo "ERROR: helm is required." >&2
  exit 1
}

[[ -d "$CHART_DIR" && -f "$CHART_DIR/Chart.yaml" ]] || {
  echo "ERROR: Helm chart not found at $CHART_DIR" >&2
  exit 1
}

if [[ "${RUN_MIGRATIONS:-0}" == "1" ]]; then
  "$ROOT_DIR/scripts/migrate-db.sh"
fi

if [[ "${RUN_SEEDS:-0}" == "1" ]]; then
  "$ROOT_DIR/scripts/seed-db.sh"
fi

echo "==> Deploying to $ENV_NAME (namespace: $NAMESPACE, release: $RELEASE_NAME)"
helm_args=(
  upgrade --install "$RELEASE_NAME" "$CHART_DIR"
  --namespace "$NAMESPACE"
  --create-namespace
  --wait
  --timeout "${HELM_TIMEOUT:-10m}"
)

if [[ -f "$VALUES_FILE" ]]; then
  helm_args+=(-f "$VALUES_FILE")
fi

if [[ -n "${IMAGE_TAG:-}" ]]; then
  helm_args+=(--set "global.imageTag=${IMAGE_TAG}")
fi

helm "${helm_args[@]}"

if [[ "${VERIFY_ROLLOUT:-1}" == "1" ]]; then
  kubectl rollout status deployment --namespace "$NAMESPACE" --timeout="${ROLLOUT_TIMEOUT:-5m}" || true
fi

echo "Deployment to $ENV_NAME completed."