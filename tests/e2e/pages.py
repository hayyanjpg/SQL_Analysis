"""Page Object untuk alur SIFT. Selector mengikuti atribut/role yang sudah ada di UI."""

from pathlib import Path

from playwright.sync_api import Page, expect


class LoginPage:
    def __init__(self, page: Page):
        self.page = page

    def goto(self, base_url: str) -> None:
        self.page.goto(base_url, wait_until="domcontentloaded")

    def login(self, email: str, password: str) -> None:
        self.page.get_by_role("button", name="Kata sandi").click()
        self.page.locator("#auth-email").fill(email)
        self.page.locator("#auth-password").fill(password)
        self.page.get_by_role("button", name="Masuk", exact=True).click()

    def expect_error(self, text: str) -> None:
        expect(self.page.get_by_role("alert")).to_contain_text(text, timeout=30000)


class WorkspacePage:
    def __init__(self, page: Page, base_url: str):
        self.page = page
        self.base_url = base_url

    def goto(self) -> None:
        self.page.goto(self.base_url, wait_until="domcontentloaded")

    def wait_ready(self) -> None:
        expect(self.page.locator("#question")).to_be_visible(timeout=60000)

    def ask(self, question: str) -> None:
        self.page.locator("#question").fill(question)
        self.page.get_by_role("button", name="Jalankan").click()

    def last_run(self):
        return self.page.locator("article").filter(has_text="Sift / Run").last

    def open_upload(self) -> None:
        self.page.get_by_role("button", name="Unggah dataset").click()
        expect(self.page.get_by_role("dialog")).to_be_visible()

    def upload(self, path: Path, replace: bool = False) -> None:
        self.open_upload()
        self.page.locator("input[type=file]").set_input_files(str(path))
        if replace:
            self.page.get_by_role("button", name="Ganti", exact=True).click()
        self.page.get_by_role("button", name="Unggah file").click()

    def close_upload(self) -> None:
        self.page.get_by_role("dialog").get_by_role(
            "button", name="Tutup", exact=True
        ).click()

    def expect_toast(self, text: str) -> None:
        expect(self.page.get_by_role("status")).to_contain_text(text, timeout=60000)

    def expect_table_in_scope(self, table: str) -> None:
        trigger = self.page.locator('button[aria-haspopup="true"]').filter(
            has_text="Cakupan tabel"
        )
        trigger.click()
        expect(self.page.get_by_text(table, exact=False).first).to_be_visible(
            timeout=60000
        )
        self.page.keyboard.press("Escape")

    def open_history(self) -> None:
        self.page.get_by_role("button", name="Buka dasbor riwayat").click()
        expect(
            self.page.get_by_role("dialog", name="Dasbor riwayat")
        ).to_be_visible()

    def horizontal_overflow(self) -> bool:
        return self.page.evaluate(
            "document.documentElement.scrollWidth > window.innerWidth + 1"
        )
