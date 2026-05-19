package com.billing.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Bill {
    private int id;
    private String receiptNo;
    private Customer customer;
    private Date date;
    private double subtotal;
    private double taxAmount;
    private double discountAmount;
    private double grandTotal;
    private List<BillItem> items;

    public Bill() {
        this.items = new ArrayList<>();
        this.date = new Date();
    }

    public void addItem(BillItem item) {
        this.items.add(item);
        calculateTotals();
    }
    
    public void removeItem(BillItem item) {
        this.items.remove(item);
        calculateTotals();
    }

    public void calculateTotals() {
        this.subtotal = 0;
        this.taxAmount = 0;
        this.discountAmount = 0;
        this.grandTotal = 0;

        for (BillItem item : items) {
            double itemSub = item.getQuantity() * item.getPrice();
            double itemTax = itemSub * (item.getTaxPercent() / 100);
            double itemDisc = itemSub * (item.getDiscountPercent() / 100);

            this.subtotal += itemSub;
            this.taxAmount += itemTax;
            this.discountAmount += itemDisc;
        }
        this.grandTotal = this.subtotal + this.taxAmount - this.discountAmount;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getGrandTotal() { return grandTotal; }
    public void setGrandTotal(double grandTotal) { this.grandTotal = grandTotal; }

    public List<BillItem> getItems() { return items; }
    public void setItems(List<BillItem> items) { this.items = items; calculateTotals(); }
}
