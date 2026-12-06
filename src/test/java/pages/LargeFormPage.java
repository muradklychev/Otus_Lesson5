package test.java.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import test.java.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class LargeFormPage {
    private static final Logger log = LogManager.getLogger(LargeFormPage.class);
    private static final String PAGE_PATH = "/large_form";
    private final WebDriver driver;
    private final WebDriverWait wait;
    @FindBy(id = "large-form")
    private WebElement form;
    @FindBy(id = "first-name")
    private WebElement firstName;
    @FindBy(id = "last-name")
    private WebElement lastName;
    @FindBy(name = "email")
    private WebElement email;
    @FindBy(name = "password")
    private WebElement password;
    @FindBy(name = "nickname")
    private WebElement nickname;
    @FindBy(id = "birthday")
    private WebElement birthday;
    @FindBy(name = "age")
    private WebElement age;
    @FindBy(id = "country")
    private WebElement country;
    @FindBy(name = "languages[]")
    private WebElement languages;
    @FindBy(id = "bio")
    private WebElement bio;
    @FindBy(css = "input.interest")
    private List<WebElement> interests;
    @FindBy(id = "terms")
    private WebElement terms;
    @FindBy(css = "input[type=radio][value=phone]")
    private WebElement contactPhone;
    @FindBy(id = "experience")
    private WebElement experience;
    @FindBy(name = "color")
    private WebElement color;
    @FindBy(id = "submit")
    private WebElement submit;
    public LargeFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.timeoutSeconds()));
        PageFactory.initElements(driver, this);
    }

    public LargeFormPage open() {
        String url = TestConfig.baseUrl() + PAGE_PATH;
        log.info("Открываю страницу {}", url);
        driver.get(url);
        wait.until(d -> form.isDisplayed());
        return this;
    }

    public LargeFormPage fillAccount(String user, String pass) {
        type(firstName, user, "First name");
        type(lastName, "Doe", "Last name");
        type(email, user + "@example.com", "Email");
        type(password, pass, "Password");
        type(nickname, "nickname1", "Nickname");
        return this;
    }

    public LargeFormPage fillDetails() {
        setValue(birthday, "1990-01-01", "Birthday");
        type(age, "30", "Age");
        selectValue(country, "us", "Country");
        Select languagesSelect = new Select(languages);
        languagesSelect.selectByVisibleText("English");
        languagesSelect.selectByVisibleText("German");
        log.info("Выбрал Languages: English, German");
        type(bio, "Автотест заполняет большую форму", "About you");
        return this;
    }

    public LargeFormPage fillPreferences() {
        contactPhone.click();
        log.info("Выбрал Contact me by: Phone");
        setValue(experience, "10", "Years of experience");
        setValue(color, "#00ff00", "Favorite color");
        interests.forEach(cb -> {
            if (!cb.isSelected()) {
                cb.click();
            }
        });
        log.info("Отметил все чекбоксы interests ({} шт.)", interests.size());
        return this;
    }

    public LargeFormPage acceptTerms() {
        terms.click();
        log.info("Отметил чекбокс 'I accept the terms'");
        return this;
    }

    public boolean isPasswordConfirmed(String expectedPassword) {
        String actual = password.getAttribute("value");
        boolean confirmed = expectedPassword.equals(actual);
        log.info("Проверка пароля: введённый пароль совпадает с ожидаемым — {}", confirmed);
        return confirmed;
    }

    public test.java.pages.SubmittedFormPage submit() {wait.until(d -> submit.isEnabled());
        submit.click();
        log.info("Нажал кнопку Submit");
        return new test.java.pages.SubmittedFormPage(driver);
    }    private void type(WebElement element, String value, String label) {
        element.sendKeys(value);
        log.info("Заполнил поле {}: {}", label, "password".equalsIgnoreCase(label) ? "******" : value);
    }    private void selectValue(WebElement element, String value, String label) {
        new Select(element).selectByValue(value);
        log.info("Выбрал {}: {}", label, value);
    }    private void setValue(WebElement element, String value, String label) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                element, value);
        log.info("Установил {}: {}", label, value);
    }
}