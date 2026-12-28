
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

    // Membuat email baru
    String emailBaru = 'qatester' + System.currentTimeMillis() + '@gmail.com'

    // Mengisi form registrasi
    def email = driver.findElement(By.cssSelector('input[type="email"]'))
    def password = driver.findElements(By.cssSelector('input[type="password"]'))

    assert password.size() == 2 : 'Kolom password tidak ditemukan lengkap'

    email.sendKeys(emailBaru)
    password[0].sendKeys('Tester123!')
    password[1].sendKeys('Tester123!')

    // Klik tombol Daftar
    def tombolDaftar = driver.findElement(
        By.cssSelector('button.login-btn')
    )

    assert tombolDaftar.isEnabled() : 'Tombol Daftar tidak aktif'

    tombolDaftar.click()

    // Periksa notifikasi
    WebUI.waitForAlert(10)

    def pesan = WebUI.getAlertText()

    assert pesan.contains('Registrasi berhasil!') :
        'Pesan registrasi tidak sesuai: ' + pesan

    WebUI.acceptAlert()
    WebUI.delay(2)

    // Verifikasi halaman login
    assert driver.currentUrl.contains('/signin') :
        'Pengguna tidak diarahkan ke halaman signin'

    WebUI.comment('PASS: Registrasi berhasil dengan email ' + emailBaru)

} finally {
    WebUI.closeBrowser()
}
