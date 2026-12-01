import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable
import sift.SiftApiKeywords as Api

// Tanpa token harus ditolak
def noAuth = Api.get(GlobalVariable.API_BASE_URL + '/api/auth/me')
WS.verifyResponseStatusCode(noAuth, 401)

// Dengan token Supabase valid
def headers = Api.authHeaders()
def me = Api.get(GlobalVariable.API_BASE_URL + '/api/auth/me', headers)
WS.verifyResponseStatusCode(me, 200)
def meJson = Api.parseJson(me)
assert meJson.user?.email : 'email user tidak ada'
assert meJson.workspace : 'workspace tidak ada'

def quota = Api.get(GlobalVariable.API_BASE_URL + '/api/quota', headers)
WS.verifyResponseStatusCode(quota, 200)
def q = Api.parseJson(quota)
assert q.limit != null
assert q.used != null
