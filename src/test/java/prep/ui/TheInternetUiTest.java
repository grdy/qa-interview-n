package prep.ui;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

/**
 * UI-тесты на Selenide против учебного стенда
 * https://the-internet.herokuapp.com (классика для отработки автоматизации).
 *
 * Что демонстрируем:
 *  - настройка браузера через Configuration (headless для CI);
 *  - Selenide-локаторы ($, $$, byText, CSS/XPath);
 *  - неявные умные ожидания Selenide (should/shouldBe — до 4 сек по умолчанию);
 *  - типовой сценарий логина: позитив + негатив;
 *  - работа с чекбоксами и дропдауном;
 *  - Page Object-подход вынесен в LoginPage.
 */
class TheInternetUiTest {

    @BeforeAll
    static void setUp() {
        Configuration.browser = "chrome";
        Configuration.headless = true;          // в CI всегда headless
        Configuration.browserSize = "1280x900";
        Configuration.timeout = 10_000;         // мс — глобальный таймаут умных ожиданий
        Configuration.baseUrl = "https://the-internet.herokuapp.com";
    }

    @BeforeEach
    void closeDriver() {
        Selenide.closeWebDriver(); // чистая сессия на каждый тест — изоляция
    }

    @Test
    @DisplayName("Логин с валидными кредами -> сообщение об успехе")
    void successfulLogin() {
        LoginPage page = open("/login", LoginPage.class);
        page.login("tomsmith", "SuperSecretPassword!");
        $("#flash").shouldBe(visible)
                .shouldHave(text("You logged into a secure area!"));
        $(".button.secondary").shouldBe(visible); // кнопка Logout появилась
    }

    @Test
    @DisplayName("Логин с неверным паролем -> сообщение об ошибке")
    void failedLogin() {
        LoginPage page = open("/login", LoginPage.class);
        page.login("tomsmith", "wrong-password");
        $("#flash").shouldBe(visible)
                .shouldHave(text("Your password is invalid!"));
    }

    @Test
    @DisplayName("Чекбоксы: состояние переключается и читается")
    void checkboxes() {
        open("/checkboxes");
        var boxes = $$("#checkboxes input");
        boxes.shouldHave(com.codeborne.selenide.CollectionCondition.size(2));

        var first = boxes.get(0);
        var second = boxes.get(1);

        first.shouldNotBe(checked);
        second.shouldBe(checked);

        first.setSelected(true);
        second.setSelected(false);

        first.shouldBe(checked);
        second.shouldNotBe(checked);
    }

    @Test
    @DisplayName("Dropdown: выбор опции по тексту")
    void dropdown() {
        open("/dropdown");
        $("#dropdown").selectOption("Option 2");
        $("#dropdown").shouldHave(value("2"));
    }
}
