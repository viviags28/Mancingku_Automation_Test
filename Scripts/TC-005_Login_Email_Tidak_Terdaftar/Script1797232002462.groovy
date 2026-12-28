
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType

String baseUrl = 'http://localhost:5173'
String email = 'emailtidakterdaftar' + System.currentTimeMillis() + '@gmail.com'
String password = 'Tester123!'

TestObject emailField = new TestObject('email')
emailField.addProperty('xpath', ConditionType.EQUALS, '//input[@type="email"]')

TestObject passwordField = new TestObject('password')
passwordField.addProperty('xpath', ConditionType.EQUALS, '//input[@type="password"]')

TestObject submitButton = new TestObject('submitButton')
submitButton.addProperty('css', ConditionType.EQUALS, 'button.login-btn')

// Membuka halaman login
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(baseUrl + '/signin')

WebUI.waitForElementVisible(emailField, 10)

// Mengisi email yang belum terdaftar
WebUI.setText(emailField, email)
WebUI.setText(passwordField, password)

// Klik tombol Masuk
WebUI.click(submitButton)

// Memeriksa pesan kesalahan
WebUI.waitForAlert(10)
String loginAlert = WebUI.getAlertText()

WebUI.verifyMatch(loginAlert, '.*Email salah.*', true)
WebUI.acceptAlert()

// Memastikan pengguna tetap di halaman login
WebUI.verifyMatch(WebUI.getUrl(), '.*signin.*', true)

WebUI.closeBrowser()
