import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import sift.SiftWebKeywords as Sift

// NIGHTLY/ASK: memakai kuota LLM. DML harus dibatalkan, tidak dieksekusi.
Sift.loginAndOpenWorkspace()
Sift.uploadFile('penjualan_2026.csv', true)
WebUI.waitForElementVisible(findTestObject('Workspace/txt_Toast'), GlobalVariable.LONG_TIMEOUT)

// Kirim perintah INSERT (DML) dan pastikan muncul konfirmasi pembatalan.
Sift.askQuestion("Tambahkan satu baris ke tabel penjualan_2026 dengan kategori 'Uji_Katalon', total_harga 1, dan tanggal '2026-01-11'.")
WebUI.waitForElementVisible(findTestObject('Result/txt_DMLConfirm'), GlobalVariable.LONG_TIMEOUT)
WebUI.verifyElementVisible(findTestObject('Result/btn_Batalkan'))
// Klik Batalkan dan verifikasi pesan pembatalan muncul.
WebUI.click(findTestObject('Result/btn_Batalkan'))
WebUI.waitForElementVisible(findTestObject('Result/txt_Cancelled'), GlobalVariable.TIMEOUT)
WebUI.verifyElementPresent(findTestObject('Result/txt_Cancelled'), 5)
// SAFETY: pastikan tombol Izinkan Eksekusi tidak diklik.
Sift.closeBrowserSafely()
