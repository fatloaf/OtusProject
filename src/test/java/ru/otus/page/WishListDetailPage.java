package ru.otus.page;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.model.Gift;

public class WishListDetailPage extends BasePage {

    private static final String RESERVED_MARK = "Подарок зарезервирован";
    private static final By ADD_GIFT_BUTTON = By.xpath("//button[normalize-space()='Добавить подарок']");
    private static final By GIFT_CARDS = By.cssSelector(".card");
    private static final By MODAL_TITLE = By.cssSelector(".modal .modal-title");
    private static final By MODAL_NAME_INPUT = By.cssSelector(".modal input[type='text']");
    private static final By MODAL_DESCRIPTION_TEXTAREA = By.cssSelector(".modal textarea");
    private static final By MODAL_STORE_URL_INPUT = By.cssSelector(".modal input[type='url']");
    private static final By MODAL_PRICE_INPUT = By.cssSelector(".modal input[type='number']");
    private static final By MODAL_SUBMIT_BUTTON = By.cssSelector(".modal button[type='submit']");

    public WishListDetailPage addGift(Gift gift) {
        log.info("Добавление подарка '{}' в список", gift.getName());
        openAddGiftModal();
        fillAddGiftModal(gift);
        submitAddGiftModal();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal")));
        waitGiftVisible(gift.getName());
        return this;
    }

    public void openAddGiftModal() {
        click(ADD_GIFT_BUTTON);
        waitForVisible(MODAL_TITLE);
    }

    public void fillAddGiftModal(Gift gift) {
        type(MODAL_NAME_INPUT, gift.getName());
        type(MODAL_DESCRIPTION_TEXTAREA, gift.getDescription());
        type(MODAL_STORE_URL_INPUT, gift.getStoreUrl());
        type(MODAL_PRICE_INPUT, String.valueOf(gift.getPrice()));
    }

    public void submitAddGiftModal() {
        click(MODAL_SUBMIT_BUTTON);
    }

    public WishListDetailPage reserveGift(String giftName) {
        log.info("Резервирование подарка '{}'", giftName);
        WebElement card = findGiftCardByName(giftName)
                .orElseThrow(() -> new IllegalStateException("Карточка подарка не найдена: " + giftName));
        WebElement reserveButton = card.findElement(By.xpath(".//button[normalize-space()='Зарезервировать']"));
        clickElement(reserveButton);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.xpath("//*[contains(@class,'card')]"), RESERVED_MARK));
        return this;
    }

    public WishListDetailPage unreserveGift(String giftName) {
        log.info("Снятие резерва с подарка '{}'", giftName);
        WebElement card = findGiftCardByName(giftName)
                .orElseThrow(() -> new IllegalStateException("Карточка подарка не найдена: " + giftName));
        WebElement unreserveButton = card.findElement(By.xpath(".//button[normalize-space()='Снять резерв']"));
        clickElement(unreserveButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card')][.//small[normalize-space()='" + RESERVED_MARK + "']]")));
        return this;
    }

    public boolean isGiftVisible(String giftName) {
        return findGiftCardByName(giftName).isPresent();
    }

    public int giftPrice(String giftName) {
        return findGiftCardByName(giftName)
                .flatMap(card -> card.findElements(By.xpath(".//p[contains(text(),'Цена')]")).stream().findFirst())
                .map(p -> Integer.parseInt(p.getText().replaceAll("\\D+", "")))
                .orElse(-1);
    }

    public boolean isGiftReserved(String giftName) {
        return findGiftCardByName(giftName)
                .map(card -> card.getText().contains(RESERVED_MARK))
                .orElse(false);
    }

    public boolean isAddGiftModalVisible() {
        return isVisible(MODAL_TITLE);
    }

    private void waitGiftVisible(String giftName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + giftName + "']")));
    }

    private Optional<WebElement> findGiftCardByName(String giftName) {
        List<WebElement> cards = findAll(GIFT_CARDS);
        return cards.stream()
                .filter(card -> giftName.equals(card.findElement(By.cssSelector(".card-title")).getText().trim()))
                .findFirst();
    }
}
