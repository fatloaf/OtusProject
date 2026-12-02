package ru.otus.driver;

import org.openqa.selenium.WebDriver;

/**
 * Менеджер драйверов на основе ThreadLocal.
 * <p>
 * Гарантирует, что каждый поток (параллельный запуск тестов) работает
 * со своим экземпляром WebDriver. Также предоставляет таймауты по умолчанию.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private static final WebDriverFactory FACTORY = new WebDriverFactory();

    private DriverManager() {
        // Утилитный класс — экземпляры не создаются.
    }

    /**
     * Возвращает WebDriver текущего потока; при первом обращении создаёт его.
     *
     * @return WebDriver текущего потока
     */
    public static WebDriver getDriver() {
        if (DRIVER.get() == null) {
            WebDriver driver = FACTORY.createDriver();
            DRIVER.set(driver);
        }
        return DRIVER.get();
    }

    /**
     * Закрывает браузер и освобождает ресурсы текущего потока.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
