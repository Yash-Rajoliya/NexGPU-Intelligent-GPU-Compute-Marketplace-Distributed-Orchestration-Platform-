#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROTO_DIR="$ROOT_DIR/proto"

[[ -d "$PROTO_DIR" ]] || {
  echo "ERROR: proto directory not found: $PROTO_DIR" >&2
  exit 1
}

if command -v buf >/dev/null 2>&1 && [[ -f "$PROTO_DIR/buf.yaml" ]]; then
  echo "==> Linting Protobuf definitions"
  (cd "$PROTO_DIR" && buf lint)

  if [[ -f "$PROTO_DIR/buf.gen.yaml" ]]; then
    echo "==> Generating Protobuf code with buf"
    (cd "$PROTO_DIR" && buf generate)
  else
    echo "INFO: buf.gen.yaml missing; building/validating module only"
    (cd "$PROTO_DIR" && buf build)
  fi
elif command -v protoc >/dev/null 2>&1; then
  proto_files=()
  while IFS= read -r -d '' file; do
    proto_files+=("$file")
  done < <(find "$PROTO_DIR" -type f -name '*.proto' -print0 | LC_ALL=C sort -z)

  ((${#proto_files[@]} > 0)) || {
    echo "ERROR: no .proto files found in $PROTO_DIR." >&2
    exit 1
  }

  echo "Found ${#proto_files[@]} Protobuf files."
  echo "Validating descriptors with protoc."
  protoc \
    --proto_path="$PROTO_DIR" \
    --descriptor_set_out="$PROTO_DIR/generated-descriptors.pb" \
    --include_imports \
    "${proto_files[@]}"

  echo "INFO: language code generation requires configured plugin flags."
else
  echo "ERROR: install buf and configure proto/buf.yaml, or install protoc." >&2
  exit 1
fi

echo "Protobuf generation/validation completed."