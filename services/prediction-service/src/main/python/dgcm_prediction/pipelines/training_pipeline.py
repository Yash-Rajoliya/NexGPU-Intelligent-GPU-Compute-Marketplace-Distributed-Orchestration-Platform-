
"""Train a regression model from validated tabular examples."""

from dataclasses import asdict, dataclass
from typing import Sequence

import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error
from sklearn.model_selection import train_test_split


@dataclass(frozen=True)
class TrainingResult:
    model: RandomForestRegressor
    sample_count: int
    feature_names: list[str]
    mean_absolute_error: float
    target_mean: float


def train_regressor(
    rows: Sequence[dict[str, float]],
    *,
    feature_names: list[str],
    target_name: str,
    test_size: float = 0.2,
    random_state: int = 42,
    minimum_rows: int = 50,
) -> TrainingResult:
    """Train and evaluate a RandomForestRegressor.

    Rows must contain all requested features and the target. The returned
    model is not automatically promoted to production.
    """
    if len(rows) < minimum_rows:
        raise ValueError(
            f"Need at least {minimum_rows} rows; received {len(rows)}"
        )
    if not feature_names or target_name in feature_names:
        raise ValueError("Provide features distinct from the target")
    if not 0 < test_size < 0.5:
        raise ValueError("test_size must be between 0 and 0.5")

    try:
        x = np.asarray(
            [[float(row[name]) for name in feature_names] for row in rows],
            dtype=np.float64,
        )
        y = np.asarray([float(row[target_name]) for row in rows], dtype=np.float64)
    except (KeyError, TypeError, ValueError) as exc:
        raise ValueError(f"Invalid training data: {exc}") from exc

    if not np.isfinite(x).all() or not np.isfinite(y).all():
        raise ValueError("Training data contains NaN or infinite values")

    x_train, x_test, y_train, y_test = train_test_split(
        x,
        y,
        test_size=test_size,
        random_state=random_state,
    )

    model = RandomForestRegressor(
        n_estimators=200,
        max_depth=16,
        min_samples_leaf=2,
        random_state=random_state,
        n_jobs=-1,
    )
    model.fit(x_train, y_train)
    predictions = model.predict(x_test)
    mae = float(mean_absolute_error(y_test, predictions))

    return TrainingResult(
        model=model,
        sample_count=len(rows),
        feature_names=list(feature_names),
        mean_absolute_error=mae,
        target_mean=float(np.mean(y)),
    )
