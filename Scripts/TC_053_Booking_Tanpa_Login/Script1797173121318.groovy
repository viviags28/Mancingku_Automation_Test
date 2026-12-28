
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/spot')

def driver = DriverFactory.getWebDriver()

try {
	WebUI.waitForPageLoad(15)
	WebUI.delay(3)

	// Pastikan pengguna belum login
	def loginData = driver.executeScript(
		"return localStorage.getItem('user')"
	)

	assert loginData == null :
		'Pengujian harus dimulai tanpa login'

	// Cari tombol Pilih pada halaman Spot
	def tombolPilih = driver.findElements(
		By.cssSelector('a.btn-pilih')
	).find { it.isDisplayed() && it.isEnabled() }

	assert tombolPilih != null :
		'Tombol Pilih tidak ditemukan'

	tombolPilih.click()
	WebUI.delay(3)

	// Cari tombol Booking atau Pesan pada halaman detail
	def tombolBooking = driver.findElements(
		By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'BOOKINGPESAN','bookingpesan'),'booking') or contains(translate(normalize-space(.),'BOOKINGPESAN','bookingpesan'),'pesan')]")
	).find { it.isDisplayed() && it.isEnabled() }

	assert tombolBooking != null :
		'Tombol Booking/Pesan tidak ditemukan pada halaman detail'

	// Klik tombol Booking
	tombolBooking.click()

	// Tunggu dan periksa alert
	WebUI.waitForAlert(5)

	def alertText = WebUI.getAlertText()

	assert alertText.contains('Silakan login terlebih dahulu') :
		'Pesan penolakan booking tidak sesuai: ' + alertText

	// Tutup alert
	WebUI.acceptAlert()

	WebUI.comment('PASS: Booking tanpa login berhasil ditolak oleh sistem')

} finally {
	WebUI.closeBrowser()
}
