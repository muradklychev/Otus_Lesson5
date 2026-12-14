package org.example.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.TestConfig;
import org.example.driver.WebDriverFactory;
import org.example.pages.LargeFormPage;
import org.example.pages.SubmittedFormPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LargeFormTest {
    private static final Logger log = LogManager.getLogger(LargeFormTest.class);
    private static final String LAST_NAME = "Doe";
    private static final String NICKNAME = "nickname1";
    private static final String BIRTHDAY = "1990-01-01";
    private static final String AGE = "30";
    private static final String COUNTRY = "us";
    private static final List<String> LANGUAGES = List.of("English", "German");
    private static final String BIO = "Автотест заполняет большую форму";
    private static final String CONTACT = "phone";
    private static final String EXPERIENCE = "10";
    private static final String COLOR = "#00ff00";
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
        String username;
        username = TestConfig.username();
        String password = TestConfig.password();
        formPage
                .open()
                .fillAccount(username, LAST_NAME, username + "@example.com", password, NICKNAME)
                .fillDetails(BIRTHDAY, AGE, COUNTRY, LANGUAGES, BIO)
                .fillPreferences(CONTACT, EXPERIENCE, COLOR)
                .acceptTerms();
        assertTrue(formPage.isPasswordConfirmed(password),
                "Введённый пароль должен совпадать с ожидаемым");
        SubmittedFormPage submittedPage = formPage.submit();
        assertEquals("Form Submitted", submittedPage.resultTitle(),
                "Форма должна быть отправлена");
        Map<String, String> data = submittedPage.submittedData();
        // assertAll собирает ВСЕ расхождения за один прогон — удобнее при отладке
        assertAll("Данные на странице после отправки формы",
                () -> assertEquals(username, data.get("first_name"), "First name должен совпадать с введённым"),
                () -> assertEquals(LAST_NAME, data.get("last_name"), "Last name должен совпадать с введённым"),
                () -> assertEquals(username + "@example.com", data.get("email"), "Email должен совпадать с введённым"),
                () -> assertEquals(BIRTHDAY, data.get("birthday"), "Birthday должен совпадать с введённым"),
                () -> assertEquals(CONTACT, data.get("contact"), "Contact me by должен совпадать с выбранным"),
                () -> assertEquals(EXPERIENCE, data.get("experience"), "Years of experience должен совпадать с установленным"),
                () -> assertEquals(COLOR, data.get("color"), "Favorite color должен совпадать с установленным"),
                () -> assertEquals("accepted", data.get("terms"), "Terms должны быть приняты"),
                () -> assertTrue(data.get("interests").contains("testing"), "Среди interests должен быть testing"),
                () -> assertTrue(data.get("password").matches("\\*+"),
                        "Пароль на странице должен быть замаскирован звёздочками"));
        log.info("Тест прошёл: форма заполнена, отправлена, данные корректно выведенына страницу");
    }
    @AfterEach
    void tearDown() {
        log.info("Закрываю браузер");
        if (driver != null) {
            driver.quit();
        }
    }
}
