"""Event-driven execution engine coordinating clock, state, and metrics."""

from __future__ import annotations

from datetime import datetime, timezone
from typing import Any

from simulator.engine.clock import SimulationClock
from simulator.engine.event_loop import EventLoop, EventHandler, SimulationEvent
from simulator.engine.metrics_collector import MetricsCollector
from simulator.engine.state_manager import SimulationStateManager


class EventEngine:
    """Wraps EventLoop with SimulationClock, state tracking, and metrics."""

    def __init__(self, start_time: datetime | None = None) -> None:
        ts = start_time or datetime.now(timezone.utc)
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")

        self.clock = SimulationClock(start_time=ts)
        self.loop = EventLoop(start_time=ts)
        self.state = SimulationStateManager()
        self.metrics = MetricsCollector()

    @property
    def current_time(self) -> datetime:
        return self.loop.current_time

    def register_handler(self, kind: str, handler: EventHandler) -> None:
        self.loop.register_handler(kind, handler)

    def schedule(self, event: SimulationEvent) -> None:
        self.loop.schedule(event)

    def schedule_many(self, events: list[SimulationEvent]) -> None:
        self.loop.schedule_many(events)

    def record(self, kind: str, **fields: Any) -> None:
        ts = self.loop.current_time
        self.clock.advance_to(ts)
        self.state.mark_updated(ts)
        self.metrics.record_event(ts.isoformat(), kind, **fields)

    def run(self, *, until: datetime | None = None) -> dict[str, Any]:
        self.loop.run(until=until)
        self.clock.advance_to(self.loop.current_time)
        self.state.mark_updated(self.loop.current_time)
        return {
            "start_time": self.clock.current_time.isoformat()
            if False
            else self.loop.start_time.isoformat(),
            "end_time": self.loop.current_time.isoformat(),
            "state": self.state.summary(),
            "metrics": self.metrics.as_dict(),
            "pending_events": self.loop.pending_events,
        }