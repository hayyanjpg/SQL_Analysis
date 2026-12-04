package sift

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable

class SiftWebKeywords {

    // Membuat TestObject dinamis lewat kode (tanpa perlu file di Object Repository).
    @Keyword
    static TestObject makeTestObject(String id, String xpath) {
        TestObject to = new TestObject(id)
        to.addProperty('xpath', ConditionType.EQUALS, xpath)
        return to
    }

    // Membuka browser Chrome, maximize layar, lalu menuju URL aplikasi dan menunggu halaman selesai dimuat.
    @Keyword
    static void openApp() {
        WebUI.openBrowser('')
        WebUI.maximizeWindow()
        WebUI.navigateToUrl(GlobalVariable.BASE_URL)
        WebUI.waitForPageLoad(GlobalVariable.TIMEOUT)
    }

    // Mengisi form login pada tab 'Kata sandi' (default memakai akun dari Profiles/default).
    @Keyword
    static void login(String email = GlobalVariable.TEST_EMAIL, String password = GlobalVariable.TEST_PASSWORD) {
        WebUI.waitForElementClickable(findTestObject('Auth/btn_TabKataSandi'), GlobalVariable.TIMEOUT)
        WebUI.click(findTestObject('Auth/btn_TabKataSandi'))
        WebUI.waitForElementVisible(findTestObject('Auth/inp_Email'), GlobalVariable.TIMEOUT)
        WebUI.setText(findTestObject('Auth/inp_Email'), email)
        WebUI.setText(findTestObject('Auth/inp_Password'), password)
        WebUI.click(findTestObject('Auth/btn_Masuk'))
    }

    // Menunggu dan memastikan kolom pertanyaan di halaman workspace sudah tampil (tanda login berhasil).
    @Keyword
    static void waitWorkspaceReady() {
        WebUI.waitForElementVisible(findTestObject('Workspace/txt_Question'), GlobalVariable.TIMEOUT)
        WebUI.verifyElementVisible(findTestObject('Workspace/txt_Question'))
    }

    // Helper gabungan: buka aplikasi -> login -> tunggu sampai workspace siap dipakai.
    @Keyword
    static void loginAndOpenWorkspace(String email = GlobalVariable.TEST_EMAIL, String password = GlobalVariable.TEST_PASSWORD) {
        openApp()
        login(email, password)
        waitWorkspaceReady()
    }

    // Menulis pertanyaan di workspace (hapus teks lama dulu) lalu klik tombol Jalankan.
    @Keyword
    static void askQuestion(String question) {
        WebUI.waitForElementVisible(findTestObject('Workspace/txt_Question'), GlobalVariable.TIMEOUT)
        WebUI.clearText(findTestObject('Workspace/txt_Question'))
        WebUI.setText(findTestObject('Workspace/txt_Question'), question)
        WebUI.click(findTestObject('Workspace/btn_Jalankan'))
    }

    // Mengambil path absolut file uji di folder Data Files/Upload agar portabel di Windows maupun Linux CI.
    @Keyword
    static String fixturePath(String fileName) {
        String base = RunConfiguration.getProjectDir().replace('\\', '/')
        return base + '/Data Files/Upload/' + fileName
    }

    // Membuka dialog unggah dataset, memilih file, klik 'Ganti' jika tabel sudah ada (replace=true), lalu unggah.
    @Keyword
    static void uploadFile(String fileName, boolean replace = false) {
        WebUI.click(findTestObject('Workspace/btn_UnggahDataset'))
        WebUI.waitForElementVisible(findTestObject('Workspace/dlg_Dialog'), GlobalVariable.TIMEOUT)
        WebUI.uploadFile(findTestObject('Upload/inp_File'), fixturePath(fileName))
        if (replace) {
            TestObject ganti = makeTestObject('btn_Ganti_dyn', "//button[normalize-space()='Ganti']")
            if (WebUI.waitForElementPresent(ganti, 5, FailureHandling.OPTIONAL)) {
                WebUI.click(ganti, FailureHandling.OPTIONAL)
            }
        }
        WebUI.click(findTestObject('Upload/btn_UnggahFile'))
    }

    // Menutup browser dengan aman (OPTIONAL agar tidak error jika browser sudah tertutup).
    @Keyword
    static void closeBrowserSafely() {
        WebUI.closeBrowser(FailureHandling.OPTIONAL)
    }
}
