package test.java.driver;

import driver.BrowserName;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public final class WebDriverFactory {
    private static final Logger log = LogManager.getLogger(WebDriverFactory.class);
    private WebDriverFactory() {
    }
    public static WebDriver createNewDriver(String webDriverName) {
        return createNewDriver(webDriverName, null);
    }
    public static WebDriver createNewDriver(String webDriverName, Object options) {
        BrowserName browser = BrowserName.fromString(webDriverName);
        log.info("Создаю WebDriver для браузера '{}' (options: {})",
                browser, options == null ? "по умолчанию" : options.getClass().getSimpleName());
        return switch (browser) {
            case CHROME -> createChrome(asOptions(options, ChromeOptions.class));
            case FIREFOX -> createFirefox(asOptions(options, FirefoxOptions.class));
            case EDGE -> createEdge(asOptions(options, EdgeOptions.class));
        };
    }
    private static WebDriver createChrome(ChromeOptions options) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions effective = options != null ? options : defaultChromeOptions();
        return new ChromeDriver(effective);
    }
    private static WebDriver createFirefox(FirefoxOptions options) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions effective = options != null ? options : new FirefoxOptions();
        return new FirefoxDriver(effective);
    }
    private static WebDriver createEdge(EdgeOptions options) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions effective = options != null ? options : new EdgeOptions();
        return new EdgeDriver(effective);
    }
    private static ChromeOptions defaultChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        return options;
    }
    private static <T> T asOptions(Object options, Class<T> expectedType) {
        if (options == null) {
            return null;
        }
        if (expectedType.isInstance(options)) {
            return expectedType.cast(options);
        }
        throw new IllegalArgumentException(
                "Переданные options (" + options.getClass().getSimpleName()
                        + ") не совместимы с ожидаемым типом " + expectedType.getSimpleName());
    }
}