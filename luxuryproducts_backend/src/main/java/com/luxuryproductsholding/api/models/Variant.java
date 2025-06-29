package com.luxuryproductsholding.api.models;

import jakarta.persistence.*;

@Entity
public class Variant {

    @Id
    @GeneratedValue
    private Long id;

    private String sku;
    private String color;
    private String type;
    private double price;
    private String currency;
    private int stock;

    public Variant() {}

    public Variant(String sku, String color, String type, double price, String currency, int stock) {
        this.sku = sku;
        this.color = color;
        this.type = type;
        this.price = price;
        this.currency = currency;
        this.stock = stock;
    }

    public Variant(String sku, String color, String size, double price, String currency, int stock, String type) {
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getColor() {
        return color;
    }

    public double getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public int getStock() {
        return stock;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
