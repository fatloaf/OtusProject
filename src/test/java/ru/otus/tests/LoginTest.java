package ru.otus.tests;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.otus.page.LoginPage;
import ru.otus.page.WishListsPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Авторизация")
class LoginTest extends BaseTest {

    @Test
    @DisplayName("Успешный вход зарегистрированного пользователя")
    void successfulLogin() {
        LoginPage loginPage = new LoginPage();

        WishListsPage wishListsPage = loginPage.login(config.username(), config.password());

        assertTrue(wishListsPage.isPageHeadingVisible(),
                "Не отобразился заголовок «Мои списки желаний»");
        assertTrue(wishListsPage.navBar().isLoggedIn(), "В шапке не появилась кнопка «Выйти»");
    }

    @Test
    @DisplayName("Вход с неверным паролем — ошибка")
    void loginWithWrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage();

        LoginPage result = loginPage.loginExpectingError(config.username(), "wrong_password_123");

        assertTrue(result.isPageOpened(), "Пользователь должен остаться на странице входа");
        assertEquals("Неверное имя пользователя или пароль", result.errorMessage(),
                "Текст ошибки авторизации не совпал с ожидаемым");
    }

    @Test
    @DisplayName("Вход под несуществующим пользователем — ошибка")
    void loginWithNonExistentUserShowsError() {
        LoginPage loginPage = new LoginPage();

        LoginPage result = loginPage.loginExpectingError("no_such_user_" + UUID.randomUUID().toString().substring(0, 8), "whatever_123");

        assertTrue(result.isPageOpened(), "Пользователь должен остаться на странице входа");
        assertEquals("Неверное имя пользователя или пароль", result.errorMessage(),
                "Текст ошибки авторизации не совпал с ожидаемым");
    }
}
