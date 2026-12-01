
#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROTO_DIR="$ROOT_DIR/proto"

[[ -d "$PROTO_DIR" ]] || {
  echo "ERROR: proto directory not found: $PROTO_DIR" >&2
  exit 1
}

if command -v buf >/dev/null && [[ -f "$PROTO_DIR/buf.yaml" ]]; then
  echo "==> Linting Protobuf definitions"
  (cd "$PROTO_DIR" && buf lint)

  echo "==> Breaking-change check (when a baseline is configured)"
  if [[ -f "$PROTO_DIR/buf.gen.yaml" ]]; then
    (cd "$PROTO_DIR" && buf generate)
  else
    echo "INFO: buf.gen.yaml missing; validating only"
    (cd "$PROTO_DIR" && buf build)
  fi
elif command -v protoc >/dev/null; then
  mapfile -t PROTO_FILES < <(find "$PROTO_DIR" -type f -name '*.proto' | sort)
  ((${#PROTO_FILES[@]})) || {
    echo "ERROR: no .proto files found." >&2
    exit 1
  }

  echo "Found ${#PROTO_FILES[@]} Protobuf files."
  echo "Validating descriptors with protoc."
  protoc \
    --proto_path="$PROTO_DIR" \
    --descriptor_set_out="$PROTO_DIR/generated-descriptors.pb" \
    --include_imports \
    "${PROTO_FILES[@]}"

  echo "INFO: language code generation requires configured plugin flags."
else
  echo "ERROR: install buf and configure proto/buf.yaml, or install protoc." >&2
  exit 1
fi

echo "Protobuf generation/validation completed."
