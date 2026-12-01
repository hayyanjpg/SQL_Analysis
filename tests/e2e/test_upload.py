"""Upload CSV dan alur konfirmasi file SQL destruktif (tanpa LLM)."""

from pathlib import Path

from playwright.sync_api import expect

FIXTURES = Path(__file__).parents[1] / "fixtures"


def test_upload_csv_creates_table(workspace):
    workspace.upload(FIXTURES / "penjualan_2026.csv", replace=True)
    workspace.expect_toast("Berhasil")
    workspace.expect_table_in_scope("penjualan_2026")


def test_destructive_sql_requires_explicit_ack(workspace):
    workspace.open_upload()
    workspace.page.locator("input[type=file]").set_input_files(
        str(FIXTURES / "destructive.sql")
    )
    workspace.page.get_by_role("button", name="Unggah file").click()

    dialog = workspace.page.get_by_role("dialog")
    expect(dialog.get_by_text("Perintah berisiko terdeteksi")).to_be_visible(
        timeout=60000
    )
    confirm = dialog.get_by_role("button", name="Konfirmasi & jalankan")
    expect(confirm).to_be_disabled()

    dialog.get_by_role("checkbox").check()
    expect(confirm).to_be_enabled()

    # Sengaja tidak dikonfirmasi: dataset uji tidak boleh berubah.
    workspace.close_upload()
