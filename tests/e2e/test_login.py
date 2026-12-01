"""Alur autentikasi UI."""

from playwright.sync_api import expect

from tests.conftest import EMAIL, PASSWORD, require_credentials
from tests.e2e.pages import LoginPage


def test_valid_credentials_open_workspace(workspace):
    expect(workspace.page.get_by_role("button", name="Keluar dari akun")).to_be_visible()


def test_wrong_password_shows_readable_error(browser):
    require_credentials()

    context = browser.new_context(viewport={"width": 1280, "height": 800})
    page = context.new_page()
    try:
        login = LoginPage(page)
        login.goto("https://sql-analysis.vercel.app")
        login.login(EMAIL, PASSWORD + "_invalid")
        login.expect_error("Email atau kata sandi salah.")
    finally:
        context.close()
