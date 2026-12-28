
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import java.time.Duration
import java.time.LocalDate

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(15))

try {
	def email = "qatester${System.currentTimeMillis()}@gmail.com"
	def password = "Tester123!"

	WebUI.navigateToUrl('http://localhost:5173/signUp')

	driver.findElement(By.cssSelector('input[type="email"]')).sendKeys(email)

	def passwordFields = driver.findElements(By.cssSelector('input[type="password"]'))
	passwordFields[0].sendKeys(password)
	passwordFields[1].sendKeys(password)

	driver.findElement(By.cssSelector('button.login-btn')).click()

	wait.until(ExpectedConditions.alertIsPresent())
	driver.switchTo().alert().accept()

	WebUI.navigateToUrl('http://localhost:5173/signin')

	def loginFields = driver.findElements(By.cssSelector('input'))
	loginFields[0].sendKeys(email)
	loginFields[1].sendKeys(password)

	driver.findElement(By.cssSelector('button.login-btn')).click()
	Thread.sleep(2000)

	WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')

	wait.until(ExpectedConditions.elementToBeClickable(
		By.xpath("//button[contains(.,'Pesan Sekarang')]")
	)).click()

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('form.booking-form')
	))

	def tanggal = LocalDate.now().plusDays(2).toString()
	driver.findElement(By.cssSelector('input[type="date"]')).sendKeys(tanggal)

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.jam-btn:not(:disabled)')
	))

	driver.findElements(By.cssSelector('.jam-btn:not(:disabled)'))[0].click()

	def jumlah = driver.findElement(By.cssSelector('input[type="number"]'))
	jumlah.clear()
	jumlah.sendKeys('2')

	def selects = driver.findElements(By.cssSelector('form.booking-form select'))
	selects[0].sendKeys('tidak')

	def tombolBooking = driver.findElement(
		By.cssSelector('form.booking-form button[type="submit"]')
	)

	driver.executeScript("arguments[0].click();", tombolBooking)

	wait.until(ExpectedConditions.urlContains('/payment/'))

	def tombolBayar = driver.findElement(By.cssSelector('button.btn-pay'))
	driver.executeScript("arguments[0].click();", tombolBayar)

	wait.until(ExpectedConditions.alertIsPresent())

	def pesan = driver.switchTo().alert().getText()

	assert pesan == 'Pilih metode pembayaran dulu!' :
		'Pesan validasi tidak sesuai: ' + pesan

	driver.switchTo().alert().accept()

	println('PASS: Validasi pembayaran tanpa memilih metode berhasil.')
	println('Pesan: ' + pesan)

} finally {
	WebUI.closeBrowser()
}
