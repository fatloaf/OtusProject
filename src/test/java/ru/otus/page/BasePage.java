package ru.otus.page;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import ru.otus.config.TestConfig;
import ru.otus.driver.DriverManager;

/**
 * Базовый класс всех Page Object'ов.
 * <p>
 * Инкапсулирует общее поведение страниц: явные ожидания, поиск элементов,
 * прокрутку, переход по URL. Наследники описывают только элементы
 * и бизнес-действия своей страницы.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final TestConfig config = TestConfig.INSTANCE;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(config.timeoutSeconds()));
        PageFactory.initElements(driver, this);
    }

    /**
     * Открывает страницу по абсолютному URL.
     *
     * @param url адрес страницы
     */
    protected void open(String url) {
        log.info("Открытие страницы: {}", url);
        driver.get(url);
    }

    /**
     * Ожидает видимость элемента и возвращает его.
     *
     * @param locator локатор элемента
     * @return видимый элемент
     */
    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Ожидает, что элемент станет кликабельным, и возвращает его.
     *
     * @param locator локатор элемента
     * @return кликабельный элемент
     */
    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Возвращает все элементы, соответствующие локатору (без ожидания).
     *
     * @param locator локатор элементов
     * @return список найденных элементов (может быть пустым)
     */
    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    /**
     * Вводит текст в элемент, очищая его прежнее значение.
     *
     * @param locator локатор поля ввода
     * @param text    вводимый текст
     */
    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        log.debug("В поле '{}' введён текст", locator);
    }

    /**
     * Кликает по элементу после ожидания его кликабельности.
     *
     * @param locator локатор кнопки/ссылки
     */
    protected void click(By locator) {
        waitForClickable(locator).click();
        log.debug("Клик по элементу '{}'", locator);
    }

    /**
     * Прокручивает страницу до элемента (на случай элементов за пределами вьюпорта).
     *
     * @param element целевой элемент
     */
    protected void scrollTo(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    /**
     * Возвращает видимый текст элемента.
     *
     * @param locator локатор элемента
     * @return текст элемента
     */
    protected String textOf(By locator) {
        return waitForVisible(locator).getText();
    }

    /**
     * Проверяет, отображается ли элемент на странице.
     *
     * @param locator локатор элемента
     * @return true, если элемент виден
     */
    public boolean isVisible(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Возвращает экземпляр Actions для составных действий мыши и клавиатуры.
     *
     * @return Actions для текущего драйвера
     */
    protected Actions actions() {
        return new Actions(driver);
    }
}
