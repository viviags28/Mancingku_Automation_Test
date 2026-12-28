
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def emailBaru = "qatester${System.currentTimeMillis()}@gmail.com"
def passwordBaru = "Tester123!"

try {
	// Registrasi akun
	WebUI.navigateToUrl('http://localhost:5173/signUp')
	WebUI.delay(2)

	driver.findElement(By.cssSelector('input[type="email"]')).sendKeys(emailBaru)

	def passwordFields = driver.findElements(By.cssSelector('input[type="password"]'))
	passwordFields[0].sendKeys(passwordBaru)
	passwordFields[1].sendKeys(passwordBaru)

	driver.findElement(By.cssSelector('button.login-btn')).click()
	WebUI.delay(2)

	driver.switchTo().alert().accept()

	// Login
	WebUI.navigateToUrl('http://localhost:5173/signin')
	WebUI.delay(2)

	driver.findElement(By.cssSelector('input[type="email"]')).sendKeys(emailBaru)
	driver.findElement(By.cssSelector('input[type="password"]')).sendKeys(passwordBaru)
	driver.findElement(By.cssSelector('button.login-btn')).click()

	WebUI.delay(3)

	// Buka detail Saung Kemangi
	WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')
	WebUI.delay(3)

	// Buka form pemesanan
	driver.findElement(
		By.xpath("//button[contains(normalize-space(.), 'Pesan Sekarang')]")
	).click()

	WebUI.delay(3)

	// Pastikan tanggal dan sesi kosong
	assert driver.findElement(
		By.cssSelector('input[type="date"]')
	).getAttribute('value') == ''

	// Lewati validasi HTML required
	def form = driver.findElement(By.cssSelector('form.booking-form'))

	driver.executeScript("""
        arguments[0].querySelector('input[type="date"]').removeAttribute('required');
        arguments[0].querySelector('input[type="number"]').removeAttribute('required');
    """, form)

	// Klik Pesan Sekarang
	driver.findElement(
		By.cssSelector("button[type='submit']")
	).click()

	WebUI.delay(1)

	// Periksa alert
	def alert = driver.switchTo().alert()
	def pesan = alert.getText()

	assert pesan == 'Harap pilih tanggal & sesi!' :
		'Pesan validasi tidak sesuai: ' + pesan

	alert.accept()

	WebUI.comment('PASS: Pemesanan tanpa tanggal dan sesi ditolak oleh sistem')

} finally {
	WebUI.closeBrowser()
}
