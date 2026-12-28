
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

    String emailBaru = 'qatester' + System.currentTimeMillis() + '@gmail.com'

    def email = driver.findElement(By.cssSelector('input[type="email"]'))
    def password = driver.findElements(By.cssSelector('input[type="password"]'))

    assert password.size() == 2 : 'Kolom password tidak ditemukan'

    email.sendKeys(emailBaru)
    password[0].sendKeys('Tester123!')
    password[1].sendKeys('Tester456!')

    driver.findElement(By.cssSelector('button.login-btn')).click()

    WebUI.waitForAlert(10)

    def pesan = WebUI.getAlertText()

    assert pesan.contains('Konfirmasi password tidak sama!') :
        'Pesan validasi tidak sesuai: ' + pesan

    WebUI.acceptAlert()
    WebUI.delay(1)

    assert driver.currentUrl.contains('/signUp') :
        'Halaman berpindah meskipun konfirmasi password salah'

    WebUI.comment('PASS: Registrasi ditolak karena konfirmasi password berbeda')

} finally {
    WebUI.closeBrowser()
}