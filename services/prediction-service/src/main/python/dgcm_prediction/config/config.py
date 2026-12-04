
"""Centralized environment-backed settings."""

from functools import lru_cache
from pathlib import Path

from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_prefix="DGCM_",
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    environment: str = "development"
    log_level: str = "INFO"
    cors_origins: list[str] = Field(default_factory=list)

    model_directory: Path = Path("/app/models")
    feature_store_path: Path = Path("/app/data/features.jsonl")

    minimum_training_rows: int = Field(default=50, ge=10)
    test_size: float = Field(default=0.2, gt=0.0, lt=0.5)
    random_state: int = 42

    prediction_timeout_seconds: float = Field(default=5.0, gt=0.0)
    maximum_batch_size: int = Field(default=500, ge=1, le=10000)

    capacity_smoothing_alpha: float = Field(default=0.35, gt=0.0, le=1.0)
    default_gpu_hourly_rate: float = Field(default=2.0, ge=0.0)

    @field_validator("log_level")
    @classmethod
    def validate_log_level(cls, value: str) -> str:
        normalized = value.upper()
        allowed = {"DEBUG", "INFO", "WARNING", "ERROR", "CRITICAL"}
        if normalized not in allowed:
            raise ValueError(f"log_level must be one of {sorted(allowed)}")
        return normalized

    @field_validator("environment")
    @classmethod
    def validate_environment(cls, value: str) -> str:
        normalized = value.lower()
        if normalized not in {"development", "test", "staging", "production"}:
            raise ValueError("Unsupported environment")
        return normalized


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    return Settings()
