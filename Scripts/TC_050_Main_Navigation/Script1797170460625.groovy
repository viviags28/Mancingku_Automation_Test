
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.WebElement

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('http://localhost:5173/')

def driver = DriverFactory.getWebDriver()

try {
	WebUI.waitForPageLoad(15)
	WebUI.delay(2)

	// 1. Menu Tentang
	WebElement tentang = driver.findElements(
		By.xpath("//a[@href='/tentang']")
	).find { it.isDisplayed() && it.isEnabled() }

	assert tentang != null : 'Menu Tentang tidak ditemukan'
	tentang.click()
	WebUI.delay(2)

	assert driver.getCurrentUrl().contains('/tentang')
	WebUI.comment('PASS: Menu Tentang')

	// 2. Menu Spot
	WebElement spot = driver.findElements(
		By.xpath("//a[@href='/spot']")
	).find { it.isDisplayed() && it.isEnabled() }

	assert spot != null : 'Menu Spot tidak ditemukan'
	spot.click()
	WebUI.delay(2)

	assert driver.getCurrentUrl().contains('/spot')
	WebUI.comment('PASS: Menu Spot')

	// 3. Buka dropdown Perlengkapan
	WebElement dropdown = driver.findElements(
		By.cssSelector('li.dropdown')
	).find { it.isDisplayed() }

	assert dropdown != null : 'Dropdown Perlengkapan tidak ditemukan'

	dropdown.findElement(By.cssSelector('span.link')).click()
	WebUI.delay(1)

	// 4. Klik Umpan
	WebElement umpan = dropdown.findElements(
		By.cssSelector("ul.dropdown-menu a[href='/umpan']")
	).find { it.isDisplayed() && it.isEnabled() }

	assert umpan != null : 'Menu Umpan tidak ditemukan'

	umpan.click()
	WebUI.delay(2)

	assert driver.getCurrentUrl().contains('/umpan')
	WebUI.comment('PASS: Menu Umpan')

	// 5. Klik Alat Pancing
	WebElement alatPancing = dropdown.findElements(
		By.cssSelector("ul.dropdown-menu a[href='/peralatan']")
	).find { it.isDisplayed() && it.isEnabled() }

	assert alatPancing != null : 'Menu Alat Pancing tidak ditemukan'

	alatPancing.click()
	WebUI.delay(2)

	assert driver.getCurrentUrl().contains('/peralatan')
	WebUI.comment('PASS: Menu Alat Pancing')

	WebUI.comment('SELURUH PENGUJIAN NAVIGASI BERHASIL')

} finally {
	WebUI.closeBrowser()
}
