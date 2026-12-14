package org.example.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log;
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.timeoutSeconds()));
        this.log = LogManager.getLogger(getClass());
        PageFactory.initElements(driver, this);
    }
    protected WebElement waitForVisible(By locator) {
        return wait.until(d -> {
            WebElement element = d.findElement(locator);
            return element.isDisplayed() ? element : null;
        });
    }
    protected void type(WebElement element, String value, String label) {
        element.sendKeys(value);
        log.info("Заполнил поле {}: {}", label, "password".equalsIgnoreCase(label) ? "******" : value);
    }
    protected void setValueByJs(WebElement element, String value, String label) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                element, value);
        log.info("Установил {}: {}", label, value);
    }
    protected void selectValue(WebElement element, String value, String label) {
        new Select(element).selectByValue(value);
        log.info("Выбрал {}: {}", label, value);
    }
    protected void selectMultipleByVisibleText(WebElement element, List<String> visibleTexts, String label) {
        Select select = new Select(element);
        visibleTexts.forEach(select::selectByVisibleText);
        log.info("Выбрал {}: {}", label, visibleTexts);
    }
    protected void checkAll(List<WebElement> checkboxes, String label) {
        checkboxes.forEach(cb -> {
            if (!cb.isSelected()) {
                cb.click();
            }
        });
        log.info("Отметил все чекбоксы {} ({} шт.)", label, checkboxes.size());
    }
}