import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// NIGHTLY/ASK: memakai kuota LLM. Jalankan hemat.
Sift.loginAndOpenWorkspace()
// Pastikan dataset penjualan_2026 sudah tersedia untuk dianalisis.
Sift.uploadFile('penjualan_2026.csv', true)
WebUI.waitForElementVisible(findTestObject('Workspace/txt_Toast'), GlobalVariable.LONG_TIMEOUT)

// Kirim pertanyaan analisis ke AI dan verifikasi hasil tabel serta grafik SVG muncul.
Sift.askQuestion('Berapa total penjualan per kategori? Tampilkan grafik.')
WebUI.waitForElementVisible(findTestObject('Result/article_LastRun'), GlobalVariable.LONG_TIMEOUT)
WebUI.waitForElementVisible(findTestObject('Result/tbl_Result'), GlobalVariable.LONG_TIMEOUT)
WebUI.verifyElementPresent(findTestObject('Result/svg_Chart'), GlobalVariable.LONG_TIMEOUT)
Sift.closeBrowserSafely()
