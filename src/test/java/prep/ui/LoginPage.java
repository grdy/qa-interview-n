package prep.ui;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;

/**
 * Page Object для страницы логина the-internet.herokuapp.com/login.
 *
 * Зачем Page Object (частый вопрос на собесе):
 *  - локаторы и действия со страницей в одном месте — при смене верстки
 *    правим один класс, а не 50 тестов;
 *  - тест читается как сценарий на языке предметной области;
 *  - переиспользование шагов между тестами.
 */
public class LoginPage {

    private final SelenideElement username = $("#username");
    private final SelenideElement password = $("#password");
    private final SelenideElement submit = $("button[type='submit']");

    public void login(String user, String pass) {
        username.setValue(user);
        password.setValue(pass);
        submit.click();
    }
}
