import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable
import sift.SiftApiKeywords as Api

def health = Api.get(GlobalVariable.API_BASE_URL + '/api/health')
WS.verifyResponseStatusCode(health, 200)
def json = Api.parseJson(health)
assert json.status == 'ok'
assert json.database_configured == true
assert json.supabase_configured == true

def openapi = Api.get(GlobalVariable.API_BASE_URL + '/openapi.json')
WS.verifyResponseStatusCode(openapi, 200)
