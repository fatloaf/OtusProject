package ru.otus.model;

/**
 * Модель списка желаний.
 * <p>
 * Неизменяемый объект (immutable): все поля задаются в конструкторе,
 * доступны только геттеры.
 */
public class WishList {

    /** Название списка (обязательно на форме). */
    private final String title;

    /** Описание списка (необязательно). */
    private final String description;

    /**
     * Создаёт список желаний.
     *
     * @param title       название списка
     * @param description описание списка
     */
    public WishList(String title, String description) {
        this.title = title;
        this.description = description;
    }

    /**
     * @return название списка
     */
    public String getTitle() {
        return title;
    }

    /**
     * @return описание списка
     */
    public String getDescription() {
        return description;
    }
}
