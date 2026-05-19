package com.billing.model;

public class Product {
    private int id;
    private String name;
    private double defaultPrice;
    private double defaultTaxPercent;

    public Product() {}

    public Product(int id, String name, double defaultPrice, double defaultTaxPercent) {
        this.id = id;
        this.name = name;
        this.defaultPrice = defaultPrice;
        this.defaultTaxPercent = defaultTaxPercent;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getDefaultPrice() { return defaultPrice; }
    public void setDefaultPrice(double defaultPrice) { this.defaultPrice = defaultPrice; }

    public double getDefaultTaxPercent() { return defaultTaxPercent; }
    public void setDefaultTaxPercent(double defaultTaxPercent) { this.defaultTaxPercent = defaultTaxPercent; }
}
