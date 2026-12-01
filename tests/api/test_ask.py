"""Test yang memanggil LLM. Diberi marker `ask` agar hanya jalan saat nightly."""

from pathlib import Path

import pytest

CSV_FIXTURE = Path(__file__).parents[1] / "fixtures" / "penjualan_2026.csv"


@pytest.fixture(scope="module")
def uploaded_table(api, auth_headers):
    with CSV_FIXTURE.open("rb") as handle:
        response = api.post(
            "/api/upload?if_exists=replace",
            headers=auth_headers,
            files={"file": ("penjualan_2026.csv", handle, "text/csv")},
        )
    assert response.status_code == 200, response.text[:300]
    return response.json()["table_name"]


@pytest.mark.ask
@pytest.mark.auth
def test_select_question_returns_sql_columns_and_rows(api, auth_headers, uploaded_table):
    response = api.post(
        "/api/ask",
        headers=auth_headers,
        json={
            "question": "Berapa total penjualan per kategori?",
            "tables": [uploaded_table],
        },
    )
    assert response.status_code == 200, response.text[:300]

    body = response.json()
    assert body["sql"].lstrip().upper().startswith(("SELECT", "WITH"))
    assert body["columns"]
    assert body["rows"]
    assert body["row_count"] == len(body["rows"])
    assert response.headers.get("x-llm-provider")


@pytest.mark.ask
@pytest.mark.auth
def test_dml_question_returns_proposal_without_executing(api, auth_headers, uploaded_table):
    response = api.post(
        "/api/ask",
        headers=auth_headers,
        json={
            "question": (
                "Tambahkan satu baris ke tabel penjualan_2026 dengan kategori 'Uji', "
                "total_harga 1, dan tanggal '2026-01-11'."
            ),
            "tables": [uploaded_table],
        },
    )
    assert response.status_code == 200, response.text[:300]

    body = response.json()
    assert body["status"] == "require_confirmation"
    assert body["query"].lstrip().upper().startswith("INSERT")
    assert "rows" not in body, "DML tidak boleh langsung mengembalikan hasil eksekusi"
