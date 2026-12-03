import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// Test Dialog Riwayat: Membuka modal riwayat, memastikan tampil, lalu menutupnya kembali.
Sift.loginAndOpenWorkspace()
WebUI.click(findTestObject('Workspace/btn_BukaRiwayat'))
WebUI.waitForElementVisible(findTestObject('Workspace/dlg_History'), GlobalVariable.TIMEOUT)
WebUI.verifyElementVisible(findTestObject('Workspace/dlg_History'))
// Tutup dialog dan verifikasi elemen dialog benar-benar hilang dari DOM.
WebUI.click(findTestObject('Workspace/btn_TutupRiwayat'))
WebUI.waitForElementNotPresent(findTestObject('Workspace/dlg_History'), GlobalVariable.TIMEOUT)
Sift.closeBrowserSafely()
