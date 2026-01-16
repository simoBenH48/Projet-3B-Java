package com.pos.model;

public class Product {
    private int id;
    private String barcode;
    private String name;
    private double price;
    private double purchasePrice;
    private int stock;
    private int categoryId;

    public Product(int id, String barcode, String name, double price, double purchasePrice, int stock, int categoryId) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;
        this.price = price;
        this.purchasePrice = purchasePrice;
        this.stock = stock;
        this.categoryId = categoryId;
    }

    public int getId() {
        return id;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public int getStock() {
        return stock;
    }

    public int getCategoryId() {
        return categoryId;
    }
}
