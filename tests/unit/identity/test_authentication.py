import hashlib
import hmac


def verify_token_signature(
    token_signature: str,
    expected_signature: str,
) -> bool:
    if not token_signature or not expected_signature:
        return False
    return hmac.compare_digest(token_signature, expected_signature)


def fingerprint_token(token: str) -> str:
    """Non-reversible fingerprint for logs and correlation, not token validation."""
    return hashlib.sha256(token.encode("utf-8")).hexdigest()


def test_valid_signature_is_accepted():
    assert verify_token_signature("sig-a", "sig-a") is True


def test_invalid_signature_is_rejected():
    assert verify_token_signature("sig-a", "sig-b") is False


def test_empty_signature_is_rejected():
    assert verify_token_signature("", "sig-a") is False


def test_token_fingerprint_does_not_expose_raw_token():
    fingerprint = fingerprint_token("sensitive-token")

    assert fingerprint != "sensitive-token"
    assert len(fingerprint) == 64