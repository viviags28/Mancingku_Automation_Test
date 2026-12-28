
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/spot/saung-kemangi')

def driver = DriverFactory.getWebDriver()

try {
	WebUI.waitForPageLoad(15)
	WebUI.delay(5)

	WebUI.comment('URL: ' + driver.currentUrl)

	def teksHalaman = driver.findElement(By.tagName('body')).getText()

	WebUI.comment('ISI HALAMAN DETAIL SPOT:')
	WebUI.comment(teksHalaman)

} finally {
	WebUI.closeBrowser()
}
