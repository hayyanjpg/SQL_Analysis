package sift

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.testobject.TestObjectProperty
import com.kms.katalon.core.testobject.impl.HttpTextBodyContent
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import internal.GlobalVariable

class SiftApiKeywords {

    // Merakit RequestObject HTTP secara dinamis (method, URL, header, dan JSON body).
    @Keyword
    static RequestObject buildRequest(String name, String method, String url, Map headers = [:], String body = null) {
        RequestObject req = new RequestObject(name)
        req.setRestRequestMethod(method)
        req.setRestUrl(url)
        List<TestObjectProperty> props = []
        headers.each { k, v -> props.add(new TestObjectProperty(k.toString(), ConditionType.EQUALS, v.toString())) }
        req.setHttpHeaderProperties(props)
        if (body != null) {
            req.setBodyContent(new HttpTextBodyContent(body, 'UTF-8', 'application/json'))
        }
        return req
    }

    // Mengirim HTTP GET request ke URL target.
    @Keyword
    static ResponseObject get(String url, Map headers = [:]) {
        return WS.sendRequest(buildRequest('GET ' + url, 'GET', url, headers))
    }

    // Mengirim HTTP POST request dengan payload Map yang otomatis diubah ke format JSON.
    @Keyword
    static ResponseObject postJson(String url, Map body, Map headers = [:]) {
        Map h = [:] + headers
        h['Content-Type'] = 'application/json'
        return WS.sendRequest(buildRequest('POST ' + url, 'POST', url, h, JsonOutput.toJson(body)))
    }

    // Mengubah string JSON dari response API menjadi objek Groovy agar field-nya mudah dicek.
    @Keyword
    static Object parseJson(ResponseObject res) {
        return new JsonSlurper().parseText(res.getResponseBodyContent())
    }

    // Login ke Supabase Auth API untuk mendapatkan JWT access_token akun tes.
    @Keyword
    static String getAccessToken() {
        String url = GlobalVariable.SUPABASE_URL + '/auth/v1/token?grant_type=password'
        Map headers = [
            'apikey': GlobalVariable.SUPABASE_ANON_KEY,
            'Content-Type': 'application/json'
        ]
        Map body = [email: GlobalVariable.TEST_EMAIL, password: GlobalVariable.TEST_PASSWORD]
        ResponseObject res = postJson(url, body, headers)
        WS.verifyResponseStatusCode(res, 200)
        def json = parseJson(res)
        assert json.access_token : 'access_token tidak ditemukan dari Supabase auth'
        return json.access_token.toString()
    }

    // Mengembalikan header Authorization Bearer token siap pakai untuk request API terautentikasi.
    @Keyword
    static Map authHeaders() {
        String token = getAccessToken()
        return ['Authorization': 'Bearer ' + token, 'Content-Type': 'application/json']
    }
}
