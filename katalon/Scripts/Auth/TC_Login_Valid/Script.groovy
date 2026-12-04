import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// Positive Test: Login dengan kredensial valid harus membuka halaman workspace.
Sift.loginAndOpenWorkspace()
// Verifikasi kolom pertanyaan dan tombol Logout tampil sebagai bukti login berhasil.
WebUI.verifyElementVisible(findTestObject('Workspace/txt_Question'))
WebUI.verifyElementPresent(findTestObject('Auth/btn_Logout'), GlobalVariable.TIMEOUT)
// Tutup browser dengan aman setelah tes selesai.
Sift.closeBrowserSafely()
