from dataclasses import dataclass
from decimal import Decimal


@dataclass(frozen=True)
class LedgerEntry:
    entry_id: str
    account_id: str
    amount: Decimal
    entry_type: str


class Ledger:
    def __init__(self):
        self.entries: dict[str, LedgerEntry] = {}

    def post(self, entry: LedgerEntry) -> None:
        if entry.entry_id in self.entries:
            raise ValueError("Duplicate ledger entry")
        if entry.amount <= 0:
            raise ValueError("Amount must be positive")
        if entry.entry_type not in {"debit", "credit"}:
            raise ValueError("Unsupported entry type")
        self.entries[entry.entry_id] = entry

    def balance(self, account_id: str) -> Decimal:
        balance = Decimal("0")
        for entry in self.entries.values():
            if entry.account_id != account_id:
                continue
            balance += entry.amount if entry.entry_type == "credit" else -entry.amount
        return balance


def test_ledger_balance_reflects_debits_and_credits():
    ledger = Ledger()
    ledger.post(LedgerEntry("1", "tenant-a", Decimal("100"), "credit"))
    ledger.post(LedgerEntry("2", "tenant-a", Decimal("25"), "debit"))

    assert ledger.balance("tenant-a") == Decimal("75")


def test_duplicate_entry_is_rejected():
    import pytest

    ledger = Ledger()
    entry = LedgerEntry("1", "tenant-a", Decimal("10"), "credit")
    ledger.post(entry)

    with pytest.raises(ValueError, match="Duplicate"):
        ledger.post(entry)


def test_accounts_are_isolated():
    ledger = Ledger()
    ledger.post(LedgerEntry("1", "tenant-a", Decimal("10"), "credit"))

    assert ledger.balance("tenant-b") == Decimal("0")