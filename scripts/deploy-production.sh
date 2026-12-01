#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHART_DIR="$ROOT_DIR/infra/helm/dynamic-gpu-marketplace"
ENV_NAME="production"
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

[[ -f "$VALUES_FILE" ]] || {
  echo "ERROR: Production values file not found: $VALUES_FILE" >&2
  exit 1
}

: "${IMAGE_TAG:?Set IMAGE_TAG explicitly for production deployments}"

if [[ "${CONFIRM_PROD_DEPLOY:-}" != "yes" ]]; then
  echo "ERROR: Set CONFIRM_PROD_DEPLOY=yes to authorize a production deployment." >&2
  exit 1
fi

if [[ "${RUN_MIGRATIONS:-0}" == "1" ]]; then
  "$ROOT_DIR/scripts/migrate-db.sh"
fi

echo "==> Deploying to $ENV_NAME (namespace: $NAMESPACE, release: $RELEASE_NAME, tag: $IMAGE_TAG)"
helm upgrade --install "$RELEASE_NAME" "$CHART_DIR" \
  --namespace "$NAMESPACE" \
  --create-namespace \
  -f "$VALUES_FILE" \
  --set "global.imageTag=${IMAGE_TAG}" \
  --atomic \
  --wait \
  --timeout "${HELM_TIMEOUT:-15m}"

kubectl rollout status deployment --namespace "$NAMESPACE" --timeout="${ROLLOUT_TIMEOUT:-10m}" || true
echo "Production deployment completed."