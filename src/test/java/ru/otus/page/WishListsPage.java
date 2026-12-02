package ru.otus.page;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;
import ru.otus.model.WishList;
import ru.otus.page.component.NavBar;

public class WishListsPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Мои списки желаний']");
    private static final By CREATE_BUTTON = By.xpath("//button[normalize-space()='Создать новый список']");
    private static final By LIST_CARDS = By.cssSelector(".card");
    private static final By MODAL_TITLE = By.cssSelector(".modal .modal-title");
    private static final By MODAL_NAME_INPUT = By.cssSelector(".modal input[type='text']");
    private static final By MODAL_DESCRIPTION_TEXTAREA = By.cssSelector(".modal textarea");
    private static final By MODAL_SUBMIT_BUTTON = By.cssSelector(".modal button[type='submit']");

    public static WishListsPage openPage() {
        WishListsPage page = new WishListsPage();
        page.open(TestConfig.INSTANCE.wishlistsUrl());
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        return page;
    }

    public WishListsPage createWishList(WishList wishList) {
        log.info("Создание списка желаний '{}'", wishList.getTitle());
        openCreateModal();
        fillCreateModal(wishList.getTitle(), wishList.getDescription());
        submitCreateModal();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal")));
        waitWishListVisible(wishList.getTitle());
        return this;
    }

    public void openCreateModal() {
        click(CREATE_BUTTON);
        waitForVisible(MODAL_TITLE);
    }

    public void fillCreateModal(String title, String description) {
        type(MODAL_NAME_INPUT, title);
        if (description != null) {
            type(MODAL_DESCRIPTION_TEXTAREA, description);
        }
    }

    public void submitCreateModal() {
        click(MODAL_SUBMIT_BUTTON);
    }

    public WishListsPage deleteWishList(String title) {
        log.info("Удаление списка желаний '{}'", title);
        WebElement card = findCardByTitle(title)
                .orElseThrow(() -> new IllegalStateException("Карточка списка не найдена: " + title));
        WebElement deleteButton = card.findElement(By.xpath(".//button[normalize-space()='Удалить']"));
        clickElement(deleteButton);
        waitWishListGone(title);
        return this;
    }

    public WishListDetailPage openWishList(String title) {
        log.info("Открытие списка желаний '{}'", title);
        WebElement card = findCardByTitle(title)
                .orElseThrow(() -> new IllegalStateException("Карточка списка не найдена: " + title));
        WebElement viewButton = card.findElement(By.xpath(".//a/button[normalize-space()='Просмотр']"));
        clickElement(viewButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Добавить подарок']")));
        return new WishListDetailPage();
    }

    public boolean isPageHeadingVisible() {
        return isVisible(PAGE_HEADING);
    }

    public boolean isCreateModalVisible() {
        return isVisible(MODAL_TITLE);
    }

    public boolean isWishListVisible(String title) {
        return findCardByTitle(title).isPresent();
    }

    public Optional<String> wishListDescription(String title) {
        return findCardByTitle(title)
                .map(card -> card.findElement(By.cssSelector("p.card-text:not(:has(small))")).getText());
    }

    public int wishListGiftCount(String title) {
        return findCardByTitle(title)
                .flatMap(card -> card.findElements(By.cssSelector("small.text-muted")).stream().findFirst())
                .map(small -> Integer.parseInt(small.getText().replaceAll("\\D+", "")))
                .orElse(-1);
    }

    public NavBar navBar() {
        return new NavBar();
    }

    private void waitWishListVisible(String title) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + title + "']")));
    }

    private void waitWishListGone(String title) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + title + "']")));
    }

    private Optional<WebElement> findCardByTitle(String title) {
        List<WebElement> cards = findAll(LIST_CARDS);
        return cards.stream()
                .filter(card -> title.equals(cardTitle(card)))
                .findFirst();
    }

    private String cardTitle(WebElement card) {
        return card.findElement(By.cssSelector(".card-title")).getText().trim();
    }
}
