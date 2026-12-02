package ru.otus.driver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import io.github.bonigarcia.wdm.WebDriverManager;
import ru.otus.config.TestConfig;

/**
 * Фабрика WebDriver'ов.
 * <p>
 * Отвечает за создание локального или удалённого (Selenium Grid / Selenoid)
 * драйвера выбранного браузера. Управление локальными драйверами выполняет
 * <b>WebDriverManager</b>: он сам скачивает и настраивает драйвер под
 * установленную версию браузера.
 * <p>
 * Кроссбраузерность: браузер задаётся свойством {@code browser}
 * (chrome | firefox | edge), удалённый запуск — свойством {@code remote.url}.
 */
public final class WebDriverFactory {

    private static final Logger LOG = LogManager.getLogger(WebDriverFactory.class);

    private final TestConfig config = TestConfig.INSTANCE;

    /**
     * Создаёт настроенный WebDriver в соответствии с конфигурацией.
     *
     * @return готовый к работе WebDriver
     */
    public WebDriver createDriver() {
        BrowserType browser = BrowserType.fromString(config.browser());
        String remoteUrl = config.remoteUrl();

        if (remoteUrl != null && !remoteUrl.isBlank()) {
            LOG.info("Создание удалённого WebDriver: браузер={}, remote={}", browser, remoteUrl);
            return createRemoteDriver(browser, remoteUrl);
        }

        LOG.info("Создание локального WebDriver: браузер={}, headless={}", browser, config.headless());
        return createLocalDriver(browser);
    }

    /**
     * Создаёт локальный драйвер; WebDriverManager обеспечивает нужную версию драйвера.
     *
     * @param browser тип браузера
     * @return локальный WebDriver
     */
    private WebDriver createLocalDriver(BrowserType browser) {
        switch (browser) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(chromeOptions());
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (config.headless()) {
                    options.addArguments("-headless");
                }
                return new FirefoxDriver(options);
            }
            case EDGE -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                if (config.headless()) {
                    options.addArguments("--headless=new");
                }
                return new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Браузер не поддерживается: " + browser);
        }
    }

    /**
     * Создаёт RemoteWebDriver для запуска на Selenium Grid / Selenoid.
     *
     * @param browser  тип браузера
     * @param remoteUrl адрес удалённого сервера Selenium
     * @return RemoteWebDriver
     */
    private WebDriver createRemoteDriver(BrowserType browser, String remoteUrl) {
        MutableCapabilities capabilities = switch (browser) {
            case CHROME -> chromeOptions();
            case FIREFOX -> new FirefoxOptions();
            case EDGE -> new EdgeOptions();
        };
        try {
            RemoteWebDriver driver = new RemoteWebDriver(new URL(remoteUrl), capabilities);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.timeoutSeconds() * 2));
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Некорректный URL удалённого Selenium: " + remoteUrl, e);
        }
    }

    /**
     * Общие настройки Chrome.
     *
     * @return настроенные ChromeOptions
     */
    private ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }
}
