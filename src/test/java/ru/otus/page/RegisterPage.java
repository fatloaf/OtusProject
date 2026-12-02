package ru.otus.page;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;

/**
 * Page Object страницы регистрации нового пользователя ({@code /register}).
 * <p>
 * После успешной регистрации приложение перенаправляет на страницу входа.
 */
public class RegisterPage extends BasePage {

    /** Поле «Имя пользователя». */
    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");

    /** Поле «Email». */
    private static final By EMAIL_INPUT = By.cssSelector("form input[type='email']");

    /** Поле «Пароль». */
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");

    /** Кнопка «Зарегистрироваться». */
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");

    /** Блок с сообщением об ошибке (например, имя занято). */
    private static final By ERROR_ALERT = By.cssSelector(".alert");

    public RegisterPage() {
        open(TestConfig.INSTANCE.registerUrl());
    }

    /**
     * Заполняет форму регистрации и отправляет её.
     *
     * @param username имя пользователя
     * @param email    адрес электронной почты
     * @param password пароль
     * @return страница входа, на которую выполняется переход после регистрации
     */
    public LoginPage register(String username, String email, String password) {
        log.info("Регистрация пользователя '{}'", username);
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage();
    }

    /**
     * Пытается зарегистрировать пользователя с уже занятым именем.
     *
     * @param username занятое имя пользователя
     * @param email    адрес электронной почты
     * @param password пароль
     * @return эта же страница регистрации
     */
    public RegisterPage registerExpectingError(String username, String email, String password) {
        log.info("Попытка регистрации с занятым именем '{}'", username);
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT));
        return this;
    }

    /**
     * Возвращает текст сообщения об ошибке регистрации.
     *
     * @return текст ошибки
     */
    public String errorMessage() {
        return textOf(ERROR_ALERT);
    }
}
