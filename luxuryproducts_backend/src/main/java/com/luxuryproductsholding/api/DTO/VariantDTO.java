package com.luxuryproductsholding.api.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VariantDTO {
    private String sku;
    private String color;
    private String size;
    private double price;
    private String currency;
    private int stock;
    private String type;

    public VariantDTO() {}

    public VariantDTO(String sku, String color, String size, double price, String currency, int stock, String type) {
        this.sku = sku;
        this.color = color;
        this.size = size;
        this.price = price;
        this.currency = currency;
        this.stock = stock;
        this.type = type;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getType() {  // <-- Getter for type
        return type;
    }

    public void setType(String type) {  // <-- Setter for type
        this.type = type;
    }
}
