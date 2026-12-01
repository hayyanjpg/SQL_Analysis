"""Konfigurasi bersama untuk test suite SIFT."""

import os

BASE_URL = os.getenv("SIFT_BASE_URL", "https://sql-analysis.vercel.app").rstrip("/")
API_BASE_URL = os.getenv(
    "SIFT_API_BASE_URL", "https://sql-analysis-el64.vercel.app"
).rstrip("/")
SUPABASE_URL = os.getenv("SIFT_SUPABASE_URL", "").rstrip("/")
SUPABASE_ANON_KEY = os.getenv("SIFT_SUPABASE_ANON_KEY", "")
EMAIL = os.getenv("SIFT_TEST_EMAIL", "")
PASSWORD = os.getenv("SIFT_TEST_PASSWORD", "")

CREDENTIALS_PRESENT = all([SUPABASE_URL, SUPABASE_ANON_KEY, EMAIL, PASSWORD])


def require_credentials():
    """Lewati test bila kredensial tidak tersedia (mis. fork / PR eksternal)."""
    if not CREDENTIALS_PRESENT:
        import pytest

        pytest.skip(
            "Kredensial test SIFT tidak tersedia. "
            "Set SIFT_SUPABASE_URL, SIFT_SUPABASE_ANON_KEY, "
            "SIFT_TEST_EMAIL, dan SIFT_TEST_PASSWORD."
        )
