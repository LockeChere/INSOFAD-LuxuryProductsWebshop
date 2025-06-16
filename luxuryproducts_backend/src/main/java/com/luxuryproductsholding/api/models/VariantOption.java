package com.luxuryproductsholding.api.models;

import jakarta.persistence.Embeddable;

@Embeddable
public class VariantOption {
    private String name;
    private double price;

    public VariantOption() {}

    public VariantOption(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
