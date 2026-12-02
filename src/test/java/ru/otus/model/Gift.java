package ru.otus.model;

/**
 * Модель подарка (желания) в составе списка желаний.
 * <p>
 * Неизменяемый объект (immutable): все поля задаются в конструкторе,
 * доступны только геттеры.
 * <p>
 * Ссылка на магазин заполняется всегда: у приложения дефект —
 * пустая строка storeUrl приводит к ошибке создания подарка (HTTP 403).
 */
public class Gift {

    /** Название подарка. */
    private final String name;

    /** Описание подарка. */
    private final String description;

    /** Ссылка на страницу товара в магазине. */
    private final String storeUrl;

    /** Цена в рублях. */
    private final int price;

    /**
     * Создаёт подарок.
     *
     * @param name        название подарка
     * @param description описание подарка
     * @param storeUrl    ссылка на товар в магазине
     * @param price       цена в рублях
     */
    public Gift(String name, String description, String storeUrl, int price) {
        this.name = name;
        this.description = description;
        this.storeUrl = storeUrl;
        this.price = price;
    }

    /**
     * @return название подарка
     */
    public String getName() {
        return name;
    }

    /**
     * @return описание подарка
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return ссылка на товар в магазине
     */
    public String getStoreUrl() {
        return storeUrl;
    }

    /**
     * @return цена в рублях
     */
    public int getPrice() {
        return price;
    }
}
