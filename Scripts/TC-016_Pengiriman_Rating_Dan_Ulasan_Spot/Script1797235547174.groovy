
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

def email = "qatester${System.currentTimeMillis()}@gmail.com"
def password = "Tester123!"
def komentar = "ulasan pengalaman memancing"

try {

	// REGISTRASI
	WebUI.navigateToUrl('http://localhost:5173/signUp')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	def passwordFields = driver.findElements(By.cssSelector('input[type="password"]'))
	passwordFields[0].sendKeys(password)
	passwordFields[1].sendKeys(password)

	driver.findElement(By.cssSelector('button.login-btn')).click()

	wait.until(ExpectedConditions.alertIsPresent())
	def alertReg = driver.switchTo().alert()
	assert alertReg.getText().contains('Registrasi berhasil')
	alertReg.accept()

	// LOGIN
	wait.until(ExpectedConditions.urlContains('/signin'))

	def loginFields = driver.findElements(By.cssSelector('input'))
	loginFields.find { it.getAttribute('type') == 'email' }.sendKeys(email)
	loginFields.find { it.getAttribute('type') == 'password' }.sendKeys(password)

	driver.findElement(By.cssSelector('button.login-btn')).click()

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// BUKA DAFTAR ULASAN SAUNG KEMANGI
	WebUI.navigateToUrl('http://localhost:5173/comment/5')

	wait.until(ExpectedConditions.presenceOfElementLocated(
		By.cssSelector('.btn-tambah')
	))

	// BUKA FORM TAMBAH ULASAN
	driver.findElement(By.cssSelector('.btn-tambah')).click()

	wait.until(ExpectedConditions.urlContains('/comment/add/5'))

	// PILIH RATING 5
	def ratingSelect = wait.until(ExpectedConditions.elementToBeClickable(
		By.cssSelector('select')
	))
	ratingSelect.sendKeys('5')

	// ISI KOMENTAR
	def textarea = driver.findElement(By.cssSelector('textarea'))
	textarea.sendKeys(komentar)

	// KIRIM ULASAN
	def submitButton = driver.findElement(By.cssSelector('button.btn-submit'))
	driver.executeScript("arguments[0].click();", submitButton)

	// VERIFIKASI ALERT SUKSES
	wait.until(ExpectedConditions.alertIsPresent())

	def alertReview = driver.switchTo().alert()
	assert alertReview.getText() == 'Ulasan berhasil ditambahkan!'
	alertReview.accept()

	// VERIFIKASI HALAMAN DAFTAR ULASAN
	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/comment/5'))

	wait.until(ExpectedConditions.presenceOfElementLocated(
		By.cssSelector('.review-card')
	))

	def reviewList = driver.findElement(By.tagName('body')).getText()

	assert reviewList.contains(komentar) :
		'Ulasan baru tidak ditemukan pada daftar ulasan.'

	println('TC-016 PASS: Rating dan ulasan berhasil dikirim dan ditampilkan.')

} finally {
	WebUI.closeBrowser()
}
