package com.example.catahome.Model;

public class TitleCategory {
    private String id;
    private String title;

    public TitleCategory() {}

    public TitleCategory(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
