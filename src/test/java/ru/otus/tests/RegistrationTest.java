package ru.otus.tests;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.otus.page.LoginPage;
import ru.otus.page.RegisterPage;
import ru.otus.page.WishListsPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Регистрация")
class RegistrationTest extends BaseTest {

    @Test
    @DisplayName("Регистрация нового пользователя и вход под ним")
    void registerNewUserAndLogin() {
        String username = "auto_" + UUID.randomUUID().toString().substring(0, 8);
        String email = username + "@example.com";
        String password = "Test!Pass123";
        log.info("Тестовые данные регистрации: пользователь={}", username);

        LoginPage loginPage = new RegisterPage().register(username, email, password);

        assertTrue(loginPage.isPageOpened(), "После регистрации должен произойти переход на страницу входа");

        WishListsPage wishListsPage = loginPage.login(username, password);

        assertTrue(wishListsPage.isPageHeadingVisible(),
                "Новый пользователь должен попасть в «Мои списки желаний» после входа");
    }

    @Test
    @DisplayName("Регистрация с уже занятым именем — ошибка")
    void registerWithExistingUsernameShowsError() {
        RegisterPage registerPage = new RegisterPage();

        RegisterPage result = registerPage.registerExpectingError(
                config.username(), "occupied_" + UUID.randomUUID().toString().substring(0, 6) + "@example.com", "AnyPass123!");

        assertEquals("Не удалось зарегистрировать пользователя", result.errorMessage(),
                "Текст ошибки регистрации не совпал с ожидаемым");
    }
}
