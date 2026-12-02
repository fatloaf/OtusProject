package ru.otus.model;

public class Gift {

    private final String name;
    private final String description;
    private final String storeUrl;
    private final int price;

    public Gift(String name, String description, String storeUrl, int price) {
        this.name = name;
        this.description = description;
        this.storeUrl = storeUrl;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getStoreUrl() {
        return storeUrl;
    }

    public int getPrice() {
        return price;
    }
}
