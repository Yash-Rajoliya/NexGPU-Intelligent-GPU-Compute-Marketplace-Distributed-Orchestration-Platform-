
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MIGRATIONS_DIR="$ROOT_DIR/db/migrations"

: "${DATABASE_URL:?Set DATABASE_URL to a PostgreSQL connection URL}"

command -v psql >/dev/null || {
  echo "ERROR: psql is required." >&2
  exit 1
}

[[ -d "$MIGRATIONS_DIR" ]] || {
  echo "ERROR: migrations directory not found." >&2
  exit 1
}

psql "$DATABASE_URL" -v ON_ERROR_STOP=1 <<'SQL'
CREATE TABLE IF NOT EXISTS public.schema_migrations (
  version TEXT PRIMARY KEY,
  applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
SQL

shopt -s nullglob
migrations=("$MIGRATIONS_DIR"/*.sql)

if ((${#migrations[@]} == 0)); then
  echo "No SQL migrations found."
  exit 0
fi

for migration in "${migrations[@]}"; do
  version="$(basename "$migration")"
  applied="$(
    psql "$DATABASE_URL" -X -A -t -v ON_ERROR_STOP=1 \
      -v version="$version" \
      -c "SELECT 1 FROM public.schema_migrations WHERE version = :'version';" \
      2>/dev/null || true
  )"

  if [[ "$applied" == "1" ]]; then
    echo "SKIP: $version already applied"
    continue
  fi

  echo "==> Applying $version"
  wrapper="$(mktemp)"
  trap 'rm -f "${wrapper:-}"' EXIT

  {
    echo "BEGIN;"
    printf '\\i %s\n' "'$migration'"
    printf "INSERT INTO public.schema_migrations(version) VALUES ('%s');\n" \
      "${version//\'/\'\'}"
    echo "COMMIT;"
  } > "$wrapper"

  psql "$DATABASE_URL" -X -v ON_ERROR_STOP=1 -f "$wrapper"
  rm -f "$wrapper"
  trap - EXIT
done

echo "Database migrations completed."
