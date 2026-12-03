import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// Test Upload CSV: Login lalu unggah file penjualan_2026.csv (timpa jika sudah ada).
Sift.loginAndOpenWorkspace()
Sift.uploadFile('penjualan_2026.csv', true)

// Tunggu notifikasi toast muncul dan pastikan berisi kata 'berhasil'.
WebUI.waitForElementVisible(findTestObject('Workspace/txt_Toast'), GlobalVariable.LONG_TIMEOUT)
String toast = WebUI.getText(findTestObject('Workspace/txt_Toast'))
WebUI.verifyElementPresent(findTestObject('Workspace/txt_Toast'), 5)
assert toast.toLowerCase().contains('berhasil') : 'Toast sukses tidak muncul: ' + toast

// Buka dropdown 'Cakupan tabel' dan verifikasi tabel penjualan_2026 terdaftar.
def scope = Sift.makeTestObject('scope','//button[@aria-haspopup="true" and contains(., "Cakupan tabel")]')
WebUI.click(scope)
WebUI.waitForElementPresent(Sift.makeTestObject('tbl_name',"//*[contains(normalize-space(),'penjualan_2026')]"), GlobalVariable.TIMEOUT)
WebUI.verifyElementPresent(Sift.makeTestObject('tbl_name2',"//*[contains(normalize-space(),'penjualan_2026')]"), 5)
// Tutup dropdown dengan klik trigger yang sama.
WebUI.click(scope, FailureHandling.OPTIONAL)
Sift.closeBrowserSafely()
