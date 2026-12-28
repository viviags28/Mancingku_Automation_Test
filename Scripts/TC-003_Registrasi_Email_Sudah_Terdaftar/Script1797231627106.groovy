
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

    String emailUji = 'qatester' + System.currentTimeMillis() + '@gmail.com'

    // Registrasi pertama untuk membuat akun
    def isiForm = {
        def email = driver.findElement(By.cssSelector('input[type="email"]'))
        def passwords = driver.findElements(By.cssSelector('input[type="password"]'))

        email.clear()
        email.sendKeys(emailUji)

        passwords[0].clear()
        passwords[0].sendKeys('Tester123!')

        passwords[1].clear()
        passwords[1].sendKeys('Tester123!')
    }

    isiForm()

    driver.findElement(By.cssSelector('button.login-btn')).click()

    WebUI.waitForAlert(10)
    def pesanAwal = WebUI.getAlertText()

    assert pesanAwal.contains('Registrasi berhasil!') :
        'Registrasi pertama gagal: ' + pesanAwal

    WebUI.acceptAlert()
    WebUI.delay(3)

    // Kembali ke halaman registrasi
    WebUI.navigateToUrl('http://localhost:5173/signUp')
    WebUI.delay(2)

    // Coba daftarkan email yang sama
    isiForm()

    driver.findElement(By.cssSelector('button.login-btn')).click()

    WebUI.waitForAlert(10)

    def pesanDuplikat = WebUI.getAlertText()

    assert pesanDuplikat.toLowerCase().contains('email sudah terdaftar') :
        'Pesan penolakan email duplikat tidak sesuai: ' + pesanDuplikat

    WebUI.acceptAlert()
    WebUI.delay(1)

    assert driver.currentUrl.contains('/signUp') :
        'Halaman berpindah setelah registrasi duplikat'

    WebUI.comment('PASS: Sistem menolak registrasi dengan email yang sudah terdaftar')

} finally {
    WebUI.closeBrowser()
}
