
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.TimeoutException
import java.time.Duration

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(25))

def email = "qatester${System.currentTimeMillis()}@gmail.com"
def passwordLama = "Tester123!"
def passwordBaru = "BaruPass123!"

try {

	// 1. REGISTRASI AKUN
	WebUI.navigateToUrl('http://localhost:5173/signUp')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	def passwordFields = driver.findElements(
		By.cssSelector('input[type="password"]')
	)

	passwordFields[0].sendKeys(passwordLama)
	passwordFields[1].sendKeys(passwordLama)

	def tombolDaftar = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolDaftar)

	wait.until(ExpectedConditions.alertIsPresent())

	def alertReg = driver.switchTo().alert()
	assert alertReg.getText().contains('Registrasi berhasil')
	alertReg.accept()

	// 2. LOGIN DENGAN PASSWORD LAMA
	wait.until(ExpectedConditions.urlContains('/signin'))

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	driver.findElement(
		By.cssSelector('input[type="password"]')
	).sendKeys(passwordLama)

	def tombolLogin = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolLogin)

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// 3. BUKA HALAMAN GANTI PASSWORD
	WebUI.navigateToUrl('http://localhost:5173/change-password')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.auth-box')
	))

	// 4. ISI PASSWORD LAMA
	driver.findElement(
		By.cssSelector('input[placeholder="Kata sandi saat ini"]')
	).sendKeys(passwordLama)

	// 5. ISI PASSWORD BARU
	driver.findElement(
		By.cssSelector('input[placeholder="Kata sandi baru"]')
	).sendKeys(passwordBaru)

	// 6. KONFIRMASI PASSWORD BARU
	driver.findElement(
		By.cssSelector('input[placeholder="Konfirmasi kata sandi baru"]')
	).sendKeys(passwordBaru)

	// 7. SIMPAN PASSWORD
	def tombolSimpan = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript("arguments[0].click();", tombolSimpan)

	// 8. VERIFIKASI PESAN SUKSES
	def pesanSukses = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.status-message.success')
		)
	)

	assert pesanSukses.getText().contains('Password berhasil diperbarui')

	// 9. VERIFIKASI FIELD PASSWORD KOSONG
	def fields = driver.findElements(
		By.cssSelector('.auth-box input[type="password"]')
	)

	assert fields.every {
		it.getAttribute('value') == ''
	} : 'Field password tidak kosong setelah perubahan.'

	// 10. AKHIRI SESI LOGIN
	driver.executeScript("window.localStorage.clear();")

	// 11. BUKA HALAMAN LOGIN
	WebUI.navigateToUrl('http://localhost:5173/signin')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	))

	// 12. UJI PASSWORD LAMA
	def emailLamaField = driver.findElement(
		By.cssSelector('input[type="email"]')
	)

	def passwordLamaField = driver.findElement(
		By.cssSelector('input[type="password"]')
	)

	emailLamaField.sendKeys(email)
	passwordLamaField.sendKeys(passwordLama)

	driver.executeScript(
		"arguments[0].click();",
		driver.findElement(By.cssSelector('button.login-btn'))
	)

	wait.until(ExpectedConditions.alertIsPresent())

	def alertPasswordLama = driver.switchTo().alert()

	assert alertPasswordLama.getText().contains('Password salah')

	alertPasswordLama.accept()

	// 13. UJI PASSWORD BARU
	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	))

	// Ambil ulang elemen setelah alert ditutup
	def emailBaruField = driver.findElement(
		By.cssSelector('input[type="email"]')
	)

	def passwordBaruField = driver.findElement(
		By.cssSelector('input[type="password"]')
	)

	emailBaruField.clear()
	emailBaruField.sendKeys(email)

	passwordBaruField.clear()
	passwordBaruField.sendKeys(passwordBaru)

	println('Email pengujian: ' + emailBaruField.getAttribute('value'))

	def tombolLoginBaru = driver.findElement(
		By.cssSelector('button.login-btn')
	)

	driver.executeScript(
		"arguments[0].click();",
		tombolLoginBaru
	)

	// 14. VERIFIKASI LOGIN PASSWORD BARU
	try {
		wait.until(ExpectedConditions.alertIsPresent())

		def alertPasswordBaru = driver.switchTo().alert()
		def pesanAlert = alertPasswordBaru.getText()

		alertPasswordBaru.accept()

		assert false : 'Login password baru gagal. Pesan: ' + pesanAlert

	} catch (TimeoutException e) {
		// Tidak ada alert, lanjutkan pemeriksaan halaman
	}

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	println('TC-021 PASS: Password berhasil diubah. Password lama ditolak dan password baru diterima.')

} finally {
	WebUI.closeBrowser()
}
