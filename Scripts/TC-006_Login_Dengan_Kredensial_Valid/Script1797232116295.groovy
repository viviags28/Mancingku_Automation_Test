import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/signUp')

def driver = DriverFactory.getWebDriver()

try {
	WebUI.waitForPageLoad(15)
	WebUI.delay(2)

	// Membuat akun pengujian
	String emailBaru = 'qatester' + System.currentTimeMillis() + '@gmail.com'
	String passwordBaru = 'Tester123!'

	// Registrasi akun
	def email = driver.findElement(By.cssSelector('input[type="email"]'))
	def password = driver.findElements(By.cssSelector('input[type="password"]'))

	assert password.size() == 2 : 'Kolom password tidak ditemukan lengkap'

	email.sendKeys(emailBaru)
	password[0].sendKeys(passwordBaru)
	password[1].sendKeys(passwordBaru)

	def tombolDaftar = driver.findElement(By.cssSelector('button.login-btn'))
	tombolDaftar.click()

	// Memastikan registrasi berhasil
	WebUI.waitForAlert(10)

	def pesanRegistrasi = WebUI.getAlertText()

	assert pesanRegistrasi.contains('Registrasi berhasil!') :
		'Registrasi gagal: ' + pesanRegistrasi

	WebUI.acceptAlert()
	WebUI.delay(2)

	assert driver.currentUrl.contains('/signin') :
		'Tidak diarahkan ke halaman signin setelah registrasi'

	// Login menggunakan akun yang baru didaftarkan
	def emailLogin = driver.findElement(By.cssSelector('input[type="email"]'))
	def passwordLogin = driver.findElement(By.cssSelector('input[type="password"]'))

	emailLogin.sendKeys(emailBaru)
	passwordLogin.sendKeys(passwordBaru)

	def tombolMasuk = driver.findElement(By.cssSelector('button.login-btn'))
	tombolMasuk.click()

	// Menunggu proses login
	WebUI.delay(3)

	// Memastikan berhasil masuk ke halaman utama
	assert driver.currentUrl == 'http://localhost:5173/' :
		'Pengguna tidak diarahkan ke halaman utama. URL: ' + driver.currentUrl

	WebUI.comment('PASS: Login berhasil menggunakan akun ' + emailBaru)
	WebUI.comment('PASS: Pengguna berhasil diarahkan ke halaman utama (/)')
	WebUI.comment('PASS: TC-006 selesai')

} finally {
	WebUI.closeBrowser()
}