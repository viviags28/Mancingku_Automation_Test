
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

	// 1. REGISTRASI
	WebUI.navigateToUrl('http://localhost:5173/signUp')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	def passwordFields = driver.findElements(
		By.cssSelector('input[type="password"]')
	)

	passwordFields[0].sendKeys(password)
	passwordFields[1].sendKeys(password)

	driver.executeScript(
		"arguments[0].click();",
		driver.findElement(By.cssSelector('button.login-btn'))
	)

	wait.until(ExpectedConditions.alertIsPresent())
	def alertReg = driver.switchTo().alert()
	assert alertReg.getText().contains('Registrasi berhasil')
	alertReg.accept()

	// 2. LOGIN
	wait.until(ExpectedConditions.urlContains('/signin'))

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	driver.findElement(
		By.cssSelector('input[type="password"]')
	).sendKeys(password)

	driver.executeScript(
		"arguments[0].click();",
		driver.findElement(By.cssSelector('button.login-btn'))
	)

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// 3. PERIKSA STATUS LOGIN DI LOCAL STORAGE
	wait.until {
		driver.executeScript(
			"return localStorage.getItem('user') !== null"
		)
	}

	def dataUser = driver.executeScript(
		"return localStorage.getItem('user')"
	)

	assert dataUser != null : 'Data user tidak tersimpan di localStorage.'

	println('Data user tersimpan: ' + dataUser)

	// 4. MUAT ULANG HALAMAN AGAR NAVBAR MEMBACA STATUS LOGIN
	WebUI.refresh()

	wait.until(ExpectedConditions.urlToBe('http://localhost:5173/'))

	// 5. TUNGGU TOMBOL LOGOUT
	def tombolLogout = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.desktop-only .btn-logout')
		)
	)

	assert tombolLogout.isDisplayed()

	// 6. KLIK LOGOUT
	driver.executeScript(
		"arguments[0].click();",
		tombolLogout
	)

	// 7. VERIFIKASI ALERT LOGOUT
	wait.until(ExpectedConditions.alertIsPresent())

	def alertLogout = driver.switchTo().alert()

	assert alertLogout.getText() == 'Berhasil logout'
	alertLogout.accept()

	// 8. VERIFIKASI PENGALIHAN HALAMAN
	wait.until(ExpectedConditions.urlContains('/signin'))

	assert driver.currentUrl.contains('/signin')

	// 9. VERIFIKASI TOMBOL MASUK DAN DAFTAR
	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.desktop-only .btn-signIN')
	))

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.desktop-only .btn-signUP')
	))

	assert driver.findElement(
		By.cssSelector('.desktop-only .btn-signIN')
	).isDisplayed()

	assert driver.findElement(
		By.cssSelector('.desktop-only .btn-signUP')
	).isDisplayed()

	// 10. VERIFIKASI DATA LOGIN DIHAPUS
	assert driver.executeScript(
		"return localStorage.getItem('user')"
	) == null

	assert driver.executeScript(
		"return localStorage.getItem('userId')"
	) == null

	println('TC-022 PASS: Logout berhasil.')

} finally {
	WebUI.closeBrowser()
}
