package org.example.driver;

public enum BrowserName {
    CHROME,
    FIREFOX,
    EDGE;
    public static BrowserName fromString(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Имя браузера не задано. Укажите параметр -Dbrowser=chrome|firefox|edge");
        }
        String normalized = name.trim().toLowerCase();
        for (BrowserName browser : values()) {
            if (browser.name().toLowerCase().equals(normalized)) {
                return browser;
            }
        }
        throw new IllegalArgumentException(
                "Неизвестный браузер: '" + name + "'. Поддерживаются: chrome, firefox, edge");
    }
}