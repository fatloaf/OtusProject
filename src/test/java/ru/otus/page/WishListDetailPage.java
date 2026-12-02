package ru.otus.page;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.model.Gift;

/**
 * Page Object страницы отдельного списка желаний ({@code /wishlists/{id}}).
 * <p>
 * Содержит подарки списка, модальное окно добавления подарка
 * и кнопки управления самим списком.
 */
public class WishListDetailPage extends BasePage {

    /** Кнопка открытия модального окна добавления подарка. */
    private static final By ADD_GIFT_BUTTON = By.xpath("//button[normalize-space()='Добавить подарок']");

    /** Кнопка удаления всего списка. */
    private static final By DELETE_LIST_BUTTON = By.xpath("//button[normalize-space()='Удалить список']");

    /** Карточки подарков. */
    private static final By GIFT_CARDS = By.cssSelector(".card");

    /** Поле «Название» в модальном окне добавления подарка. */
    private static final By MODAL_NAME_INPUT = By.cssSelector(".modal input[type='text']");

    /** Поле «Описание» в модальном окне добавления подарка. */
    private static final By MODAL_DESCRIPTION_TEXTAREA = By.cssSelector(".modal textarea");

    /** Поле «Ссылка на магазин» в модальном окне добавления подарка. */
    private static final By MODAL_STORE_URL_INPUT = By.cssSelector(".modal input[type='url']");

    /** Поле «Цена» в модальном окне добавления подарка. */
    private static final By MODAL_PRICE_INPUT = By.cssSelector(".modal input[type='number']");

    /** Кнопка «Добавить» в модальном окне. */
    private static final By MODAL_SUBMIT_BUTTON = By.cssSelector(".modal button[type='submit']");

    /** Заголовок модального окна добавления подарка. */
    private static final By MODAL_TITLE = By.cssSelector(".modal .modal-title");

    /** Признак зарезервированного подарка на карточке. */
    private static final String RESERVED_MARK = "Подарок зарезервирован";

    /**
     * Возвращает название списка (заголовок страницы).
     *
     * @return текст заголовка списка
     */
    public String listTitle() {
        return textOf(By.xpath("//*[contains(@class,'h4') or self::h1 or self::h2][normalize-space(text())][1]"));
    }

    /**
     * Добавляет подарок через модальное окно.
     * <p>
     * Ссылка на магазин заполняется всегда: при пустой строке storeUrl
     * сервер возвращает 403 (дефект валидации API приложения).
     *
     * @param gift данные подарка
     * @return эта же страница с обновлённым перечнем подарков
     */
    public WishListDetailPage addGift(Gift gift) {
        log.info("Добавление подарка '{}' в список", gift.getName());
        click(ADD_GIFT_BUTTON);
        waitForVisible(MODAL_TITLE);
        type(MODAL_NAME_INPUT, gift.getName());
        type(MODAL_DESCRIPTION_TEXTAREA, gift.getDescription());
        type(MODAL_STORE_URL_INPUT, gift.getStoreUrl());
        type(MODAL_PRICE_INPUT, String.valueOf(gift.getPrice()));
        click(MODAL_SUBMIT_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL_TITLE));
        waitGiftVisible(gift.getName());
        return this;
    }

    /**
     * Резервирует подарок с указанным названием.
     *
     * @param giftName название подарка
     * @return эта же страница
     */
    public WishListDetailPage reserveGift(String giftName) {
        log.info("Резервирование подарка '{}'", giftName);
        findGiftCardByName(giftName)
                .orElseThrow(() -> new IllegalStateException("Карточка подарка не найдена: " + giftName))
                .findElement(By.xpath(".//button[normalize-space()='Зарезервировать']"))
                .click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.xpath("//*[contains(@class,'card')]"), RESERVED_MARK));
        return this;
    }

    /**
     * Снимает резерв с подарка с указанным названием.
     *
     * @param giftName название подарка
     * @return эта же страница
     */
    public WishListDetailPage unreserveGift(String giftName) {
        log.info("Снятие резерва с подарка '{}'", giftName);
        findGiftCardByName(giftName)
                .orElseThrow(() -> new IllegalStateException("Карточка подарка не найдена: " + giftName))
                .findElement(By.xpath(".//button[normalize-space()='Снять резерв']"))
                .click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card')][.//" + "small[normalize-space()='" + RESERVED_MARK + "']]")));
        return this;
    }

    /**
     * Проверяет, что подарок отображается на странице.
     *
     * @param giftName название подарка
     * @return true, если карточка подарка видна
     */
    public boolean isGiftVisible(String giftName) {
        return findGiftCardByName(giftName).isPresent();
    }

    /**
     * Возвращает цену подарка, отображаемую на карточке.
     *
     * @param giftName название подарка
     * @return цена, либо -1, если подарок не найден
     */
    public int giftPrice(String giftName) {
        return findGiftCardByName(giftName)
                .flatMap(card -> card.findElements(By.xpath(".//p[contains(text(),'Цена')]")).stream().findFirst())
                .map(p -> Integer.parseInt(p.getText().replaceAll("\\D+", "")))
                .orElse(-1);
    }

    /**
     * Проверяет, что подарок помечен как зарезервированный.
     *
     * @param giftName название подарка
     * @return true, если на карточке есть пометка о резерве
     */
    public boolean isGiftReserved(String giftName) {
        return findGiftCardByName(giftName)
                .map(card -> card.getText().contains(RESERVED_MARK))
                .orElse(false);
    }

    /**
     * Ожидает появления карточки подарка с указанным названием.
     *
     * @param giftName название подарка
     */
    private void waitGiftVisible(String giftName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + giftName + "']")));
    }

    /**
     * Ищет карточку подарка по названию.
     *
     * @param giftName название подарка
     * @return карточка подарка, если найдена
     */
    private Optional<WebElement> findGiftCardByName(String giftName) {
        List<WebElement> cards = findAll(GIFT_CARDS);
        return cards.stream()
                .filter(card -> giftName.equals(card.findElement(By.cssSelector(".card-title")).getText().trim()))
                .findFirst();
    }
}
