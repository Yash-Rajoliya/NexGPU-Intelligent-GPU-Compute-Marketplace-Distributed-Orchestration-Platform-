
import pytest

from models.market_price import MarketPriceModel
from pipelines.inference_pipeline import run_prediction


def test_market_price_uses_median_of_observations():
    model = MarketPriceModel()
    for rate in [1.0, 2.0, 3.0, 100.0]:
        model.add_observation(rate)

    result = model.predict(utilization=0.5)

    assert result.predicted_hourly_rate == pytest.approx(2.5)
    assert result.comparable_observations == 4


def test_market_price_increases_with_utilization():
    model = MarketPriceModel()
    model.add_observation(10.0)

    low = model.predict(utilization=0.0)
    high = model.predict(utilization=1.0)

    assert high.predicted_hourly_rate > low.predicted_hourly_rate


def test_market_price_requires_observations():
    model = MarketPriceModel()

    with pytest.raises(ValueError):
        model.predict()


def test_market_price_inference_contract():
    result = run_prediction(
        "market_price",
        {
            "utilization": 0.8,
            "available_gpu_count": 20,
            "requested_gpu_count": 30,
            "historical_hourly_rates": [2.0, 4.0, 6.0],
        },
    )

    assert result["prediction_type"] == "market_price"
    assert result["prediction"] > 0
    assert result["unit"] == "currency/GPU-hour"
    assert result["comparable_observations"] == 3
