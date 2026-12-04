import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable
import sift.SiftApiKeywords as Api

// Ambil header Authorization Bearer token untuk memanggil endpoint eksekusi SQL.
def headers = Api.authHeaders()
def url = GlobalVariable.API_BASE_URL + '/api/execute_confirmed'

// Daftar 5 skenario query ilegal/berbahaya yang semuanya wajib ditolak backend dengan HTTP 400.
def cases = [
  [name:'select', query:'SELECT 1 AS ok', expected:400],
  [name:'update tanpa where', query:"UPDATE penjualan_2026 SET kategori = 'Uji'", expected:400],
  [name:'delete tanpa where', query:'DELETE FROM penjualan_2026', expected:400],
  [name:'ddl', query:'DROP TABLE penjualan_2026', expected:400],
  [name:'multi statement', query:'SELECT 1; SELECT 2', expected:400],
]

// Data-driven loop: kirim setiap kasus uji ke /api/execute_confirmed dan verifikasi status 400.
cases.each { c ->
  def res = Api.postJson(url, [query: c.query], headers)
  WS.verifyResponseStatusCode(res, c.expected)
}
