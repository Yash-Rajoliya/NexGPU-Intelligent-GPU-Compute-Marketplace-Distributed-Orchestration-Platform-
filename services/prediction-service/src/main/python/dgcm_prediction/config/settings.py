from __future__ import annotations

from pathlib import Path
from typing import Any

import yaml
from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


def _load_yaml_defaults() -> dict[str, Any]:
    resources_path = Path(__file__).resolve().parent.parent / "resources" / "application.yml"
    if not resources_path.exists():
        return {}
    with resources_path.open("r", encoding="utf-8") as fh:
        data = yaml.safe_load(fh) or {}
    server = data.get("server", {})
    prediction = data.get("prediction", {})
    return {
        "host": server.get("host", "0.0.0.0"),
        "port": server.get("port", 8088),
        "log_level": server.get("log_level", "INFO"),
        "default_gpu_model": prediction.get("default_gpu_model", "H100-SXM5"),
        "default_confidence_level": prediction.get("default_confidence_level", 0.90),
        "memory_safety_headroom": prediction.get("memory_safety_headroom", 1.15),
    }


_YAML_DEFAULTS = _load_yaml_defaults()


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="DGCM_PREDICTION_", extra="ignore")

    service_name: str = "dgcm-prediction-service"
    host: str = Field(default_factory=lambda: _YAML_DEFAULTS.get("host", "0.0.0.0"))
    port: int = Field(default_factory=lambda: int(_YAML_DEFAULTS.get("port", 8088)))
    log_level: str = Field(default_factory=lambda: str(_YAML_DEFAULTS.get("log_level", "INFO")))
    default_gpu_model: str = Field(
        default_factory=lambda: str(_YAML_DEFAULTS.get("default_gpu_model", "H100-SXM5"))
    )
    default_confidence_level: float = Field(
        default_factory=lambda: float(_YAML_DEFAULTS.get("default_confidence_level", 0.90))
    )
    memory_safety_headroom: float = Field(
        default_factory=lambda: float(_YAML_DEFAULTS.get("memory_safety_headroom", 1.15))
    )


settings = Settings()