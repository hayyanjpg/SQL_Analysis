"""Verifikasi bahwa endpoint data benar-benar menolak request tanpa token."""

import pytest

ENDPOINTS = [
    ("get", "/api/auth/me"),
    ("get", "/api/quota"),
    ("get", "/api/tables"),
    ("post", "/api/ask"),
    ("post", "/api/execute_confirmed"),
    ("post", "/api/upload"),
]


@pytest.mark.parametrize("method,path", ENDPOINTS)
def test_data_endpoints_require_auth(api, method, path):
    response = getattr(api, method)(path)
    assert response.status_code == 401, f"{method.upper()} {path} harus 401 tanpa token"


@pytest.mark.auth
@pytest.mark.parametrize(
    "unexpected_token",
    ["not-a-token", "Bearer"],
)
def test_invalid_bearer_token_is_not_treated_as_legacy_key(api, unexpected_token):
    response = api.get(
        "/api/tables", headers={"Authorization": f"Bearer {unexpected_token}"}
    )
    assert response.status_code == 401


@pytest.mark.auth
def test_auth_me_and_quota_shape(api, auth_headers):
    me = api.get("/api/auth/me", headers=auth_headers)
    assert me.status_code == 200
    body = me.json()
    assert body["user"]["email"]
    assert body["workspace"].startswith("ws_")

    quota = api.get("/api/quota", headers=auth_headers)
    assert quota.status_code == 200
    shape = quota.json()
    assert set(("limit", "used", "remaining", "day")) <= set(shape)
    assert shape["remaining"] >= 0
