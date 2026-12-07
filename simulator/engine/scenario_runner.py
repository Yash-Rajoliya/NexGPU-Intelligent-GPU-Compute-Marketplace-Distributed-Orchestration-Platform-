"""Executes named or custom marketplace simulation scenarios with fresh state."""

from __future__ import annotations

import json
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Any

from simulator.engine.simulator import Simulator
from simulator.generators.failure_generator import FailureGenerator
from simulator.generators.gpu_generator import GPUGenerator
from simulator.generators.provider_generator import ProviderGenerator
from simulator.generators.workload_generator import WorkloadGenerator


class ScenarioRunner:
    """Loads scenario definitions and runs reproducible, isolated simulations."""

    def __init__(self, scenarios_dir: str | Path | None = None) -> None:
        if scenarios_dir is None:
            scenarios_dir = Path(__file__).resolve().parent.parent / "scenarios"
        self.scenarios_dir = Path(scenarios_dir)
        self.last_result: dict[str, Any] | None = None

    def load_scenario(self, name_or_path: str | Path) -> dict[str, Any]:
        candidate = Path(name_or_path)
        if candidate.is_file():
            path = candidate
        else:
            clean = str(name_or_path).removesuffix(".json")
            path = self.scenarios_dir / f"{clean}.json"

        if not path.is_file():
            raise FileNotFoundError(f"Scenario configuration not found: {path}")

        return json.loads(path.read_text(encoding="utf-8"))

    def run_scenario(
        self,
        name_or_path: str | Path,
        *,
        start_time: datetime | None = None,
    ) -> dict[str, Any]:
        spec = self.load_scenario(name_or_path)
        start = start_time or datetime(2026, 12, 7, 0, 0, 0, tzinfo=timezone.utc)
        if start.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        start_utc = start.astimezone(timezone.utc)

        seed = int(spec.get("seed", 1000))
        duration_seconds = int(spec.get("duration_seconds", 3600))
        prov_cfg = spec.get("providers", {})
        wl_cfg = spec.get("workloads", {})
        mkt_cfg = spec.get("market", {})
        fault_cfg = spec.get("faults", {})

        regions = tuple(
            prov_cfg.get("regions", ["ap-south-1", "us-east-1", "eu-west-1"])
        )
        models = tuple(
            prov_cfg.get("gpu_models", ["A10", "A100-40GB", "A100-80GB", "H100", "L4"])
        )

        gpu_gen = GPUGenerator(seed=seed + 1, models=models)
        prov_gen = ProviderGenerator(seed=seed + 2, gpu_generator=gpu_gen)
        providers, clusters, gpus = prov_gen.generate_with_inventory(
            int(prov_cfg.get("count", 4)),
            gpus_per_provider=int(prov_cfg.get("gpus_per_provider", 8)),
            clusters_per_provider=int(prov_cfg.get("clusters_per_provider", 1)),
            regions=regions,
        )

        wl_gen = WorkloadGenerator(
            seed=seed + 3,
            tenant_count=int(wl_cfg.get("tenant_count", 10)),
            arrival_interval_seconds=float(
                wl_cfg.get("arrival_interval_seconds", 30.0)
            ),
            gpu_counts=tuple(wl_cfg.get("gpu_counts", [1, 2, 4])),
            memory_gib_values=tuple(wl_cfg.get("memory_gib_values", [24, 40, 80])),
            duration_seconds_range=tuple(
                wl_cfg.get("duration_seconds_range", [300, 2400])
            ),
            max_queue_wait_seconds=int(wl_cfg.get("max_queue_wait_seconds", 900)),
        )
        workloads = wl_gen.generate(
            int(wl_cfg.get("count", 40)),
            start_time=start_utc,
        )

        sim = Simulator(
            start_time=start_utc,
            providers=providers,
            clusters=clusters,
            gpus=gpus,
            workloads=workloads,
            demand_multiplier=float(mkt_cfg.get("demand_multiplier", 1.0)),
            market_refresh_interval_seconds=max(
                1, int(mkt_cfg.get("auction_interval_seconds", 300))
            ),
        )
        sim.reset(start_utc)

        failure_gen = FailureGenerator(seed=seed + 4)
        fault_events = failure_gen.generate(
            start=start_utc,
            duration_seconds=duration_seconds,
            provider_ids=[p.id for p in providers],
            failure_rate_per_hour=float(fault_cfg.get("failure_rate_per_hour", 0.02)),
            mean_recovery_seconds=int(fault_cfg.get("mean_recovery_seconds", 180)),
        )
        sim.schedule_initial_events(
            until=start_utc + timedelta(seconds=duration_seconds)
        )
        sim.engine.schedule_many(fault_events)

        until = start_utc + timedelta(seconds=duration_seconds)
        sim_result = sim.run(until=until)
        sim_result["scenario"] = spec.get("name", str(name_or_path))
        self.last_result = sim_result
        return sim_result