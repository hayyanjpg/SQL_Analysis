import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable
import sift.SiftApiKeywords as Api

// Cek endpoint /api/health: pastikan backend aktif (200) serta database & Supabase terkonfigurasi.
def health = Api.get(GlobalVariable.API_BASE_URL + '/api/health')
WS.verifyResponseStatusCode(health, 200)
def json = Api.parseJson(health)
assert json.status == 'ok'
assert json.database_configured == true
assert json.supabase_configured == true

// Cek endpoint dokumentasi OpenAPI backend juga dapat diakses (200).
def openapi = Api.get(GlobalVariable.API_BASE_URL + '/openapi.json')
WS.verifyResponseStatusCode(openapi, 200)
