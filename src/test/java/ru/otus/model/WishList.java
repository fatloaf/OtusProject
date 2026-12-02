package ru.otus.model;

public class WishList {

    private final String title;
    private final String description;

    public WishList(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
