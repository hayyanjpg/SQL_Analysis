"""Pemeriksaan tampilan mobile dan panel riwayat."""

from playwright.sync_api import expect


def test_mobile_viewport_has_no_horizontal_overflow(workspace):
    workspace.page.set_viewport_size({"width": 390, "height": 844})
    assert workspace.horizontal_overflow() is False


def test_history_dialog_opens_and_closes(workspace):
    workspace.open_history()
    dialog = workspace.page.get_by_role("dialog", name="Dasbor riwayat")
    expect(dialog).to_be_visible()
    dialog.get_by_role("button", name="Tutup dasbor").first.click()
    expect(dialog).to_be_hidden()
