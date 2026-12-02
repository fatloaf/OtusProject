package ru.otus.tests;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.otus.model.WishList;
import ru.otus.page.LoginPage;
import ru.otus.page.WishListsPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Списки желаний")
class WishListTest extends BaseTest {

    @Test
    @DisplayName("Создание нового списка желаний")
    void createWishList() {
        WishList wishList = new WishList(
                "Список автотеста " + UUID.randomUUID().toString().substring(0, 8),
                "Список создан автоматическим тестом");

        WishListsPage wishListsPage = new LoginPage()
                .login(config.username(), config.password())
                .createWishList(wishList);

        assertTrue(wishListsPage.isWishListVisible(wishList.getTitle()),
                "Карточка созданного списка не найдена");
        assertEquals(wishList.getDescription(),
                wishListsPage.wishListDescription(wishList.getTitle()).orElse(""),
                "Описание списка на карточке не совпадает с введённым");
        assertEquals(0, wishListsPage.wishListGiftCount(wishList.getTitle()),
                "У нового списка должно отображаться 0 подарков");
    }

    @Test
    @DisplayName("Удаление списка желаний")
    void deleteWishList() {
        WishList wishList = new WishList(
                "Список на удаление " + UUID.randomUUID().toString().substring(0, 8),
                "Список будет удалён тестом");

        WishListsPage wishListsPage = new LoginPage()
                .login(config.username(), config.password())
                .createWishList(wishList);

        assertTrue(wishListsPage.isWishListVisible(wishList.getTitle()),
                "Подготовительный шаг: список должен быть создан");

        wishListsPage.deleteWishList(wishList.getTitle());

        assertFalse(wishListsPage.isWishListVisible(wishList.getTitle()),
                "После удаления карточка списка не должна отображаться");
    }

    @Test
    @DisplayName("Создание списка с пустым названием — форма не отправляется")
    void createWishListWithEmptyNameKeepsModalOpen() {
        WishListsPage wishListsPage = new LoginPage().login(config.username(), config.password());

        wishListsPage.openCreateModal();
        wishListsPage.submitCreateModal();

        assertTrue(wishListsPage.isCreateModalVisible(),
                "Модальное окно должно остаться открытым при пустом обязательном названии");
    }
}
