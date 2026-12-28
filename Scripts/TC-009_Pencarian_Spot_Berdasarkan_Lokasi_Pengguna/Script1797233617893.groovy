
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/spot')

def driver = DriverFactory.getWebDriver()

try {
	WebUI.waitForPageLoad(15)
	WebUI.delay(2)

	// Memberikan izin akses lokasi browser
	driver.executeCdpCommand(
		'Browser.grantPermissions',
		[
			origin: 'http://localhost:5173',
			permissions: ['geolocation']
		]
	)

	// Simulasi lokasi Bandung
	driver.executeCdpCommand(
		'Emulation.setGeolocationOverride',
		[
			latitude: -6.9175,
			longitude: 107.6191,
			accuracy: 100
		]
	)

	// Klik tombol Lokasimu saat ini
	driver.findElement(
		By.cssSelector('button.btn-location')
	).click()

	// Menunggu proses pencarian lokasi
	WebUI.delay(8)

	// Memeriksa kolom lokasi
	def inputLokasi = driver.findElement(
		By.xpath("//input[@placeholder='Lokasi']")
	)

	assert inputLokasi.getAttribute('value').toLowerCase() == 'kota bandung' :
		'Lokasi tidak terisi Kota Bandung. Hasil: ' +
		inputLokasi.getAttribute('value')

	WebUI.comment('PASS: Izin lokasi berhasil diberikan')
	WebUI.comment('PASS: Kolom lokasi terisi Kota Bandung')

} finally {
	WebUI.closeBrowser()
}
