
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType

String baseUrl = 'http://localhost:5173'
String email = 'qatest' + System.currentTimeMillis() + '@gmail.com'
String password = 'Tester123!'
String wrongPassword = 'Salah123!'

TestObject emailField = new TestObject('email')
emailField.addProperty('xpath', ConditionType.EQUALS, '//input[@type="email"]')

TestObject passwordField = new TestObject('password')
passwordField.addProperty('xpath', ConditionType.EQUALS, '(//input[@type="password"])[1]')

TestObject confirmField = new TestObject('confirmPassword')
confirmField.addProperty('xpath', ConditionType.EQUALS, '(//input[@type="password"])[2]')

TestObject submitButton = new TestObject('submitButton')
submitButton.addProperty('css', ConditionType.EQUALS, 'button.login-btn')

// Membuat akun untuk kebutuhan pengujian
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(baseUrl + '/signUp')

WebUI.waitForElementVisible(emailField, 10)
WebUI.setText(emailField, email)
WebUI.setText(passwordField, password)
WebUI.setText(confirmField, password)

WebUI.verifyMatch(WebUI.getAttribute(confirmField, 'value'), password, false)

WebUI.click(submitButton)

WebUI.waitForAlert(10)
String registerAlert = WebUI.getAlertText()
WebUI.verifyMatch(registerAlert, '.*Registrasi berhasil.*', true)
WebUI.acceptAlert()

WebUI.waitForPageLoad(10)

// Pengujian login menggunakan password salah
WebUI.navigateToUrl(baseUrl + '/signin')
WebUI.waitForElementVisible(emailField, 10)

WebUI.setText(emailField, email)
WebUI.setText(passwordField, wrongPassword)
WebUI.click(submitButton)

WebUI.waitForAlert(10)
String loginAlert = WebUI.getAlertText()

WebUI.verifyMatch(loginAlert, '.*Password salah.*', true)
WebUI.acceptAlert()

WebUI.verifyMatch(WebUI.getUrl(), '.*signin.*', true)

WebUI.closeBrowser()