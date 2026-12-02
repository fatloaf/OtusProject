package ru.otus.page;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import ru.otus.config.TestConfig;
import ru.otus.driver.DriverManager;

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

    protected void open(String url) {
        log.info("Открытие страницы: {}", url);
        driver.get(url);
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        log.debug("В поле '{}' введён текст", locator);
    }

    protected void click(By locator) {
        waitForClickable(locator).click();
        log.debug("Клик по элементу '{}'", locator);
    }

    protected void scrollTo(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "const r = arguments[0].getBoundingClientRect(); window.scrollBy(0, r.top - window.innerHeight / 2);",
                element);
    }

    protected void clickElement(WebElement element) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                scrollTo(element);
                element.click();
                return;
            } catch (ElementClickInterceptedException e) {
                log.debug("Клик перехвачен, попытка {}: {}", attempt, e.getMessage());
            }
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected String textOf(By locator) {
        return waitForVisible(locator).getText();
    }

    public boolean isVisible(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }
}
