"""Deterministic discrete-event loop for simulation events."""

from __future__ import annotations

import heapq
import itertools
from dataclasses import dataclass, field
from datetime import datetime
from typing import Any, Callable


@dataclass(order=True)
class _QueuedEvent:
    at: datetime
    sequence: int
    event: "SimulationEvent" = field(compare=False)


@dataclass(frozen=True)
class SimulationEvent:
    at: datetime
    kind: str
    payload: dict[str, Any] = field(default_factory=dict)


class EventLoop:
    """Process events chronologically with deterministic tie-breaking."""

    def __init__(self, *, start_time: datetime) -> None:
        if start_time.tzinfo is None:
            raise ValueError("start_time must be timezone-aware")
        self.current_time = start_time
        self._queue: list[_QueuedEvent] = []
        self._sequence = itertools.count()
        self._handlers: dict[str, Callable[[SimulationEvent], None]] = {}
        self.processed_events = 0

    def register_handler(
        self,
        kind: str,
        handler: Callable[[SimulationEvent], None],
    ) -> None:
        self._handlers[kind] = handler

    def schedule(self, event: SimulationEvent) -> None:
        if event.at.tzinfo is None:
            raise ValueError("event timestamp must be timezone-aware")
        if event.at < self.current_time:
            raise ValueError("cannot schedule an event in the past")
        heapq.heappush(
            self._queue,
            _QueuedEvent(event.at, next(self._sequence), event),
        )

    def run(self, *, until: datetime | None = None, max_events: int = 1_000_000) -> int:
        if until is not None and until.tzinfo is None:
            raise ValueError("until must be timezone-aware")
        if max_events < 1:
            raise ValueError("max_events must be positive")

        processed = 0
        while self._queue and processed < max_events:
            queued = self._queue[0]
            if until is not None and queued.at > until:
                break

            heapq.heappop(self._queue)
            self.current_time = queued.at
            handler = self._handlers.get(queued.event.kind)
            if handler is None:
                raise KeyError(f"no handler registered for {queued.event.kind!r}")

            handler(queued.event)
            processed += 1
            self.processed_events += 1

        if processed >= max_events and self._queue:
            raise RuntimeError("event limit reached; possible event loop runaway")

        if until is not None and self.current_time < until:
            self.current_time = until
        return processed

    @property
    def pending_events(self) -> int:
        return len(self._queue)