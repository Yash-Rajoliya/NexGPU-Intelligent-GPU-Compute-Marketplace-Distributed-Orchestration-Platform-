
#!/usr/bin/env bash
set -Eeuo pipefail

RELEASE="${RELEASE_NAME:-dgcm}"
NAMESPACE="${NAMESPACE:-dynamic-gpu-marketplace}"
REVISION="${REVISION:-}"

command -v helm >/dev/null || {
  echo "ERROR: Helm is required." >&2
  exit 1
}

helm status "$RELEASE" --namespace "$NAMESPACE" >/dev/null

if [[ -z "$REVISION" ]]; then
  echo "==> Rolling back '$RELEASE' to the previous revision"
  helm rollback "$RELEASE" --namespace "$NAMESPACE" \
    --wait --timeout "${ROLLBACK_TIMEOUT:-10m}"
else
  [[ "$REVISION" =~ ^[1-9][0-9]*$ ]] || {
    echo "ERROR: REVISION must be a positive integer." >&2
    exit 1
  }

  echo "==> Rolling back '$RELEASE' to revision $REVISION"
  helm rollback "$RELEASE" "$REVISION" \
    --namespace "$NAMESPACE" \
    --wait --timeout "${ROLLBACK_TIMEOUT:-10m}"
fi

helm status "$RELEASE" --namespace "$NAMESPACE"
helm history "$RELEASE" --namespace "$NAMESPACE" --max 5

echo "Rollback command completed."
