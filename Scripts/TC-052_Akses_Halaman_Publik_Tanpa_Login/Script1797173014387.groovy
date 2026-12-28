
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()

try {
    def halamanPublik = [
        [nama: 'Spot', url: 'http://localhost:5173/spot'],
        [nama: 'Umpan', url: 'http://localhost:5173/umpan'],
        [nama: 'Peralatan', url: 'http://localhost:5173/peralatan'],
        [nama: 'Blog', url: 'http://localhost:5173/blog']
    ]

    halamanPublik.each { halaman ->
        WebUI.navigateToUrl(halaman.url)
        WebUI.waitForPageLoad(15)
        WebUI.delay(2)

        assert driver.getCurrentUrl().contains(
            new URI(halaman.url).getPath()
        ) : "Gagal membuka halaman ${halaman.nama}"

        def bodyText = driver.findElement(By.tagName('body')).getText()

        assert bodyText.trim().length() > 0 :
            "Halaman ${halaman.nama} kosong"

        WebUI.comment("PASS: Halaman ${halaman.nama} dapat diakses tanpa login")
    }

    WebUI.comment('SELURUH PENGUJIAN AKSES HALAMAN PUBLIK BERHASIL')

} finally {
    WebUI.closeBrowser()
}
