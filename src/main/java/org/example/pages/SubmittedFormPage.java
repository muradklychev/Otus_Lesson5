package org.example.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubmittedFormPage {
    private static final Logger log = LogManager.getLogger(SubmittedFormPage.class);
    private static final By RESULT_TITLE = By.xpath("//h3[text()='Form Submitted']");
    private static final By DATA_TABLE = By.id("submitted-data");
    private static final By TABLE_ROW = By.cssSelector("#submitted-data tbody tr");
    private static final By TABLE_CELL = By.tagName("td");
    private final WebDriver driver;
    private final WebDriverWait wait;
    public SubmittedFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.timeoutSeconds()));
        PageFactory.initElements(driver, this);
    }
    public String resultTitle() {
        WebElement title = wait.until(d -> driver.findElement(RESULT_TITLE));
        log.info("Заголовок результата: {}", title.getText());
        return title.getText();
    }
    public Map<String, String> submittedData() {
        wait.until(d -> driver.findElement(DATA_TABLE).isDisplayed());
        wait.until(d -> !driver.findElements(TABLE_ROW).isEmpty());
        Map<String, String> data = new HashMap<>();
        for (WebElement row : driver.findElements(TABLE_ROW)) {
            List<WebElement> cells = row.findElements(TABLE_CELL);
            if (cells.size() == 2) {
                data.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
            }
        }
        log.info("Данные на странице после отправки: {}", data);
        return data;
    }
}