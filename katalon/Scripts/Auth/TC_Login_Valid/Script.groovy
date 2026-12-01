import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

Sift.loginAndOpenWorkspace()
WebUI.verifyElementVisible(findTestObject('Workspace/txt_Question'))
WebUI.verifyElementPresent(findTestObject('Auth/btn_Logout'), GlobalVariable.TIMEOUT)
Sift.closeBrowserSafely()
