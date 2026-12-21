package com.binus.legacystore;

public enum ProductCategory {
    ELECTRONICS(1, "Electronics"),
    BOOKS(2, "Books"),
    CLOTHING(3, "Clothing"),
    FOOD(4, "Food"),
    OTHER(5, "Other");

    private final int code;
    private final String label;

    ProductCategory(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static ProductCategory fromCode(int code) {
        for (ProductCategory category : values()) {
            if (category.code == code) {
                return category;
            }
        }
        return OTHER;
    }
}
