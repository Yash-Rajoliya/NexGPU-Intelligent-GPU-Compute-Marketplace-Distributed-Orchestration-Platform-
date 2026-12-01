#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MIGRATIONS_DIR="$ROOT_DIR/db/migrations"

: "${DATABASE_URL:?Set DATABASE_URL to a PostgreSQL connection URL}"

command -v psql >/dev/null 2>&1 || {
  echo "ERROR: psql is required." >&2
  exit 1
}

[[ -d "$MIGRATIONS_DIR" ]] || {
  echo "ERROR: migrations directory not found: $MIGRATIONS_DIR" >&2
  exit 1
}

CURRENT_WRAPPER=""
cleanup() {
  if [[ -n "${CURRENT_WRAPPER:-}" && -f "$CURRENT_WRAPPER" ]]; then
    rm -f "$CURRENT_WRAPPER"
  fi
}
trap cleanup EXIT

psql "$DATABASE_URL" -X -v ON_ERROR_STOP=1 <<'SQL'
CREATE TABLE IF NOT EXISTS public.schema_migrations (
  version TEXT PRIMARY KEY,
  applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
SQL

migrations=()
while IFS= read -r -d '' file; do
  migrations+=("$file")
done < <(find "$MIGRATIONS_DIR" -maxdepth 1 -type f -name '*.sql' -print0 | LC_ALL=C sort -z)

if ((${#migrations[@]} == 0)); then
  echo "No SQL migrations found."
  exit 0
fi

for migration in "${migrations[@]}"; do
  version="$(basename "$migration")"
  applied="$(
    psql "$DATABASE_URL" -X -A -t -v ON_ERROR_STOP=1 \
      -v version="$version" \
      -c "SELECT 1 FROM public.schema_migrations WHERE version = :'version';"
  )"

  if [[ "$applied" == "1" ]]; then
    echo "SKIP: $version already applied"
    continue
  fi

  echo "==> Applying $version"
  CURRENT_WRAPPER="$(mktemp "${TMPDIR:-/tmp}/migrate-db.XXXXXX")"
  escaped_migration="${migration//\'/\'\'}"
  escaped_version="${version//\'/\'\'}"

  {
    echo "BEGIN;"
    printf '\\i '\''%s'\''\n' "$escaped_migration"
    printf "INSERT INTO public.schema_migrations(version) VALUES ('%s');\n" "$escaped_version"
    echo "COMMIT;"
  } > "$CURRENT_WRAPPER"

  psql "$DATABASE_URL" -X -v ON_ERROR_STOP=1 -f "$CURRENT_WRAPPER"
  rm -f "$CURRENT_WRAPPER"
  CURRENT_WRAPPER=""
done

echo "Database migrations completed."