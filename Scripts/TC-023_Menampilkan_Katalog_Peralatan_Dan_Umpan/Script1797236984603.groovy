
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import java.time.Duration

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(30))

try {

	// =====================================
	// 1. HALAMAN KATALOG PERALATAN
	// =====================================

	WebUI.navigateToUrl('http://localhost:5173/peralatan')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.peralatan-page h1')
	))

	assert driver.findElement(
		By.cssSelector('.peralatan-page h1')
	).getText().contains('Macam - macam Alat Pancing')

	// Tunggu data API selesai dimuat
	wait.until {
		driver.findElements(
			By.cssSelector('.peralatan-page .equip-card')
		).size() > 0
	}

	def kartuPeralatan = driver.findElements(
		By.cssSelector('.peralatan-page .equip-card')
	)

	assert kartuPeralatan.size() == 8 :
		'Jumlah produk peralatan tidak sesuai. Ditemukan: ' + kartuPeralatan.size()

	// Periksa setiap kartu peralatan
	kartuPeralatan.eachWithIndex { kartu, index ->

		def judul = kartu.findElement(By.cssSelector('h2'))
		def gambar = kartu.findElement(By.cssSelector('img.equip-img'))
		def deskripsi = kartu.findElement(By.cssSelector('.content p'))
		def tombolBeli = kartu.findElement(By.cssSelector('button.buy-btn'))

		assert judul.getText().trim() != '' :
			'Nama peralatan kosong pada kartu ' + (index + 1)

		assert gambar.getAttribute('src') != '' :
			'Gambar peralatan tidak memiliki sumber pada kartu ' + (index + 1)

		assert deskripsi.getText().trim() != '' :
			'Deskripsi peralatan kosong pada kartu ' + (index + 1)

		assert tombolBeli.isDisplayed() :
			'Tombol Beli tidak tampil pada kartu ' + (index + 1)

		assert driver.executeScript(
			"return arguments[0].complete && arguments[0].naturalWidth > 0",
			gambar
		) :
			'Gambar peralatan gagal dimuat pada kartu ' + (index + 1)
	}

	println('Katalog peralatan berhasil diperiksa: 8 produk.')

	// =====================================
	// 2. HALAMAN KATALOG UMPAN
	// =====================================

	WebUI.navigateToUrl('http://localhost:5173/umpan')

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.umpan-page h1')
	))

	assert driver.findElement(
		By.cssSelector('.umpan-page h1')
	).getText().contains('Macam - macam Umpan')

	// Tunggu data API selesai dimuat
	wait.until {
		driver.findElements(
			By.cssSelector('.umpan-page .equip-card')
		).size() > 0
	}

	def kartuUmpan = driver.findElements(
		By.cssSelector('.umpan-page .equip-card')
	)

	assert kartuUmpan.size() == 8 :
		'Jumlah produk umpan tidak sesuai. Ditemukan: ' + kartuUmpan.size()

	// Periksa setiap kartu umpan
	kartuUmpan.eachWithIndex { kartu, index ->

		def judul = kartu.findElement(By.cssSelector('h2'))
		def gambar = kartu.findElement(By.cssSelector('img.equip-img'))
		def deskripsi = kartu.findElement(By.cssSelector('.content p'))
		def tombolBeli = kartu.findElement(By.cssSelector('button.buy-btn'))

		assert judul.getText().trim() != '' :
			'Nama umpan kosong pada kartu ' + (index + 1)

		assert gambar.getAttribute('src') != '' :
			'Gambar umpan tidak memiliki sumber pada kartu ' + (index + 1)

		assert deskripsi.getText().trim() != '' :
			'Deskripsi umpan kosong pada kartu ' + (index + 1)

		assert tombolBeli.isDisplayed() :
			'Tombol Beli tidak tampil pada kartu ' + (index + 1)

		assert driver.executeScript(
			"return arguments[0].complete && arguments[0].naturalWidth > 0",
			gambar
		) :
			'Gambar umpan gagal dimuat pada kartu ' + (index + 1)
	}

	println('Katalog umpan berhasil diperiksa: 8 produk.')

	println('TC-023 PASS: Kedua katalog berhasil ditampilkan.')

} finally {
	WebUI.closeBrowser()
}
