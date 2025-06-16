package com.luxuryproductsholding.api.models;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Variant {

    @Id
    @GeneratedValue()
    private Long id;

    private String name;

    @ElementCollection
    private List<VariantOption> options;

    public Variant() {}

    public Variant(String name, List<VariantOption> options) {
        this.name = name;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<VariantOption> getOptions() {
        return options;
    }

    public void setOptions(List<VariantOption> options) {
        this.options = options;
    }
}
