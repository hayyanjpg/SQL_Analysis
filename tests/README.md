# QA Test Suite — SIFT

Test suite ini menutup gap yang disebut di `README.md`: sebelum ini ada checklist manual dan `npm test` untuk logika chart, tetapi endpoint/workflow utama belum punya otomasi.

## Arsitektur

```
tests/
  conftest.py          # BASE_URL, skip bila secret tidak ada
  fixtures/
    penjualan_2026.csv # data aman untuk upload
    destructive.sql    # trigger konfirmasi destruktif (tidak pernah dieksekusi)
  api/
    conftest.py        # httpx client + token Supabase (password grant)
    test_health.py     # /api/health, /openapi.json
    test_auth.py       # 401 tanpa token, shape /api/auth/me, /api/quota
    test_security.py   # /api/execute_confirmed menolak SQL berbahaya
    test_ask.py        # @ask: SELECT/DML lewat LLM
  e2e/
    conftest.py        # Playwright browser, storageState login reuse
    pages.py           # Page Object: LoginPage, WorkspacePage
    test_login.py      # login sukses/gagal
    test_upload.py     # upload CSV + konfirmasi .sql destruktif
    test_responsive.py # 390px, panel riwayat
    test_ask.py        # @ask: tabel+grafik, DML konfirmasi+batal
```

## Kenapa split `ask` vs `not ask`?

SIFT produksi punya kuota **15 pertanyaan/akun/hari** dan rate limit `/api/ask`. Semua test yang memanggil LLM diberi marker `@pytest.mark.ask`:

- **push / PR**: jalankan `-m "not ask"` (tanpa kuota LLM).
- **nightly / manual**: jalankan `-m ask` (maks 1×/hari).

## Environment variables

| Variable | Wajib | Catatan |
|---|---|---|
| `SIFT_BASE_URL` | opsional | default `https://sql-analysis.vercel.app` |
| `SIFT_API_BASE_URL` | opsional | default `https://sql-analysis-el64.vercel.app` |
| `SIFT_SUPABASE_URL` | untuk auth/e2e | project Supabase |
| `SIFT_SUPABASE_ANON_KEY` | untuk auth/e2e | publishable key (publik) |
| `SIFT_TEST_EMAIL` | untuk auth/e2e | akun test khusus |
| `SIFT_TEST_PASSWORD` | untuk auth/e2e | jangan pakai akun utama |

Jika secret tidak tersedia, test auth/E2E di-skip otomatis (`pytest.skip`).

## Menjalankan lokal

```bash
python -m pip install -r requirements-dev.txt
python -m playwright install chromium

# set env (PowerShell)
$env:SIFT_SUPABASE_URL="..."
$env:SIFT_SUPABASE_ANON_KEY="..."
$env:SIFT_TEST_EMAIL="..."
$env:SIFT_TEST_PASSWORD="..."

# fast checks (aman untuk kuota)
pytest tests/api -m "not ask"
pytest tests/e2e -m "not ask"

# ask tests (pakai kuota, jalankan hemat)
pytest tests/api tests/e2e -m ask
```

## CI

Workflow: `.github/workflows/qa.yml`

- `fast-checks`: jalan di push/PR. Frontend `npm test`, API+E2E `not ask`, upload artifact HTML.
- `ask-tests`: jalan di `schedule` (05:00 WIB) atau `workflow_dispatch`.

## Keterbatasan yang disengaja

- Test **tidak** mengirim `confirm_destructive=true` untuk `.sql` destruktif.
- Test **tidak** menekan "Izinkan Eksekusi" pada DML yang berdampak nyata; hanya verifikasi panel konfirmasi lalu batal.
- Test ask bergantung pada perilaku LLM; retry/timeout diatur konservatif, tapi flakiness tetap mungkin.
- Akun test memakai workspace sendiri (`ws_<hash>`), jadi data uji terisolasi dari akun lain.
