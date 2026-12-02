package ru.otus.driver;

public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE;

    public static BrowserType fromString(String name) {
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (NullPointerException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый браузер: " + name + ". Доступны: chrome, firefox, edge", e);
        }
    }
}
