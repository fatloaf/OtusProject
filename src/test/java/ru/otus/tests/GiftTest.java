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

/**
 * Тесты управления подарками внутри списка желаний.
 * <p>
 * Проверяется критичная функциональность №4 (добавление подарка)
 * и №5 (резервирование подарка).
 * <p>
 * Известный дефект приложения: если не заполнить «Ссылку на магазин»,
 * фронтенд отправляет пустую строку storeUrl и сервер отвечает 403 —
 * поэтому в тестах ссылка заполняется всегда.
 */
@DisplayName("Подарки в списке желаний")
class GiftTest extends BaseTest {

    private static final String STORE_URL = "https://shop.example.com/product/1";

    /**
     * Добавленный подарок отображается на странице списка
     * с корректными названием, описанием и ценой.
     */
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

    /**
     * Резервирование подарка отмечает его зарезервированным,
     * а снятие резерва возвращает подарок в исходное состояние.
     */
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
}
