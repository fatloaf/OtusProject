package ru.otus.driver;

/**
 * Поддерживаемые браузеры для кроссбраузерного тестирования.
 * <p>
 * Значение выбирается свойством {@code browser} в config.properties
 * или системным свойством {@code -Dbrowser=firefox}.
 */
public enum BrowserType {
    /** Google Chrome. */
    CHROME,
    /** Mozilla Firefox. */
    FIREFOX,
    /** Microsoft Edge. */
    EDGE;

    /**
     * Преобразует строковое имя браузера в элемент перечисления.
     *
     * @param name имя браузера (регистр не важен)
     * @return тип браузера
     * @throws IllegalArgumentException если браузер не поддерживается
     */
    public static BrowserType fromString(String name) {
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (NullPointerException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый браузер: " + name
                    + ". Доступны: chrome, firefox, edge", e);
        }
    }
}
