import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/Beranda')

def driver = DriverFactory.getWebDriver()

try {
    WebUI.waitForPageLoad(15)
    WebUI.delay(3)

    // Memastikan URL /Beranda dialihkan ke halaman utama (/)
    assert driver.currentUrl == 'http://localhost:5173/' :
        'Halaman /Beranda tidak dialihkan ke halaman utama. URL: ' + driver.currentUrl

    // Memastikan halaman Beranda tampil
    def halaman = driver.findElement(By.tagName('body'))

    assert halaman.isDisplayed() :
        'Halaman Beranda tidak tampil'

    assert halaman.getText().trim().length() > 0 :
        'Konten halaman Beranda kosong'

    // Memastikan terdapat 3 tautan artikel blog
    def artikelBlog = driver.findElements(
        By.xpath("//a[contains(@href, '/blog/')]")
    )

    assert artikelBlog.size() >= 3 :
        'Artikel blog terbaru tidak tampil lengkap. Jumlah tautan: ' + artikelBlog.size()

    WebUI.comment('PASS: URL /Beranda berhasil dialihkan ke /')
    WebUI.comment('PASS: Halaman Beranda berhasil ditampilkan')
    WebUI.comment('PASS: Terdapat minimal 3 tautan artikel blog terbaru')

} finally {
    WebUI.closeBrowser()
}