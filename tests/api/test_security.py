"""Aturan keamanan yang bisa diuji tanpa memanggil LLM."""

import pytest

CASES = [
    ("select pada endpoint konfirmasi", "SELECT 1 FROM penjualan_2026", 400),
    ("update tanpa where", "UPDATE penjualan_2026 SET kategori = 'Uji'", 400),
    ("delete tanpa where", "DELETE FROM penjualan_2026", 400),
    ("ddl", "DROP TABLE penjualan_2026", 400),
    ("multi statement", "SELECT 1; SELECT 2", 400),
]


@pytest.mark.auth
@pytest.mark.parametrize("name,query,expected", CASES, ids=[c[0] for c in CASES])
def test_execute_confirmed_rejects_unsafe_sql(api, auth_headers, name, query, expected):
    response = api.post(
        "/api/execute_confirmed",
        headers=auth_headers,
        json={"query": query},
    )
    assert response.status_code == expected, (
        f"{name}: expected {expected}, got {response.status_code} "
        f"{response.text[:200]}"
    )
