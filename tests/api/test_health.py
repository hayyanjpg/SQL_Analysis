"""Contract test untuk endpoint publik: health dan OpenAPI."""


def test_health_shape(api):
    response = api.get("/api/health")
    assert response.status_code == 200

    body = response.json()
    assert body["status"] == "ok"
    assert body["database_configured"] is True
    assert body["supabase_configured"] is True
    assert body["auth_required"] is True
    assert body["legacy_access_key_enabled"] is False
    assert body["anonymous_legacy_enabled"] is False
    assert body["llm_providers"], "minimal satu provider LLM harus aktif"


def test_openapi_exposes_expected_paths(api):
    response = api.get("/openapi.json")
    assert response.status_code == 200

    paths = response.json()["paths"]
    for path in (
        "/api/health",
        "/api/auth/me",
        "/api/quota",
        "/api/tables",
        "/api/ask",
        "/api/execute_confirmed",
        "/api/upload",
    ):
        assert path in paths, f"{path} tidak ada di OpenAPI"
