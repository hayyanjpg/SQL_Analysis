"""Test ask end-to-end: memakai kuota LLM, hanya dijalankan nightly."""

import pytest
from playwright.sync_api import expect


@pytest.mark.ask
def test_select_question_renders_table_and_chart(workspace):
    workspace.ask("Berapa total penjualan per kategori? Tampilkan grafik.")
    run = workspace.last_run()
    expect(run).to_contain_text("baris", timeout=90000)
    expect(run.get_by_role("table")).to_be_visible()
    # ResultChart merender ResponsiveContainer -> svg.
    expect(run.locator(".recharts-responsive-container svg").first).to_be_visible()


@pytest.mark.ask
def test_dml_question_requires_confirmation_then_cancel(workspace):
    workspace.ask(
        "Tambahkan satu baris ke tabel penjualan_2026 dengan kategori 'Uji', "
        "total_harga 1, dan tanggal '2026-01-11'."
    )
    run = workspace.last_run()
    expect(run.get_by_text("Perubahan data · INSERT")).to_be_visible(timeout=90000)

    run.get_by_role("button", name="Batalkan").click()
    expect(
        run.get_by_text("Eksekusi dibatalkan oleh pengguna.")
    ).to_be_visible()
    expect(run.get_by_text("Tidak ada perubahan yang dikirim ke database.")).to_be_visible()
