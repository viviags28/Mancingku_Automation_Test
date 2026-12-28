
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

try {

	// REGISTRASI AKUN
	WebUI.navigateToUrl('http://localhost:5173/signUp')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	def passwordFields = driver.findElements(
		By.cssSelector('input[type="password"]')
	)

	passwordFields[0].sendKeys(password)
	passwordFields[1].sendKeys(password)

	def tombolDaftar = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolDaftar)

	wait.until(ExpectedConditions.alertIsPresent())

	def alertReg = driver.switchTo().alert()
	assert alertReg.getText().contains('Registrasi berhasil')
	alertReg.accept()

	// LOGIN
	wait.until(ExpectedConditions.urlContains('/signin'))

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	driver.findElement(
		By.cssSelector('input[type="password"]')
	).sendKeys(password)

	def tombolLogin = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolLogin)

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// BUKA HALAMAN GANTI PASSWORD
	WebUI.navigateToUrl('http://localhost:5173/change-password')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.auth-box')
	))

	// ISI PASSWORD SAAT INI YANG SALAH
	driver.findElement(
		By.cssSelector('input[placeholder="Kata sandi saat ini"]')
	).sendKeys('PasswordSalah123!')

	// ISI PASSWORD BARU
	driver.findElement(
		By.cssSelector('input[placeholder="Kata sandi baru"]')
	).sendKeys('PasswordBaru123!')

	// ISI KONFIRMASI PASSWORD YANG SAMA
	driver.findElement(
		By.cssSelector('input[placeholder="Konfirmasi kata sandi baru"]')
	).sendKeys('PasswordBaru123!')

	// KLIK SIMPAN PASSWORD
	def tombolSimpan = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolSimpan)

	// VERIFIKASI PESAN ERROR
	def pesanError = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.status-message.error')
		)
	)

	assert pesanError.getText().trim() == 'Password saat ini salah'

	assert driver.currentUrl.contains('/change-password')

	println('TC-020 PASS: Sistem menolak password saat ini yang salah.')

} finally {
	WebUI.closeBrowser()
}

