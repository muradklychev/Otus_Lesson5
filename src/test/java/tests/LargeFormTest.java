package test.java.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import test.java.config.TestConfig;
import test.java.driver.WebDriverFactory;
import test.java.pages.LargeFormPage;
import test.java.pages.SubmittedFormPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LargeFormTest {
    private static final Logger log = LogManager.getLogger(LargeFormTest.class);
    private WebDriver driver;
    private LargeFormPage formPage;

    @BeforeEach
    void setUp() {
        log.info("Запуск теста LargeForm, браузер: {}, пользователь: {}",
                TestConfig.browser(), TestConfig.username());
        driver = WebDriverFactory.createNewDriver(TestConfig.browser().name());
        formPage = new LargeFormPage(driver);
    }

    @Test
    @DisplayName("Заполнение большой формы, проверка пароля и отправка")
    void fillLargeFormAndSubmit() {
        String username = TestConfig.username();
        String password = TestConfig.password();
        formPage
                .open()
                .fillAccount(username, password)
                .fillDetails()
                .fillPreferences()
                .acceptTerms();
        assertTrue(formPage.isPasswordConfirmed(password),
                "Введённый пароль должен совпадать с ожидаемым");
        SubmittedFormPage submittedPage = formPage.submit();
        assertEquals("Form Submitted", submittedPage.resultTitle(),
                "Форма должна быть отправлена");
        Map<String, String> data = submittedPage.submittedData();
        assertEquals(username, data.get("first_name"), "First name должен совпадать с введённым");
        assertEquals("Doe", data.get("last_name"), "Last name должен совпадать с введённым");
        assertEquals(username + "@example.com", data.get("email"), "Email должен совпадать с введённым");
        assertEquals("1990-01-01", data.get("birthday"), "Birthday должен совпадать с введённым");
        assertEquals("phone", data.get("contact"), "Contact me by должен совпадать с выбранным");
        assertEquals("10", data.get("experience"), "Years of experience должен совпадать с установленным");
        assertEquals("#00ff00", data.get("color"), "Favorite color должен совпадать с установленным");
        assertEquals("accepted", data.get("terms"), "Terms должны быть приняты");
        assertTrue(data.get("interests").contains("testing"), "Среди interests должен быть testing");
        assertTrue(data.get("password").matches("\\*+"),
                "Пароль на странице должен быть замаскирован звёздочками");
        log.info("Тест прошёл: форма заполнена, отправлена, данные корректно выведены на страницу");
    }

    @AfterEach
    void tearDown() {
        log.info("Закрываю браузер");
        if (driver != null) {
            driver.quit();
        }
    }
}
