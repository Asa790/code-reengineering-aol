package com.binus.legacystore;

public class Product {

    public int productId;
    public String name;
    public String description;

    public double price;
    public double weight;

    public ProductCategory category;
    public int stockQuantity;

    public String supplierName;
    public String supplierContact;
    public String supplierAddress;

    public boolean isAvailable;

    public boolean isFeatured;
    public double discountPercent;
    public String warehouseLocation;

    public String oldSkuCode;

    public Product() {
    }

    public Product(int id, String name, double price, ProductCategory category) {
        this.productId = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.isAvailable = true;
        this.stockQuantity = 100;
        this.weight = 1.0;
    }

    public Product(int id, String name, double price, int categoryCode) {
        this(id, name, price, ProductCategory.fromCode(categoryCode));
    }

    public Product(int id, String name, double price, ProductCategory category, double weight, int stock) {
        this.productId = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.weight = weight;
        this.stockQuantity = stock;
        this.isAvailable = true;
    }

    public Product(int id, String name, double price, int categoryCode, double weight, int stock) {
        this(id, name, price, ProductCategory.fromCode(categoryCode), weight, stock);
    }

    public String getCategoryLabel() {
        return category != null ? category.getLabel() : ProductCategory.OTHER.getLabel();
    }
}
