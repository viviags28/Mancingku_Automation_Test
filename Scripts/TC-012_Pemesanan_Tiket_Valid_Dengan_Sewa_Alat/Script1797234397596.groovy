
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions
import java.time.Duration
import java.time.LocalDate

WebUI.openBrowser('')
WebUI.maximizeWindow()

def driver = DriverFactory.getWebDriver()
def wait = new WebDriverWait(driver, Duration.ofSeconds(15))

try {
    // Registrasi akun pengujian
    def email = "qatester${System.currentTimeMillis()}@gmail.com"
    def password = "Tester123!"

    WebUI.navigateToUrl('http://localhost:5173/signUp')

    driver.findElement(By.cssSelector('input[type="email"]')).sendKeys(email)
    driver.findElement(By.cssSelector('input[type="password"]')).sendKeys(password)

    def passwordFields = driver.findElements(By.cssSelector('input[type="password"]'))
    if (passwordFields.size() > 1) {
        passwordFields[1].sendKeys(password)
    }

    driver.findElement(By.cssSelector('button.login-btn')).click()

    wait.until(ExpectedConditions.alertIsPresent())
    driver.switchTo().alert().accept()

    // Login
    WebUI.navigateToUrl('http://localhost:5173/signin')

    def loginFields = driver.findElements(By.cssSelector('input'))
    loginFields[0].sendKeys(email)
    loginFields[1].sendKeys(password)

    driver.findElement(By.cssSelector('button.login-btn')).click()
    Thread.sleep(2000)

    // Buka detail spot
    WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')

    wait.until(ExpectedConditions.elementToBeClickable(
        By.xpath("//button[contains(.,'Pesan Sekarang')]")
    )).click()

    wait.until(ExpectedConditions.visibilityOfElementLocated(
        By.cssSelector('form.booking-form')
    ))

    // Pilih tanggal
    def tanggal = LocalDate.now().plusDays(2).toString()
    def dateInput = driver.findElement(By.cssSelector('input[type="date"]'))

    dateInput.sendKeys(tanggal)

    // Tunggu sesi tersedia
    wait.until(ExpectedConditions.visibilityOfElementLocated(
        By.cssSelector('.jam-btn')
    ))

    def sesi = driver.findElements(By.cssSelector('.jam-btn:not(:disabled)'))
    assert sesi.size() > 0 : 'Tidak ada sesi tersedia'

    sesi[0].click()

    // Isi jumlah orang
    def jumlah = driver.findElement(By.cssSelector('input[type="number"]'))
    jumlah.clear()
    jumlah.sendKeys('2')

    // Pilih sewa alat
    def selects = driver.findElements(By.cssSelector('form.booking-form select'))
    selects[0].sendKeys('ya')

    // Pilih jenis alat
    wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
        By.cssSelector('form.booking-form select'), 1
    ))

    selects = driver.findElements(By.cssSelector('form.booking-form select'))
    selects[1].sendKeys('Joran & Reel Spinning')

    // Periksa total biaya
    wait.until(ExpectedConditions.visibilityOfElementLocated(
        By.cssSelector('.total-section')
    ))

    def total = driver.findElement(By.cssSelector('.total-section')).getText()
    assert total.contains('Total Biaya') : 'Total biaya tidak ditemukan'

    // Kirim pemesanan
    driver.findElement(By.cssSelector('button[type="submit"]')).click()

    wait.until(ExpectedConditions.urlContains('/payment/'))

    assert driver.currentUrl.contains('/payment/') :
        'Pengguna tidak diarahkan ke halaman pembayaran'

    println('PASS: Pemesanan valid dengan sewa alat berhasil.')
    println('Total biaya: ' + total)
    println('URL pembayaran: ' + driver.currentUrl)

} finally {
    WebUI.closeBrowser()
}
