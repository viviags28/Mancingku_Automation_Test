
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import java.time.Duration

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(25))

try {

	// PASTIKAN PENGGUNA BELUM LOGIN
	WebUI.navigateToUrl('http://localhost:5173/')

	driver.executeScript("""
        localStorage.clear();
        sessionStorage.clear();
    """)

	// TC-017 BAGIAN 1: AKSES PEMESANAN TANPA LOGIN
	WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')

	def tombolPesan = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('button.btn-pesan')
		)
	)

	driver.executeScript("arguments[0].click();", tombolPesan)

	wait.until(ExpectedConditions.alertIsPresent())

	def alertPesan = driver.switchTo().alert()

	assert alertPesan.getText() ==
		'Silakan login terlebih dahulu untuk membuat pemesanan!'

	alertPesan.accept()

	wait.until {
		driver.currentUrl.toLowerCase().contains('/signin')
	}

	assert driver.currentUrl.toLowerCase().contains('/signin')

	println('Bagian 1 PASS: Pemesanan dibatasi untuk tamu.')

	// TC-017 BAGIAN 2: KIRIM ULASAN TANPA LOGIN
	WebUI.navigateToUrl('http://localhost:5173/comment/5')

	def tombolTambah = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('.btn-tambah')
		)
	)

	tombolTambah.click()

	wait.until(ExpectedConditions.urlContains('/comment/add/5'))

	// ISI FORM ULASAN
	def rating = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('select')
		)
	)

	rating.sendKeys('5')

	driver.findElement(By.cssSelector('textarea'))
		.sendKeys('ulasan pengujian akses tamu')

	// KIRIM ULASAN
	def tombolKirim = driver.findElement(
		By.cssSelector('button.btn-submit')
	)

	driver.executeScript("arguments[0].click();", tombolKirim)

	wait.until(ExpectedConditions.alertIsPresent())

	def alertUlasan = driver.switchTo().alert()

	assert alertUlasan.getText() ==
		'Silahkan login untuk menambahkan komentar!'

	alertUlasan.accept()

	wait.until {
		driver.currentUrl.toLowerCase().contains('/signin')
	}

	assert driver.currentUrl.toLowerCase().contains('/signin')

	println('Bagian 2 PASS: Pengiriman ulasan dibatasi untuk tamu.')

	println('TC-017 PASS: Kedua fitur berhasil membatasi akses tamu.')

} finally {
	WebUI.closeBrowser()
}
