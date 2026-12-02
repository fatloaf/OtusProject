package ru.otus.tests;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.otus.model.Gift;
import ru.otus.model.WishList;
import ru.otus.page.LoginPage;
import ru.otus.page.WishListDetailPage;
import ru.otus.page.WishListsPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Подарки в списке желаний")
class GiftTest extends BaseTest {

    private static final String STORE_URL = "https://shop.example.com/product/1";

    @Test
    @DisplayName("Добавление подарка в список")
    void addGiftToWishList() {
        WishList wishList = new WishList(
                "Список с подарком " + UUID.randomUUID().toString().substring(0, 8),
                "Подготовка данных теста");
        Gift gift = new Gift(
                "Наушники",
                "Беспроводные наушники с шумоподавлением",
                STORE_URL,
                5000);

        WishListsPage wishListsPage = new LoginPage().login(config.username(), config.password());
        WishListDetailPage detailPage = wishListsPage
                .createWishList(wishList)
                .openWishList(wishList.getTitle())
                .addGift(gift);

        assertTrue(detailPage.isGiftVisible(gift.getName()), "Карточка добавленного подарка не найдена");
        assertEquals(gift.getPrice(), detailPage.giftPrice(gift.getName()),
                "Цена подарка на карточке не совпадает с введённой");
    }

    @Test
    @DisplayName("Резервирование и снятие резерва подарка")
    void reserveAndUnreserveGift() {
        WishList wishList = new WishList(
                "Список с резервом " + UUID.randomUUID().toString().substring(0, 8),
                "Подготовка данных теста");
        Gift gift = new Gift(
                "Кофемолка",
                "Ручная кофемолка для теста резерва",
                STORE_URL,
                2500);

        WishListDetailPage detailPage = new LoginPage()
                .login(config.username(), config.password())
                .createWishList(wishList)
                .openWishList(wishList.getTitle())
                .addGift(gift)
                .reserveGift(gift.getName());

        assertTrue(detailPage.isGiftReserved(gift.getName()),
                "После резервирования должен появиться признак «Подарок зарезервирован»");

        detailPage.unreserveGift(gift.getName());

        assertFalse(detailPage.isGiftReserved(gift.getName()),
                "После снятия резерва признак «Подарок зарезервирован» должен исчезнуть");
    }

    @Test
    @DisplayName("Добавление подарка без обязательных полей — форма не отправляется")
    void addGiftWithEmptyFieldsKeepsModalOpen() {
        WishList wishList = new WishList(
                "Список с пустым подарком " + UUID.randomUUID().toString().substring(0, 8),
                "Подготовка данных теста");

        WishListDetailPage detailPage = new LoginPage()
                .login(config.username(), config.password())
                .createWishList(wishList)
                .openWishList(wishList.getTitle());

        detailPage.openAddGiftModal();
        detailPage.submitAddGiftModal();

        assertTrue(detailPage.isAddGiftModalVisible(),
                "Модальное окно должно остаться открытым при незаполненных обязательных полях");
    }
}
