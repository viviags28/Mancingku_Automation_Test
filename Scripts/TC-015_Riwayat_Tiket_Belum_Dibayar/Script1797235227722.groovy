
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.Select
import java.time.Duration
import java.time.LocalDate

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(25))

try {

	// ==========================================
	// 1. REGISTRASI AKUN BARU
	// ==========================================

	String email = "qatester${System.currentTimeMillis()}@gmail.com"
	String password = "Tester123!"

	WebUI.navigateToUrl('http://localhost:5173/signUp')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	def passwordInputs = driver.findElements(
		By.cssSelector('input[type="password"]')
	)

	passwordInputs[0].sendKeys(password)
	passwordInputs[1].sendKeys(password)

	driver.findElement(
		By.cssSelector('button.login-btn')
	).click()

	Thread.sleep(1500)

	try {
		driver.switchTo().alert().accept()
	} catch (Exception e) {
		println('Tidak ada alert registrasi.')
	}

	// ==========================================
	// 2. LOGIN
	// ==========================================

	WebUI.navigateToUrl('http://localhost:5173/signin')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('input[type="email"]')
	)).sendKeys(email)

	driver.findElement(
		By.cssSelector('input[type="password"]')
	).sendKeys(password)

	driver.findElement(
		By.cssSelector('button.login-btn')
	).click()

	Thread.sleep(2000)

	try {
		driver.switchTo().alert().accept()
	} catch (Exception e) {
		println('Tidak ada alert login.')
	}

	// ==========================================
	// 3. MEMBUKA HALAMAN DETAIL SPOT
	// ==========================================

	WebUI.navigateToUrl(
		'http://localhost:5173/spot/saung-kemangi'
	)

	def tombolPesan = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.xpath("//button[contains(.,'Pesan Sekarang')]")
		)
	)

	tombolPesan.click()

	// ==========================================
	// 4. MEMBUAT PEMESANAN BARU
	// ==========================================

	def tanggal = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('form.booking-form input[type="date"]')
		)
	)

	String tanggalPesan = LocalDate.now().plusDays(3).toString()

	driver.executeScript(
		"arguments[0].value = arguments[1];" +
		"arguments[0].dispatchEvent(new Event('input', {bubbles:true}));" +
		"arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
		tanggal,
		tanggalPesan
	)

	Thread.sleep(2000)

	// Pilih sesi pertama yang tersedia
	def sesi = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('.jam-btn')
		)
	)

	sesi.click()

	// Isi jumlah orang
	def jumlah = driver.findElement(
		By.cssSelector('form.booking-form input[type="number"]')
	)

	jumlah.clear()
	jumlah.sendKeys('2')

	// Tidak menyewa alat
	def sewa = driver.findElement(
		By.cssSelector('form.booking-form select')
	)

	new Select(sewa).selectByValue('tidak')

	// ==========================================
	// 5. KIRIM PEMESANAN
	// ==========================================

	def tombolBooking = driver.findElement(
		By.cssSelector('form.booking-form button[type="submit"]')
	)

	driver.executeScript(
		"arguments[0].click();",
		tombolBooking
	)

	// Pastikan masuk ke halaman pembayaran
	wait.until(
		ExpectedConditions.urlContains('/payment/')
	)

	println('Pemesanan berhasil dibuat.')
	println('Tanggal pemesanan: ' + tanggalPesan)

	// ==========================================
	// 6. TINGGALKAN HALAMAN PEMBAYARAN
	// ==========================================

	// Tidak memilih metode pembayaran.
	// Tidak menekan tombol Lanjutkan Pembayaran.
	// Pesanan dibiarkan berstatus pending.

	Thread.sleep(1000)

	// ==========================================
	// 7. MEMBUKA HALAMAN PROFIL
	// ==========================================

	WebUI.navigateToUrl(
		'http://localhost:5173/profile'
	)

	Thread.sleep(2500)

	try {
		driver.switchTo().alert().accept()
	} catch (Exception e) {
		println('Tidak ada alert profil.')
	}

	Thread.sleep(1500)

	// ==========================================
	// 8. MEMBUKA MENU TIKET SAYA
	// ==========================================

	def menuTiket = driver.findElements(
		By.cssSelector('.sidebar button.menu-item')
	).find {
		it.findElements(By.tagName('span')).any {
			it.getText().trim() == 'Tiket Saya'
		}
	}

	assert menuTiket != null :
		'Tombol Tiket Saya tidak ditemukan.'

	driver.executeScript(
		"arguments[0].click();",
		menuTiket
	)

	Thread.sleep(2000)

	// Dropdown kedua merupakan menu Tiket Saya
	def dropdownTiket = driver.findElements(
		By.cssSelector('.sidebar ul.ticket-dropdown')
	)

	assert dropdownTiket.size() >= 2 :
		'Dropdown Tiket Saya tidak ditemukan.'

	def dropdown = dropdownTiket[1]

	assert dropdown.isDisplayed() :
		'Dropdown Tiket Saya tidak terbuka.'

	// ==========================================
	// 9. MEMERIKSA PESANAN PENDING
	// ==========================================

	def daftarTiket = dropdown.findElements(
		By.cssSelector('li.ticket-item')
	)

	println('Jumlah tiket pada riwayat: ' + daftarTiket.size())

	boolean tiketPendingDitemukan = daftarTiket.any {
		it.getText().toLowerCase().contains('saung kemangi')
	}

	assert tiketPendingDitemukan :
		'Pesanan pending Saung Kemangi tidak muncul pada menu Tiket Saya.'

	println('PASS: Pesanan pending berhasil ditampilkan pada riwayat tiket.')

} finally {
	WebUI.closeBrowser()
}
