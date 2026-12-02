package ru.otus.page;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import ru.otus.config.TestConfig;
import ru.otus.model.WishList;
import ru.otus.page.component.NavBar;

/**
 * Page Object страницы «Мои списки желаний» ({@code /wishlists}).
 * <p>
 * Страница содержит карточки списков и модальное окно
 * создания нового списка. Удаление списка выполняется
 * сразу по нажатию кнопки «Удалить» (без подтверждения).
 */
public class WishListsPage extends BasePage {

    /** Заголовок страницы. */
    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Мои списки желаний']");

    /** Кнопка открытия модального окна создания списка. */
    private static final By CREATE_BUTTON = By.xpath("//button[normalize-space()='Создать новый список']");

    /** Карточки списков желаний. */
    private static final By LIST_CARDS = By.cssSelector(".card");

    /** Заголовок внутри модального окна. */
    private static final By MODAL_TITLE = By.cssSelector(".modal .modal-title");

    /** Поле «Название» в модальном окне. */
    private static final By MODAL_NAME_INPUT = By.cssSelector(".modal input[type='text']");

    /** Поле «Описание» в модальном окне. */
    private static final By MODAL_DESCRIPTION_TEXTAREA = By.cssSelector(".modal textarea");

    /** Кнопка «Создать» в модальном окне. */
    private static final By MODAL_SUBMIT_BUTTON = By.cssSelector(".modal button[type='submit']");

    /** Кнопка «Отмена» в модальном окне. */
    private static final By MODAL_CANCEL_BUTTON = By.xpath("//button[normalize-space()='Отмена']");

    /**
     * Открывает страницу напрямую по URL.
     */
    public WishListsPage() {
        // Конструктор используется после перехода внутри приложения;
        // явный переход не выполняется, чтобы не ломать текущее состояние.
    }

    /**
     * Открывает страницу списков через прямую навигацию.
     *
     * @return готовая страница списков
     */
    public static WishListsPage openPage() {
        WishListsPage page = new WishListsPage();
        page.open(TestConfig.INSTANCE.wishlistsUrl());
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING));
        return page;
    }

    /**
     * Создаёт новый список желаний через модальное окно.
     *
     * @param wishList данные списка
     * @return эта же страница с обновлённым перечнем списков
     */
    public WishListsPage createWishList(WishList wishList) {
        log.info("Создание списка желаний '{}'", wishList.getTitle());
        click(CREATE_BUTTON);
        waitForVisible(MODAL_TITLE);
        type(MODAL_NAME_INPUT, wishList.getTitle());
        if (wishList.getDescription() != null) {
            type(MODAL_DESCRIPTION_TEXTAREA, wishList.getDescription());
        }
        click(MODAL_SUBMIT_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL_TITLE));
        waitWishListVisible(wishList.getTitle());
        return this;
    }

    /**
     * Удаляет список с указанным названием нажатием кнопки «Удалить» на карточке.
     *
     * @param title название списка
     * @return эта же страница
     */
    public WishListsPage deleteWishList(String title) {
        log.info("Удаление списка желаний '{}'", title);
        findCardByTitle(title).ifPresentOrElse(
                card -> card.findElement(By.xpath(".//button[normalize-space()='Удалить']")).click(),
                () -> { throw new IllegalStateException("Карточка списка не найдена: " + title); });
        waitWishListGone(title);
        return this;
    }

    /**
     * Открывает список по кнопке «Просмотр» на его карточке.
     *
     * @param title название списка
     * @return страница списка с подарками
     */
    public WishListDetailPage openWishList(String title) {
        log.info("Открытие списка желаний '{}'", title);
        findCardByTitle(title).ifPresentOrElse(
                card -> card.findElement(By.xpath(".//a/button[normalize-space()='Просмотр']")).click(),
                () -> { throw new IllegalStateException("Карточка списка не найдена: " + title); });
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Добавить подарок']")));
        return new WishListDetailPage();
    }

    /**
     * Проверяет, что страница списков открыта (виден заголовок).
     *
     * @return true, если заголовок «Мои списки желаний» отображается
     */
    public boolean isPageHeadingVisible() {
        return isVisible(PAGE_HEADING);
    }

    /**
     * Проверяет, что карточка списка с указанным названием отображается.
     *
     * @param title название списка
     * @return true, если карточка видна
     */
    public boolean isWishListVisible(String title) {
        return findCardByTitle(title).isPresent();
    }

    /**
     * Возвращает описание карточки списка (текст после названия).
     *
     * @param title название списка
     * @return текст описания, если карточка найдена
     */
    public Optional<String> wishListDescription(String title) {
        return findCardByTitle(title)
                .map(card -> card.findElement(By.cssSelector("p.card-text:not(:has(small))")).getText());
    }

    /**
     * Возвращает количество подарков, отображаемое на карточке списка.
     *
     * @param title название списка
     * @return число подарков, либо -1, если карточка не найдена
     */
    public int wishListGiftCount(String title) {
        return findCardByTitle(title)
                .flatMap(card -> card.findElements(By.cssSelector("small.text-muted")).stream().findFirst())
                .map(small -> Integer.parseInt(small.getText().replaceAll("\\D+", "")))
                .orElse(-1);
    }

    /**
     * Ожидает появления карточки списка с указанным названием.
     *
     * @param title название списка
     */
    private void waitWishListVisible(String title) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + title + "']")));
    }

    /**
     * Ожидает исчезновения карточки списка с указанным названием.
     *
     * @param title название списка
     */
    private void waitWishListGone(String title) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(@class,'card-title')][normalize-space()='" + title + "']")));
    }

    /**
     * Ищет карточку списка по названию.
     *
     * @param title название списка
     * @return карточка, если найдена
     */
    private Optional<WebElement> findCardByTitle(String title) {
        List<WebElement> cards = findAll(LIST_CARDS);
        return cards.stream()
                .filter(card -> title.equals(cardTitle(card)))
                .findFirst();
    }

    /**
     * Возвращает название списка из карточки.
     *
     * @param card элемент карточки
     * @return текст заголовка карточки
     */
    private String cardTitle(WebElement card) {
        return card.findElement(By.cssSelector(".card-title")).getText().trim();
    }

    /**
     * Возвращает компонент навигационной панели.
     *
     * @return NavBar
     */
    public NavBar navBar() {
        return new NavBar();
    }
}
