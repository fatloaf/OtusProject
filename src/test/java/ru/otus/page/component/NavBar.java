package ru.otus.page.component;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.page.BasePage;

public class NavBar extends BasePage {

    private static final By LOGOUT_LINK = By.xpath("//nav//a[normalize-space()='Выйти']");

    public void openSection(String label) {
        By link = By.xpath("//nav//a[@class='nav-link' and normalize-space()='" + label + "']");
        click(link);
        log.info("Через меню открыта секция '{}'", label);
    }

    public void logout() {
        click(LOGOUT_LINK);
        wait.until(ExpectedConditions.urlContains("/login"));
        log.info("Выход из аккаунта выполнен");
    }

    public boolean isLoggedIn() {
        return isVisible(LOGOUT_LINK);
    }
}
