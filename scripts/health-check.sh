
#!/usr/bin/env bash
set -Eeuo pipefail

TIMEOUT="${HEALTH_CHECK_TIMEOUT:-5}"
RETRIES="${HEALTH_CHECK_RETRIES:-3}"
INTERVAL="${HEALTH_CHECK_INTERVAL:-2}"
FAILED=0

check_url() {
  local name="$1"
  local url="$2"
  local attempt

  echo "==> Checking $name: $url"

  for ((attempt = 1; attempt <= RETRIES; attempt++)); do
    if curl --fail --silent --show-error \
      --max-time "$TIMEOUT" "$url" >/dev/null; then
      echo "PASS: $name"
      return 0
    fi

    echo "Attempt $attempt/$RETRIES failed for $name"
    (( attempt < RETRIES )) && sleep "$INTERVAL"
  done

  echo "FAIL: $name" >&2
  return 1
}

# Supply space-separated URLs, for example:
# HEALTH_URLS="http://localhost:8080/actuator/health http://localhost:8000/health"
if [[ -n "${HEALTH_URLS:-}" ]]; then
  read -r -a urls <<< "$HEALTH_URLS"
  for url in "${urls[@]}"; do
    if ! check_url "$url" "$url"; then
      FAILED=1
    fi
  done
else
  echo "INFO: HEALTH_URLS not configured; skipping HTTP checks."
fi

if [[ "${CHECK_KUBERNETES:-0}" == "1" ]]; then
  command -v kubectl >/dev/null || {
    echo "ERROR: kubectl is required for Kubernetes checks." >&2
    exit 1
  }

  namespace="${NAMESPACE:-dynamic-gpu-marketplace}"
  echo "==> Checking Kubernetes deployments in namespace $namespace"

  if ! kubectl wait \
    --namespace "$namespace" \
    --for=condition=Available deployment \
    --all \
    --timeout="${K8S_HEALTH_TIMEOUT:-120s}"; then
    kubectl get deployments,pods --namespace "$namespace"
    FAILED=1
  fi
fi

if (( FAILED != 0 )); then
  echo "One or more health checks failed." >&2
  exit 1
fi

echo "Health checks completed successfully."
