"""Fixture khusus API test."""

import httpx
import pytest

from tests.conftest import (
    API_BASE_URL,
    CREDENTIALS_PRESENT,
    EMAIL,
    PASSWORD,
    SUPABASE_ANON_KEY,
    SUPABASE_URL,
)


@pytest.fixture(scope="session")
def api():
    with httpx.Client(base_url=API_BASE_URL, timeout=45.0) as client:
        yield client


@pytest.fixture(scope="session")
def token():
    """Access token Supabase untuk akun test.

    Memakai endpoint token password grant. Kunci anon bersifat publishable
    (aman di browser), jadi tidak ada service role key yang terlibat.
    """
    if not CREDENTIALS_PRESENT:
        pytest.skip("Kredensial Supabase untuk API test tidak tersedia.")

    with httpx.Client(timeout=45.0) as client:
        response = client.post(
            f"{SUPABASE_URL}/auth/v1/token?grant_type=password",
            headers={
                "apikey": SUPABASE_ANON_KEY,
                "Content-Type": "application/json",
            },
            json={"email": EMAIL, "password": PASSWORD},
        )

    if response.status_code >= 400:
        pytest.fail(
            "Gagal mendapatkan token Supabase untuk akun test: "
            f"HTTP {response.status_code}. Periksa SIFT_TEST_EMAIL / "
            "SIFT_TEST_PASSWORD dan status konfirmasi akun."
        )

    payload = response.json()
    access_token = payload.get("access_token")
    if not access_token:
        pytest.fail("Respons token Supabase tidak memuat access_token.")

    return access_token


@pytest.fixture(scope="session")
def auth_headers(token):
    return {"Authorization": f"Bearer {token}"}
