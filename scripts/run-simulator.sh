#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SIM_DIR="$ROOT_DIR/simulator"
REPORT_DIR="${SIM_REPORT_DIR:-$ROOT_DIR/.local/simulator}"

[[ -d "$SIM_DIR" ]] || {
  echo "ERROR: simulator directory not found: $SIM_DIR" >&2
  exit 1
}

mkdir -p "$REPORT_DIR"

sim_args=()
if [[ -n "${SIM_SCENARIO:-}" ]]; then
  sim_args+=(--scenario "$SIM_SCENARIO")
fi
if [[ -n "${SIM_SEED:-}" ]]; then
  sim_args+=(--seed "$SIM_SEED")
fi
if [[ -n "${SIM_TICKS:-}" ]]; then
  sim_args+=(--ticks "$SIM_TICKS")
fi

echo "==> Running simulator in $SIM_DIR"
(
  cd "$SIM_DIR"
  if [[ -f "pyproject.toml" ]] && command -v uv >/dev/null 2>&1; then
    if [[ -f "src/simulator/cli.py" ]]; then
      uv run python -m simulator.cli "${sim_args[@]}"
    elif [[ -f "main.py" ]]; then
      uv run python main.py "${sim_args[@]}"
    else
      uv run pytest -q
    fi
  elif command -v python3 >/dev/null 2>&1; then
    if [[ -f "src/simulator/cli.py" ]]; then
      PYTHONPATH="src${PYTHONPATH:+:$PYTHONPATH}" python3 -m simulator.cli "${sim_args[@]}"
    elif [[ -f "main.py" ]]; then
      python3 main.py "${sim_args[@]}"
    elif command -v pytest >/dev/null 2>&1; then
      pytest -q
    else
      echo "ERROR: No simulator entrypoint or runner (uv, python3, pytest) available." >&2
      exit 1
    fi
  else
    echo "ERROR: Python 3 or uv is required to run the simulator." >&2
    exit 1
  fi
)

echo "Simulator run completed."