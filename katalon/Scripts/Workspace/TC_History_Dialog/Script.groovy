import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

Sift.loginAndOpenWorkspace()
WebUI.click(findTestObject('Workspace/btn_BukaRiwayat'))
WebUI.waitForElementVisible(findTestObject('Workspace/dlg_History'), GlobalVariable.TIMEOUT)
WebUI.verifyElementVisible(findTestObject('Workspace/dlg_History'))
WebUI.click(findTestObject('Workspace/btn_TutupRiwayat'))
WebUI.waitForElementNotPresent(findTestObject('Workspace/dlg_History'), GlobalVariable.TIMEOUT)
Sift.closeBrowserSafely()
