package com.luxuryproductsholding.api.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxuryproductsholding.api.DTO.ProductDTO;

import java.io.InputStream;
import java.util.List;

public class JsonLoader {

    public static List<ProductDTO> loadProductsFromJson(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = JsonLoader.class.getResourceAsStream(path);
            return mapper.readValue(inputStream, new TypeReference<List<ProductDTO>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load products from JSON", e);
        }
    }
}
