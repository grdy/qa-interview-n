package prep.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.jupiter.api.*;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Пример mobile-теста на Appium (Android, UiAutomator2).
 *
 * ВАЖНО: этот тест исключён из обычного прогона (см. pom.xml -> surefire excludes),
 * потому что для запуска нужны:
 *   1) Appium server:   npm i -g appium && appium driver install uiautomator2 && appium
 *   2) Android SDK + запущенный эмулятор (или реальный девайс по USB с включённой отладкой);
 *   3) APK тестируемого приложения (путь — в capability appium:app).
 *
 * Что демонстрируем (всё типовые вопросы про Appium):
 *  - Desired Capabilities / UiAutomator2Options — как мы говорим Appium, что запускать;
 *  - разница локаторов: AccessibilityId, id, XPath, UiSelector (Android);
 *  - явное ожидание через WebDriverWait (в Appium нет умных ожиданий Selenide);
 *  - жизненный цикл: driver в @BeforeEach, quit в @AfterEach;
 *  - для iOS аналогично: XCUITestOptions + IOSDriver.
 */
@Disabled("Требует Appium server + эмулятор/девайс — запускать вручную")
class AndroidSampleAppiumTest {

    private AndroidDriver driver;

    @BeforeEach
    void setUp() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setDeviceName("emulator-5554")
                // .setApp("/abs/path/to/app-debug.apk")  // либо appPackage/appActivity для установленного
                .setAppPackage("com.example")
                .setAppActivity(".MainActivity")
                .setNoReset(false)                        // чистое состояние приложения на каждый тест
                .setNewCommandTimeout(Duration.ofSeconds(120));

        driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit(); // иначе сессия висит на сервере
    }

    @Test
    @DisplayName("Пример: логин-форма на Android")
    void loginFlow() {
        // AccessibilityId — самый стабильный локатор (content-desc на Android,
        // accessibilityIdentifier на iOS). Договоритесь с разработкой, чтобы их проставляли.
        driver.findElement(AppiumBy.accessibilityId("username_input")).sendKeys("tomsmith");
        driver.findElement(AppiumBy.accessibilityId("password_input")).sendKeys("SuperSecretPassword!");
        driver.findElement(AppiumBy.accessibilityId("login_button")).click();

        // Явное ожидание: ждём именно результат, а не фиксированный sleep
        var wait = new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(10));
        var banner = wait.until(d -> d.findElement(AppiumBy.id("com.example:id/welcome_banner")));
        assertTrue(banner.isDisplayed(), "После логина должен показаться приветственный баннер");
    }

    @Test
    @DisplayName("Пример: UiSelector — когда нет ни id, ни AccessibilityId")
    void uiSelectorFallback() {
        var el = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"Войти\")"));
        assertTrue(el.isDisplayed());
    }
}
