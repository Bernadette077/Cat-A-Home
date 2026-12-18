package com.example.catahome.Model;

public class CategoryIdHolder {

    private static String categoryId;

    public static void setCategoryId(String id) {
        categoryId = id;
    }

    public static String getCategoryId() {
        return categoryId;
    }
}