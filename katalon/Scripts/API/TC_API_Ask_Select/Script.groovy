import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable
import sift.SiftApiKeywords as Api

// NIGHTLY/ASK: memakai kuota LLM.
def headers = Api.authHeaders()
def res = Api.postJson(GlobalVariable.API_BASE_URL + '/api/ask', [question: 'Tampilkan 5 baris dari tabel penjualan_2026'], headers)
WS.verifyResponseStatusCode(res, 200)
def json = Api.parseJson(res)
assert json.status == 'ok' || json.columns != null
