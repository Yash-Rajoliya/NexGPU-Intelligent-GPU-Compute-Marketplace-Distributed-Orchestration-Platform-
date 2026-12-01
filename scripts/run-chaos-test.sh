#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CHAOS_DIR="${CHAOS_TEST_DIR:-$ROOT_DIR/tests/chaos}"
NAMESPACE="${KUBE_NAMESPACE:-gpu-marketplace-dev}"
TARGET_DEPLOYMENT="${CHAOS_TARGET_DEPLOYMENT:-}"
EXPERIMENT="${CHAOS_EXPERIMENT:-pod-restart}"
WAIT_SECONDS="${CHAOS_WAIT_SECONDS:-15}"

if [[ "${CHAOS_ENABLE:-}" != "1" ]]; then
  echo "ERROR: Set CHAOS_ENABLE=1 to run chaos experiments." >&2
  exit 1
fi

if [[ "$NAMESPACE" == *"prod"* && "${ALLOW_PROD_CHAOS:-}" != "yes" ]]; then
  echo "ERROR: Refusing to run chaos test in namespace '$NAMESPACE' without ALLOW_PROD_CHAOS=yes." >&2
  exit 1
fi

if [[ -d "$CHAOS_DIR" ]] && command -v python3 >/dev/null 2>&1 && [[ -n "${CHAOS_RUNNER_SCRIPT:-}" && -f "$CHAOS_RUNNER_SCRIPT" ]]; then
  echo "==> Running custom chaos runner: $CHAOS_RUNNER_SCRIPT"
  python3 "$CHAOS_RUNNER_SCRIPT"
  exit 0
fi

command -v kubectl >/dev/null 2>&1 || {
  echo "ERROR: kubectl is required for Kubernetes chaos experiments." >&2
  exit 1
}

[[ -n "$TARGET_DEPLOYMENT" ]] || {
  echo "ERROR: Set CHAOS_TARGET_DEPLOYMENT to the target Kubernetes deployment name." >&2
  exit 1
}

case "$EXPERIMENT" in
  pod-restart)
    echo "==> Chaos experiment 'pod-restart' on deployment/$TARGET_DEPLOYMENT (namespace: $NAMESPACE)"
    kubectl delete pod \
      --namespace "$NAMESPACE" \
      --selector "app=$TARGET_DEPLOYMENT" \
      --wait=false
    sleep "$WAIT_SECONDS"
    kubectl rollout status "deployment/$TARGET_DEPLOYMENT" \
      --namespace "$NAMESPACE" \
      --timeout="${ROLLOUT_TIMEOUT:-3m}"
    ;;
  rollout-restart)
    echo "==> Chaos experiment 'rollout-restart' on deployment/$TARGET_DEPLOYMENT (namespace: $NAMESPACE)"
    kubectl rollout restart "deployment/$TARGET_DEPLOYMENT" --namespace "$NAMESPACE"
    sleep "$WAIT_SECONDS"
    kubectl rollout status "deployment/$TARGET_DEPLOYMENT" \
      --namespace "$NAMESPACE" \
      --timeout="${ROLLOUT_TIMEOUT:-3m}"
    ;;
  *)
    echo "ERROR: Unsupported CHAOS_EXPERIMENT '$EXPERIMENT' (supported: pod-restart, rollout-restart)." >&2
    exit 1
    ;;
esac

echo "Chaos experiment '$EXPERIMENT' completed."