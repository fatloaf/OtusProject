package ru.otus.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.otus.page.LoginPage;
import ru.otus.page.WishListsPage;
import ru.otus.page.component.NavBar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты авторизации в приложении WishList.
 * <p>
 * Проверяется критичная функциональность №1 — вход в систему.
 */
@DisplayName("Авторизация")
class LoginTest extends BaseTest {

    /**
     * Успешная авторизация зарегистрированного пользователя
     * перенаправляет на страницу «Мои списки желаний».
     */
    @Test
    @DisplayName("Успешный вход зарегистрированного пользователя")
    void successfulLogin() {
        LoginPage loginPage = new LoginPage();

        WishListsPage wishListsPage = loginPage.login(config.username(), config.password());

        assertTrue(wishListsPage.isPageHeadingVisible(),
                "Не отобразился заголовок «Мои списки желаний»");
        assertTrue(wishListsPage.navBar().isLoggedIn(), "В шапке не появилась кнопка «Выйти»");
    }

    /**
     * Вход с неверным паролем невозможен: приложение показывает ошибку
     * и не перенаправляет пользователя в личный кабинет.
     */
    @Test
    @DisplayName("Вход с неверным паролем — ошибка")
    void loginWithWrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage();

        LoginPage result = loginPage.loginExpectingError(config.username(), "wrong_password_123");

        assertTrue(result.isPageOpened(), "Пользователь должен остаться на странице входа");
        assertEquals("Неверное имя пользователя или пароль", result.errorMessage(),
                "Текст ошибки авторизации не совпал с ожидаемым");
    }
}
