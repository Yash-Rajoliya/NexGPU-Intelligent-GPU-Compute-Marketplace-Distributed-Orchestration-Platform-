from decimal import Decimal


def uniform_clearing_price(
    accepted_prices: list[Decimal],
    rejected_prices: list[Decimal],
    reserve_price: Decimal,
) -> Decimal:
    """Simplified uniform-price auction: reserve or highest accepted losing offer."""
    if reserve_price < 0:
        raise ValueError("reserve_price cannot be negative")

    if not accepted_prices:
        return reserve_price

    if any(price < 0 for price in accepted_prices + rejected_prices):
        raise ValueError("prices cannot be negative")

    marginal_loser = max(rejected_prices, default=reserve_price)
    return max(reserve_price, min(min(accepted_prices), marginal_loser))


def test_clearing_price_respects_reserve():
    assert uniform_clearing_price(
        [Decimal("2.00")], [], Decimal("1.00")
    ) == Decimal("1.00")


def test_clearing_price_is_bounded_by_accepted_price():
    price = uniform_clearing_price(
        [Decimal("5.00"), Decimal("4.00")],
        [Decimal("3.00")],
        Decimal("1.00"),
    )
    assert price == Decimal("3.00")


def test_no_winners_means_reserve_price():
    assert uniform_clearing_price([], [], Decimal("1.25")) == Decimal("1.25")