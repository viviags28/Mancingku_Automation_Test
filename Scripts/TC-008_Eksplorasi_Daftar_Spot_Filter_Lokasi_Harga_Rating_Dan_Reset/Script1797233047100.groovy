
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

	// Mengisi lokasi
	def inputLokasi = driver.findElement(
		By.xpath("//input[@placeholder='Lokasi']")
	)
	inputLokasi.sendKeys('Bandung')

	// Membuka panel filter
	driver.findElement(
		By.cssSelector('button.btn-filter')
	).click()

	WebUI.delay(1)

	// Mengisi batas harga
	driver.findElement(
		By.xpath("//input[@placeholder='Min']")
	).sendKeys('24000')

	driver.findElement(
		By.xpath("//input[@placeholder='Max']")
	).sendKeys('30000')

	// Memilih rating 4 bintang
	driver.findElement(
		By.cssSelector("label[for='s4']")
	).click()

	// Menerapkan filter
	driver.findElement(
		By.cssSelector('button.btn-apply')
	).click()

	WebUI.delay(2)

	WebUI.comment('PASS: Pengguna berhasil mengisi filter dan menekan tombol Terapkan')

} finally {
	WebUI.closeBrowser()
}
