package com.luxuryproductsholding.api.DTO;

import com.luxuryproductsholding.api.models.Promocode;

import java.time.LocalDate;

public class PromocodeDTO {
    private String code;
    private LocalDate expirationDate;
    private int limit;
    private Promocode.DiscountType type;
    private int discount;

    // Constructor
    public PromocodeDTO(String code, LocalDate expirationDate, int limit, Promocode.DiscountType type, int discount) {
        this.code = code;
        this.expirationDate = expirationDate;
        this.limit = limit;
        this.type = type;
        this.discount = discount;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public Promocode.DiscountType getType() {
        return type;
    }

    public void setType(Promocode.DiscountType type) {
        this.type = type;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }
}
