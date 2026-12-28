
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
	// 1. DAFTAR BLOG
	// =====================================

	WebUI.navigateToUrl('http://localhost:5173/blog')

	wait.until(ExpectedConditions.presenceOfElementLocated(
		By.cssSelector('.blog-list-page')
	))

	wait.until {
		driver.findElements(
			By.cssSelector('.blog-list-page a.blog-card')
		).size() >= 3
	}

	def daftarBlog = driver.findElements(
		By.cssSelector('.blog-list-page a.blog-card')
	)

	assert daftarBlog.size() >= 3 :
		'Artikel blog kurang dari 3.'

	daftarBlog.take(3).eachWithIndex { kartu, index ->

		def judul = kartu.findElement(By.cssSelector('h2'))
		def tanggal = kartu.findElement(By.cssSelector('.date'))

		assert judul.getText().trim() != '' :
			'Judul artikel kosong.'

		assert tanggal.getText().trim() != '' :
			'Tanggal artikel kosong.'
	}

	println('PASS: Daftar blog menampilkan minimal 3 artikel.')

	// =====================================
	// 2. DETAIL BLOG
	// =====================================

	WebUI.navigateToUrl(
		'http://localhost:5173/blog/spot-mancing-jabar'
	)

	wait.until(ExpectedConditions.visibilityOfElementLocated(
		By.cssSelector('.content-wrapper h1')
	))

	def judulArtikel = driver.findElement(
		By.cssSelector('.content-wrapper h1')
	)

	assert judulArtikel.getText().trim() != ''

	def metaArtikel = driver.findElement(
		By.cssSelector('.content-wrapper .meta')
	)

	assert metaArtikel.getText().trim() != ''

	def isiArtikel = driver.findElement(
		By.cssSelector('.content-wrapper .blog-content')
	)

	assert isiArtikel.getText().trim() != '' :
		'Isi artikel tidak ditemukan.'

	println('PASS: Detail artikel berhasil ditampilkan.')

	// =====================================
	// 3. TENTANG KAMI
	// =====================================

	WebUI.navigateToUrl('http://localhost:5173/tentang')

	wait.until {
		def teks = driver.findElement(
			By.tagName('body')
		).getText().toUpperCase()

		teks.contains('TENTANG KAMI') &&
		teks.contains('FOKUS KAMI')
	}

	def teksTentang = driver.findElement(
		By.tagName('body')
	).getText().toUpperCase()

	assert teksTentang.contains('TENTANG KAMI')
	assert teksTentang.contains('FOKUS KAMI')

	println('PASS: Halaman Tentang Kami.')

	println('TC-024 BERHASIL.')

} finally {
	WebUI.closeBrowser()
}
