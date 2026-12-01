
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SEEDS_DIR="$ROOT_DIR/db/seeds"

: "${DATABASE_URL:?Set DATABASE_URL to a PostgreSQL connection URL}"

command -v psql >/dev/null || {
  echo "ERROR: psql is required." >&2
  exit 1
}

[[ -d "$SEEDS_DIR" ]] || {
  echo "ERROR: seed directory not found: $SEEDS_DIR" >&2
  exit 1
}

shopt -s nullglob
seeds=("$SEEDS_DIR"/*.sql)

if ((${#seeds[@]} == 0)); then
  echo "No SQL seed files found."
  exit 0
fi

for seed in "${seeds[@]}"; do
  echo "==> Applying seed: $(basename "$seed")"
  psql "$DATABASE_URL" -X -v ON_ERROR_STOP=1 -f "$seed"
done

echo "Database seeding completed."
