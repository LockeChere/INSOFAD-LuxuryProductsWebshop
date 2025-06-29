package com.luxuryproductsholding.api.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ProductDTO {

    private String id;
    private String name;
    private String description;
    private double price;
    private String imageUrl;
    private int stock;

    @JsonProperty("category")
    private CategoryDTO category;

    @JsonProperty("variants")
    private List<VariantDTO> variants;

    @JsonProperty("image_urls")
    private List<String> imageUrls;

    @JsonProperty("one_size")
    private boolean oneSize;

    public ProductDTO() {}

    // Getters and setters for all fields:

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public CategoryDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryDTO category) {
        this.category = category;
    }

    public List<VariantDTO> getVariants() {
        return variants;
    }

    public void setVariants(List<VariantDTO> variants) {
        this.variants = variants;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public boolean isOneSize() {
        return oneSize;
    }

    public void setOneSize(boolean oneSize) {
        this.oneSize = oneSize;
    }
}
