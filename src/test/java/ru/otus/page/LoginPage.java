package ru.otus.page;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;

/**
 * Page Object страницы входа в систему ({@code /login}).
 */
public class LoginPage extends BasePage {

    /** Заголовок страницы. */
    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Вход в систему']");

    /** Поле «Имя пользователя». */
    private static final By USERNAME_INPUT = By.cssSelector("form input[type='text']");

    /** Поле «Пароль». */
    private static final By PASSWORD_INPUT = By.cssSelector("form input[type='password']");

    /** Кнопка «Войти». */
    private static final By SUBMIT_BUTTON = By.cssSelector("form button[type='submit']");

    /** Блок с сообщением об ошибке. */
    private static final By ERROR_ALERT = By.cssSelector(".alert");

    public LoginPage() {
        open(TestConfig.INSTANCE.loginUrl());
    }

    /**
     * Вводит логин и пароль и отправляет форму.
     * <p>
     * Успешная авторизация перенаправляет на страницу списков желаний.
     *
     * @param username имя пользователя
     * @param password пароль
     * @return страница списков желаний (вне зависимости от результата входа)
     */
    public WishListsPage login(String username, String password) {
        log.info("Авторизация пользователя '{}'", username);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/wishlists"));
        return new WishListsPage();
    }

    /**
     * Пытается авторизоваться с заведомо неверными данными.
     * <p>
     * Ожидается появление сообщения об ошибке и остаться на странице входа.
     *
     * @param username имя пользователя
     * @param password неверный пароль
     * @return эта же страница входа
     */
    public LoginPage loginExpectingError(String username, String password) {
        log.info("Попытка авторизации с неверными данными: '{}'", username);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT));
        return this;
    }

    /**
     * Возвращает текст сообщения об ошибке авторизации.
     *
     * @return текст ошибки
     */
    public String errorMessage() {
        return textOf(ERROR_ALERT);
    }

    /**
     * Проверяет, что открыта именно страница входа.
     *
     * @return true, если отображается заголовок «Вход в систему»
     */
    public boolean isPageOpened() {
        return isVisible(PAGE_HEADING);
    }
}
