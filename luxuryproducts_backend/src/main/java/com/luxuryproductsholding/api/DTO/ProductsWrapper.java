package com.luxuryproductsholding.api.DTO;

import java.util.List;

public class ProductsWrapper {
    private List<ProductDTO> products;

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }
}
