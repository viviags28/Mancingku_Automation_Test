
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
	// 1. REGISTRASI AKUN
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
	// 3. MEMBUAT PEMESANAN
	// ==========================================

	WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')

	def tombolPesan = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.xpath("//button[contains(.,'Pesan Sekarang')]")
		)
	)

	tombolPesan.click()

	def tanggal = wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('form.booking-form input[type="date"]')
		)
	)

	String tanggalPesan = LocalDate.now().plusDays(2).toString()

	driver.executeScript(
		"arguments[0].value = arguments[1];" +
		"arguments[0].dispatchEvent(new Event('input', {bubbles:true}));" +
		"arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
		tanggal,
		tanggalPesan
	)

	Thread.sleep(2000)

	def sesi = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('.jam-btn')
		)
	)

	sesi.click()

	def jumlah = driver.findElement(
		By.cssSelector('form.booking-form input[type="number"]')
	)

	jumlah.clear()
	jumlah.sendKeys('2')

	def sewa = driver.findElement(
		By.cssSelector('form.booking-form select')
	)

	new Select(sewa).selectByValue('tidak')

	def tombolBooking = driver.findElement(
		By.cssSelector('form.booking-form button[type="submit"]')
	)

	driver.executeScript(
		"arguments[0].click();",
		tombolBooking
	)

	wait.until(ExpectedConditions.urlContains('/payment/'))

	// ==========================================
	// 4. MELAKUKAN PEMBAYARAN QRIS
	// ==========================================

	def metodeQRIS = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.xpath("//div[contains(@class,'method')][.//span[text()='QRIS']]")
		)
	)

	metodeQRIS.click()

	def tombolBayar = wait.until(
		ExpectedConditions.elementToBeClickable(
			By.cssSelector('button.btn-pay')
		)
	)

	driver.executeScript(
		"arguments[0].click();",
		tombolBayar
	)

	wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.QRIS-content')
		)
	)

	wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.success-content')
		)
	)

	Thread.sleep(1000)

	// ==========================================
	// 5. MEMBUKA HALAMAN PROFIL
	// ==========================================

	WebUI.navigateToUrl('http://localhost:5173/profile')

	Thread.sleep(2500)

	// Tangani alert jika muncul
	try {
		driver.switchTo().alert().accept()
	} catch (Exception e) {
		println('Tidak ada alert profil.')
	}

	Thread.sleep(1500)

	// ==========================================
	// 6. MEMBUKA MENU TIKET SAYA
	// ==========================================

	// Pilih tombol menu yang teksnya Tiket Saya
	def menuTiket = driver.findElements(
		By.cssSelector('.sidebar button.menu-item')
	).find {
		it.findElements(By.tagName('span')).any {
			it.getText().trim() == 'Tiket Saya'
		}
	}

	assert menuTiket != null :
		'Tombol menu Tiket Saya tidak ditemukan.'

	driver.executeScript(
		"arguments[0].click();",
		menuTiket
	)

	Thread.sleep(1500)

	// Dropdown kedua adalah dropdown Tiket Saya
	def dropdownTiket = driver.findElements(
		By.cssSelector('.sidebar ul.ticket-dropdown')
	)

	assert dropdownTiket.size() >= 2 :
		'Dropdown menu tiket tidak ditemukan.'

	def dropdown = dropdownTiket[1]

	assert dropdown.isDisplayed() :
		'Dropdown Tiket Saya belum terbuka.'

	// ==========================================
	// 7. MEMERIKSA DAN MEMILIH TIKET
	// ==========================================

	// Tunggu sampai data tiket selesai dimuat
	wait.until {
		dropdown.findElements(
			By.cssSelector('li.ticket-item')
		).size() > 0
	}

	def daftarTiket = dropdown.findElements(
		By.cssSelector('li.ticket-item')
	)

	assert daftarTiket.size() > 0 :
		'Tidak ada tiket pada riwayat pemesanan.'

	println('Jumlah tiket ditemukan: ' + daftarTiket.size())

	driver.executeScript(
		"arguments[0].click();",
		daftarTiket[0]
	)

	// ==========================================
	// 8. VERIFIKASI DETAIL TIKET
	// ==========================================

	wait.until(
		ExpectedConditions.visibilityOfElementLocated(
			By.cssSelector('.ticket-detail')
		)
	)

	def detail = driver.findElement(
		By.cssSelector('.ticket-detail')
	).getText()

	assert detail.contains('Tanggal:') :
		'Tanggal tiket tidak ditemukan.'

	assert detail.contains('Sesi:') :
		'Informasi sesi tidak ditemukan.'

	assert detail.contains('Jumlah:') :
		'Jumlah tiket tidak ditemukan.'

	// ==========================================
	// 9. VERIFIKASI QR CODE
	// ==========================================

	wait.until {
		def gambar = driver.findElements(
			By.cssSelector('.barcode-img')
		)

		gambar.size() > 0 &&
		gambar[0].getAttribute('src')?.startsWith('data:image')
	}

	def qr = driver.findElement(
		By.cssSelector('.barcode-img')
	)

	assert qr.isDisplayed() :
		'QR Code tiket tidak tampil.'

	println('PASS: Tiket pemesanan berhasil ditampilkan.')
	println('Detail tiket: ' + detail)

} finally {
	WebUI.closeBrowser()
}
