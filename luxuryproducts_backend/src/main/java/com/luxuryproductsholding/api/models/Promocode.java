package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Promocode {
    @Id
    @GeneratedValue
    private long id;
    private String code;
    private LocalDate expirationDate;

    @Column(name = "usage_image")
    private int limit;
    private DiscountType type;
    private int discount;
    private int usageCount = 0;
    private LocalDate lastUsed;

    @ElementCollection
    private List<String> usedBy = new ArrayList<>();

    @OneToMany(mappedBy = "promocode", cascade = CascadeType.MERGE)
    @JsonIgnore
    private Set<Order> orders = new HashSet<>();

    public enum DiscountType {
        percentage('%'), price('€');

        private final char symbol;

        DiscountType(char character) {
            this.symbol = character;
        }

        public char getSymbol() {
            return symbol;
        }
    }

    public Promocode() {
        // Default constructor for JPA
    }

    public Promocode(String code, LocalDate expirationDate, int limit, DiscountType type, int discount) {
        this.code = code;
        this.expirationDate = expirationDate;
        this.limit = limit;
        this.type = type;
        this.discount = discount;
        this.orders = new HashSet<>();
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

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

    public DiscountType getType() {
        return type;
    }

    public void setType(DiscountType type) {
        this.type = type;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }

    public LocalDate getLastUsed() {
        return lastUsed;
    }

    public void setLastUsed(LocalDate lastUsed) {
        this.lastUsed = lastUsed;
    }

    public List<String> getUsedBy() {
        return usedBy;
    }

    public void setUsedBy(List<String> usedBy) {
        this.usedBy = usedBy;
    }

    public Set<Order> getOrders() {
        return orders;
    }

    public void setOrders(Set<Order> orders) {
        this.orders = orders;
    }
}
