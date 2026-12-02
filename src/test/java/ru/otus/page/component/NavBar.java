package ru.otus.page.component;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.page.BasePage;

/**
 * Компонент «шапка сайта» (навигационная панель).
 * <p>
 * Состояние панели зависит от авторизации:
 * неавторизованному доступны ссылки «Войти» и «Регистрация»,
 * авторизованному — «Мои списки», «Пользователи» и кнопка «Выйти».
 */
public class NavBar extends BasePage {

    /** Локатор всех ссылок навигационной панели. */
    private static final By NAV_LINKS = By.cssSelector("nav a.nav-link");

    /** Ссылка выхода из аккаунта (оформлена как кнопка, но является <a>). */
    private static final By LOGOUT_BUTTON = By.xpath("//nav//a[normalize-space()='Выйти']");

    /**
     * Кликает по ссылке панели с указанным текстом.
     *
     * @param label видимый текст ссылки («Мои списки», «Войти» и т. д.)
     */
    public void openSection(String label) {
        By link = By.xpath("//nav//a[@class='nav-link' and normalize-space()='" + label + "']");
        click(link);
        log.info("Через меню открыта секция '{}'", label);
    }

    /**
     * Выполняет выход из аккаунта и дожидается возврата на страницу входа.
     */
    public void logout() {
        click(LOGOUT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/login"));
        log.info("Выход из аккаунта выполнен");
    }

    /**
     * Проверяет, что панель находится в состоянии «авторизован».
     *
     * @return true, если отображается кнопка «Выйти»
     */
    public boolean isLoggedIn() {
        return isVisible(LOGOUT_BUTTON);
    }
}
