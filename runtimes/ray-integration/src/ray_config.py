
## Part 2 — Ray Runtime (Python)

### 27. `runtimes/ray-integration/src/ray_config.py`

```python
"""Validated configuration for the DGCM Ray integration."""

from functools import lru_cache
from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class RayConfig(BaseSettings):
    model_config = SettingsConfigDict(
        env_prefix="DGCM_RAY_",
        env_file=".env",
        extra="ignore",
    )

    ray_address: str = "auto"
    namespace: str = "dgcm"
    dashboard_address: str = "127.0.0.1"
    dashboard_port: int = Field(default=8265, ge=1, le=65535)
    api_host: str = "0.0.0.0"
    api_port: int = Field(default=8081, ge=1, le=65535)
    request_timeout_seconds: float = Field(default=10.0, gt=0, le=300)
    max_pending_jobs: int = Field(default=1000, ge=1)
    default_num_cpus: float = Field(default=1.0, gt=0)
    default_num_gpus: float = Field(default=0.0, ge=0)
    checkpoint_root: str = "/var/lib/dgcm/ray-checkpoints"
    service_token: str = ""
    require_auth: bool = True
    metrics_enabled: bool = True

    @field_validator("namespace")
    @classmethod
    def namespace_must_be_safe(cls, value: str) -> str:
        if not value or len(value) > 128 or any(c.isspace() for c in value):
            raise ValueError("namespace must be non-empty, whitespace-free, and = DIL0")
        return number