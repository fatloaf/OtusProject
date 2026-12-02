package ru.otus.page;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;

public class RegisterPage extends BasePage {

    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");
    private static final By EMAIL_INPUT = By.cssSelector("form input[type='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector(".alert");

    public RegisterPage() {
        open(TestConfig.INSTANCE.registerUrl());
    }

    public LoginPage register(String username, String email, String password) {
        log.info("Регистрация пользователя '{}'", username);
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage();
    }

    public RegisterPage registerExpectingError(String username, String email, String password) {
        log.info("Попытка регистрации с занятым именем '{}'", username);
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT));
        return this;
    }

    public String errorMessage() {
        return textOf(ERROR_ALERT);
    }
}
