package org.example.config;

import org.example.driver.BrowserName;

public final class TestConfig {
    private static final String BROWSER_RAW = System.getProperty("browser", "chrome");
    private static final String USERNAME = resolveCredential("username", "TEST_USERNAME", "testuser");
    private static final String PASSWORD = resolveCredential("password", "TEST_PASSWORD", "TestPassword123");
    private static final String BASE_URL = System.getProperty("base.url", "https://the-internet.herokuapp.com");
    private static final long TIMEOUT_SECONDS = Long.getLong("timeout.seconds", 15);
    private TestConfig() {
    }
    public static BrowserName browser() {
        return BrowserName.fromString(BROWSER_RAW);
    }
    public static String username() {
        return USERNAME;
    }
    public static String password() {
        return PASSWORD;
    }
    public static String baseUrl() {
        return BASE_URL;
    }
    public static long timeoutSeconds() {
        return TIMEOUT_SECONDS;
    }
    private static String resolveCredential(String sysProp, String envVar, String defaultValue) {
        String value = System.getProperty(sysProp);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        if (value == null || value.isBlank()) {
            value = defaultValue;
        }
        return value;
    }
}