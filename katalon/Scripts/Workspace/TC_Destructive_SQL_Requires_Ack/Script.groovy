import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// Safety Test: File SQL destruktif tidak boleh langsung dieksekusi sebelum user mencentang konfirmasi.
Sift.loginAndOpenWorkspace()
WebUI.click(findTestObject('Workspace/btn_UnggahDataset'))
WebUI.waitForElementVisible(findTestObject('Workspace/dlg_Dialog'), GlobalVariable.TIMEOUT)
WebUI.uploadFile(findTestObject('Upload/inp_File'), Sift.fixturePath('destructive.sql'))
WebUI.click(findTestObject('Upload/btn_UnggahFile'))

// Pastikan peringatan bahaya tampil dan tombol Konfirmasi & Jalankan awalnya terkunci (disabled).
WebUI.waitForElementVisible(findTestObject('Upload/txt_DestructiveWarning'), GlobalVariable.LONG_TIMEOUT)
WebUI.verifyElementNotClickable(findTestObject('Upload/btn_KonfirmasiJalankan'))
// Setelah checkbox persetujuan dicentang, barulah tombol Konfirmasi & Jalankan aktif.
WebUI.check(findTestObject('Upload/chk_DestructiveAck'))
WebUI.verifyElementClickable(findTestObject('Upload/btn_KonfirmasiJalankan'))

// SAFETY: jangan konfirmasi eksekusi SQL destruktif.
WebUI.click(findTestObject('Upload/btn_TutupDialog'))
Sift.closeBrowserSafely()
