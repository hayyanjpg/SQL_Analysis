"""Fixture browser dan sesi login untuk E2E Playwright."""

from pathlib import Path

import pytest
from playwright.sync_api import sync_playwright

from tests.conftest import (
    BASE_URL,
    EMAIL,
    PASSWORD,
    require_credentials,
)
from tests.e2e.pages import LoginPage, WorkspacePage


@pytest.fixture(scope="session")
def browser():
    with sync_playwright() as playwright:
        instance = playwright.chromium.launch(headless=True, args=["--no-sandbox"])
        yield instance
        instance.close()


@pytest.fixture(scope="session")
def storage_state(browser, tmp_path_factory):
    """Login sekali, lalu pakai ulang storageState agar tidak spam auth."""
    require_credentials()

    path = tmp_path_factory.mktemp("sift-e2e") / "storage-state.json"
    context = browser.new_context(viewport={"width": 1280, "height": 800})
    page = context.new_page()

    login = LoginPage(page)
    login.goto(BASE_URL)
    login.login(EMAIL, PASSWORD)
    WorkspacePage(page, BASE_URL).wait_ready()

    context.storage_state(path=str(path))
    context.close()
    return str(path)


@pytest.fixture
def workspace(browser, storage_state):
    context = browser.new_context(
        storage_state=storage_state,
        viewport={"width": 1280, "height": 800},
    )
    page = context.new_page()
    app = WorkspacePage(page, BASE_URL)
    app.goto()
    app.wait_ready()
    yield app
    context.close()


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    if report.when != "call" or not report.failed:
        return

    app = item.funcargs.get("workspace")
    if app is None:
        return

    target = Path("artifacts")
    target.mkdir(exist_ok=True)
    try:
        if not app.page.is_closed():
            app.page.screenshot(
                path=str(target / f"{item.name}.png"), full_page=True
            )
    except Exception:
        pass
