package ru.otus.page;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;

public class LoginPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Вход в систему']");
    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector(".alert");

    public LoginPage() {
        open(TestConfig.INSTANCE.loginUrl());
    }

    public WishListsPage login(String username, String password) {
        log.info("Авторизация пользователя '{}'", username);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/wishlists"));
        return new WishListsPage();
    }

    public LoginPage loginExpectingError(String username, String password) {
        log.info("Попытка авторизации с неверными данными: '{}'", username);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT));
        return this;
    }

    public String errorMessage() {
        return textOf(ERROR_ALERT);
    }

    public boolean isPageOpened() {
        return isVisible(PAGE_HEADING);
    }
}
