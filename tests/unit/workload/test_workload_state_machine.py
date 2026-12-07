from enum import Enum


class State(str, Enum):
    SUBMITTED = "SUBMITTED"
    QUEUED = "QUEUED"
    SCHEDULED = "SCHEDULED"
    RUNNING = "RUNNING"
    CHECKPOINTING = "CHECKPOINTING"
    SUCCEEDED = "SUCCEEDED"
    FAILED = "FAILED"
    CANCELLED = "CANCELLED"


TRANSITIONS = {
    State.SUBMITTED: {State.QUEUED, State.CANCELLED, State.FAILED},
    State.QUEUED: {State.SCHEDULED, State.CANCELLED, State.FAILED},
    State.SCHEDULED: {State.RUNNING, State.QUEUED, State.FAILED, State.CANCELLED},
    State.RUNNING: {
        State.CHECKPOINTING, State.SUCCEEDED, State.FAILED, State.CANCELLED
    },
    State.CHECKPOINTING: {State.RUNNING, State.QUEUED, State.FAILED},
    State.SUCCEEDED: set(),
    State.FAILED: set(),
    State.CANCELLED: set(),
}


def transition(current: State, target: State) -> State:
    if target not in TRANSITIONS[current]:
        raise ValueError(f"Illegal transition: {current.value} -> {target.value}")
    return target


def test_normal_execution_path():
    state = State.SUBMITTED
    for target in (State.QUEUED, State.SCHEDULED, State.RUNNING, State.SUCCEEDED):
        state = transition(state, target)

    assert state == State.SUCCEEDED


def test_terminal_state_cannot_restart():
    import pytest

    with pytest.raises(ValueError):
        transition(State.SUCCEEDED, State.QUEUED)


def test_running_workload_can_checkpoint_and_resume():
    state = transition(State.RUNNING, State.CHECKPOINTING)
    assert transition(state, State.RUNNING) == State.RUNNING


def test_invalid_transition_is_rejected():
    import pytest

    with pytest.raises(ValueError):
        transition(State.SUBMITTED, State.RUNNING)