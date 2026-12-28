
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
def namaBaru = "QA Tester Mancingku"
def teleponBaru = "081234567890"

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

	driver.findElement(By.cssSelector('button.login-btn')).click()

	wait.until(ExpectedConditions.alertIsPresent())
	def alertReg = driver.switchTo().alert()
	assert alertReg.getText().contains('Registrasi berhasil')
	alertReg.accept()

	// LOGIN
	wait.until(ExpectedConditions.urlContains('/signin'))

	def loginEmail = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('input[type="email"]')
		)
	)
	loginEmail.sendKeys(email)

	driver.findElement(By.cssSelector('input[type="password"]'))
		.sendKeys(password)

	driver.findElement(By.cssSelector('button.login-btn')).click()

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// BUKA HALAMAN PROFIL
	WebUI.navigateToUrl('http://localhost:5173/Profile')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.profile-form')
	))

	// BUKA DROPDOWN PROFIL
	def menuProfil = driver.findElements(
		By.cssSelector('button.menu-item')
	).find { it.getText().contains('Profil') }

	driver.executeScript("arguments[0].click();", menuProfil)

	// PILIH DATA PROFIL
	def dataProfil = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('button.submenu-btn')
		)
	)

	driver.executeScript("arguments[0].click();", dataProfil)

	// PERIKSA EMAIL DAN USERNAME
	def username = driver.findElement(
		By.cssSelector('.profile-form input[readonly]:first-of-type')
	)

	def emailField = driver.findElement(
		By.cssSelector('.profile-form input[type="email"]')
	)

	assert username.getAttribute('readonly') != null
	assert emailField.getAttribute('readonly') != null
	assert emailField.getAttribute('value') == email

	// UBAH NAMA LENGKAP
	def namaField = driver.findElement(
		By.cssSelector('.profile-form input[placeholder*="nama lengkap"]')
	)

	namaField.clear()
	namaField.sendKeys(namaBaru)

	// UBAH NOMOR TELEPON
	def teleponField = driver.findElement(
		By.cssSelector('.profile-form input[placeholder*="contoh"]')
	)

	teleponField.clear()
	teleponField.sendKeys(teleponBaru)

	// SIMPAN PROFIL
	driver.findElement(By.cssSelector('button.btn-save')).click()

	wait.until(ExpectedConditions.alertIsPresent())

	def alertSimpan = driver.switchTo().alert()

	assert alertSimpan.getText() == 'profil berhasil disimpan!'
	alertSimpan.accept()

	// REFRESH HALAMAN
	WebUI.refresh()

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.profile-form')
	))

	// VERIFIKASI DATA SETELAH REFRESH
	def namaSetelahRefresh = driver.findElement(
		By.cssSelector('.profile-form input[placeholder*="nama lengkap"]')
	).getAttribute('value')

	def teleponSetelahRefresh = driver.findElement(
		By.cssSelector('.profile-form input[placeholder*="contoh"]')
	).getAttribute('value')

	assert namaSetelahRefresh == namaBaru :
		'Nama lengkap tidak tersimpan setelah refresh.'

	assert teleponSetelahRefresh == teleponBaru :
		'Nomor telepon tidak tersimpan setelah refresh.'

	assert driver.findElement(
		By.cssSelector('.profile-form input[type="email"]')
	).getAttribute('readonly') != null

	println('TC-018 PASS: Data profil berhasil diperbarui dan tetap tersimpan setelah refresh.')

} finally {
	WebUI.closeBrowser()
}
