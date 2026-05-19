package com.billing.model;

public class BillItem {
    private int id;
    private int billId;
    private String productName;
    private int quantity;
    private double price;
    private double taxPercent;
    private double discountPercent;
    private double total;

    public BillItem() {}

    public BillItem(String productName, int quantity, double price, double taxPercent, double discountPercent) {
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.taxPercent = taxPercent;
        this.discountPercent = discountPercent;
        calculateTotal();
    }

    public void calculateTotal() {
        double sub = quantity * price;
        double tax = sub * (taxPercent / 100);
        double disc = sub * (discountPercent / 100);
        this.total = sub + tax - disc;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; calculateTotal(); }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; calculateTotal(); }

    public double getTaxPercent() { return taxPercent; }
    public void setTaxPercent(double taxPercent) { this.taxPercent = taxPercent; calculateTotal(); }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; calculateTotal(); }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
