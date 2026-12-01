import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

Sift.openApp()
WebUI.setViewPortSize(390, 844)
Sift.login(GlobalVariable.TEST_EMAIL, GlobalVariable.TEST_PASSWORD)
Sift.waitWorkspaceReady()
boolean noOverflow = WebUI.executeJavaScript('return document.documentElement.scrollWidth <= window.innerWidth + 1;', null)
WebUI.verifyEqual(noOverflow, true)
Sift.closeBrowserSafely()
