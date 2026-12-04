
"""Safe local artifact storage for serialized model files and metadata."""

import json
import os
import re
import tempfile
from pathlib import Path
from typing import Any


_SAFE_NAME = re.compile(r"^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$")


class ModelStore:
    def __init__(self, root: Path):
        self.root = root.resolve()
        self.root.mkdir(parents=True, exist_ok=True)

    @staticmethod
    def _validate_name(name: str) -> str:
        if not _SAFE_NAME.fullmatch(name) or name in {".", ".."}:
            raise ValueError("Invalid artifact name")
        return name

    def _path(self, name: str, suffix: str) -> Path:
        safe_name = self._validate_name(name)
        path = (self.root / f"{safe_name}{suffix}").resolve()
        if path.parent != self.root:
            raise ValueError("Artifact path escapes model directory")
        return path

    def save_bytes(self, name: str, content: bytes) -> Path:
        if not isinstance(content, bytes):
            raise TypeError("content must be bytes")

        destination = self._path(name, ".bin")
        fd, temporary = tempfile.mkstemp(
            prefix=f".{name}-",
            suffix=".tmp",
            dir=self.root,
        )
        try:
            with os.fdopen(fd, "wb") as stream:
                stream.write(content)
                stream.flush()
                os.fsync(stream.fileno())
            os.replace(temporary, destination)
        except Exception:
            try:
                os.unlink(temporary)
            except FileNotFoundError:
                pass
            raise
        return destination

    def load_bytes(self, name: str) -> bytes:
        return self._path(name, ".bin").read_bytes()

    def save_metadata(self, name: str, metadata: dict[str, Any]) -> Path:
        destination = self._path(name, ".json")
        fd, temporary = tempfile.mkstemp(
            prefix=f".{name}-",
            suffix=".tmp",
            dir=self.root,
            text=True,
        )
        try:
            with os.fdopen(fd, "w", encoding="utf-8") as stream:
                json.dump(metadata, stream, sort_keys=True, allow_nan=False)
                stream.flush()
                os.fsync(stream.fileno())
            os.replace(temporary, destination)
        except Exception:
            try:
                os.unlink(temporary)
            except FileNotFoundError:
                pass
            raise
        return destination

    def load_metadata(self, name: str) -> dict[str, Any]:
        value = json.loads(self._path(name, ".json").read_text("utf-8"))
        if not isinstance(value, dict):
            raise ValueError("Model metadata must be a JSON object")
        return value

    def exists(self, name: str) -> bool:
        return self._path(name, ".bin").is_file()

    def delete(self, name: str) -> bool:
        artifact = self._path(name, ".bin")
        metadata = self._path(name, ".json")
        existed = artifact.exists() or metadata.exists()
        artifact.unlink(missing_ok=True)
        metadata.unlink(missing_ok=True)
        return existed
