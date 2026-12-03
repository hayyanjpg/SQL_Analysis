import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// Negative Test: Login dengan password salah harus ditolak dan menampilkan pesan error.
Sift.openApp()
Sift.login(GlobalVariable.TEST_EMAIL, 'wrong-password-123!')
// Tunggu kotak alert muncul dan pastikan teks pesan error-nya sesuai.
WebUI.waitForElementVisible(findTestObject('Auth/txt_AuthAlert'), GlobalVariable.TIMEOUT)
WebUI.verifyElementText(findTestObject('Auth/txt_AuthAlert'), 'Email atau kata sandi salah.')
Sift.closeBrowserSafely()
