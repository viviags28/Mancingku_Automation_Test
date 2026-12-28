
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/tentang')

def driver = DriverFactory.getWebDriver()

try {
    WebUI.waitForPageLoad(15)
    WebUI.delay(2)

    assert driver.getCurrentUrl().contains('/tentang')
    assert driver.findElement(By.tagName('body')).getText().trim().length() > 0

    WebUI.comment('PASS: Halaman Tentang berhasil dibuka')
} finally {
    WebUI.closeBrowser()
}
