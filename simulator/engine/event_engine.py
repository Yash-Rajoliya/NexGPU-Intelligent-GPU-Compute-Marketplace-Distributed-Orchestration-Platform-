"""Event-driven execution engine with deterministic collision tie-breaking."""

from __future__ import annotations

from datetime import datetime, timezone
from typing import Any

from simulator.engine.clock import SimulationClock
from simulator.engine.event_loop import EventHandler, EventLoop, SimulationEvent
from simulator.engine.metrics_collector import MetricsCollector
from simulator.engine.state_manager import SimulationStateManager

# Deterministic priority order when multiple events share the exact same timestamp.
EVENT_COLLISION_PRIORITY: dict[str, int] = {
    "provider_failure": 10,
    "provider_recovery": 20,
    "market_refresh": 30,
    "workload_complete": 40,
    "checkpoint": 50,
    "workload_submit": 60,
    "retry_schedule": 70,
}


class EventEngine:
    """Coordinates EventLoop, SimulationClock, state registry, and metrics."""

    def __init__(self, start_time: datetime | None = None) -> None:
        ts = start_time or datetime.now(timezone.utc)
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        utc_ts = ts.astimezone(timezone.utc)

        self.start_time = utc_ts
        self.clock = SimulationClock(start_time=utc_ts)
        self.loop = EventLoop(start_time=utc_ts)
        self.state = SimulationStateManager()
        self.metrics = MetricsCollector()
        self._sequence: int = 0

    @property
    def current_time(self) -> datetime:
        return self.loop.current_time

    def reset(self, start_time: datetime | None = None) -> None:
        ts = start_time or self.start_time
        if ts.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        utc_ts = ts.astimezone(timezone.utc)
        self.start_time = utc_ts
        self.clock.reset(utc_ts)
        self.loop = EventLoop(start_time=utc_ts)
        self.metrics.reset()
        self.state.reset_for_run(utc_ts)
        self._sequence = 0

    def register_handler(self, kind: str, handler: EventHandler) -> None:
        self.loop.register_handler(kind, handler)

    def _normalize_event(self, event: SimulationEvent) -> SimulationEvent:
        at_utc = (
            event.at.astimezone(timezone.utc)
            if event.at.tzinfo is not None
            else event.at.replace(tzinfo=timezone.utc)
        )
        if at_utc < self.clock.current_time:
            at_utc = self.clock.current_time

        self._sequence += 1
        priority = EVENT_COLLISION_PRIORITY.get(event.kind, 50)
        payload = dict(event.payload)
        payload.setdefault("_order_priority", priority)
        payload.setdefault("_order_seq", self._sequence)

        return SimulationEvent(
            at=at_utc,
            kind=event.kind,
            payload=payload,
        )

    def schedule(self, event: SimulationEvent) -> None:
        self.loop.schedule(self._normalize_event(event))

    def schedule_many(self, events: list[SimulationEvent]) -> None:
        ordered = sorted(
            events,
            key=lambda ev: (
                ev.at.astimezone(timezone.utc)
                if ev.at.tzinfo is not None
                else ev.at.replace(tzinfo=timezone.utc),
                EVENT_COLLISION_PRIORITY.get(ev.kind, 50),
            ),
        )
        for ev in ordered:
            self.schedule(ev)

    def record(self, kind: str, **fields: Any) -> None:
        ts = self.loop.current_time.astimezone(timezone.utc)
        self.clock.advance_to(ts)
        self.state.mark_updated(ts)
        self.metrics.record_event(ts.isoformat(), kind, **fields)

    def run(self, *, until: datetime | None = None) -> dict[str, Any]:
        until_utc = None
        if until is not None:
            if until.tzinfo is None:
                raise ValueError("until must be timezone-aware")
            until_utc = until.astimezone(timezone.utc)

        self.loop.run(until=until_utc)
        final_ts = self.loop.current_time.astimezone(timezone.utc)
        self.clock.advance_to(final_ts)
        self.state.mark_updated(final_ts)

        return {
            "start_time": self.start_time.isoformat(),
            "end_time": final_ts.isoformat(),
            "state": self.state.summary(),
            "metrics": self.metrics.as_dict(),
            "pending_events": self.loop.pending_events,
        }