package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.ProductDAO;
import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import com.luxuryproductsholding.api.services.VariantService;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    private ProductDAO productDAO;
    private VariantService variantService;

    public ProductController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = this.productDAO.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable long id) {
        return ResponseEntity.ok(productDAO.getProductById(id));
    }

    @GetMapping("/{id}/variants")
    public ResponseEntity<List<Variant>> getAllVariantsByProduct(@PathVariable long id) {
        List<Variant> variants = this.productDAO.getAllVariantsByProductId(id);
        return ResponseEntity.ok(variants);
    }

    @DeleteMapping("/{id}/variants/{variantId}")
    public ResponseEntity<String> deleteVariantById(@PathVariable long id, @PathVariable long variantId) {
        try {
            productDAO.deleteVariantById(id, variantId);
            return ResponseEntity.ok("Variant Deleted!");
        } catch (EntityNotFoundException exception) {
            return ResponseEntity.ok("Variant not found!");
        }
    }

    @PostMapping("/{id}/variants")
    public ResponseEntity<String> createVariant(@PathVariable long id, @RequestBody VariantDTO variantDTO) {
        this.productDAO.createVariant(id, variantDTO);
        return ResponseEntity.ok("Variant Created!");
    }

    @PutMapping("/{id}/variants")
    public ResponseEntity<String> updateProductVariants(@PathVariable long id, @RequestBody List<VariantDTO> variantDTOs) {
        productDAO.updateProductVariantsById(id, variantDTOs);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-category/{categoryName}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String categoryName) {
        if (categoryName.equalsIgnoreCase("alle")) {
            // Geef ALLE producten terug
            return ResponseEntity.ok(productDAO.getAllProducts());
        } else {
            // Filter op echte categorie
            List<Product> allProducts = productDAO.getAllProducts();
            List<Product> filtered = allProducts.stream()
                .filter(p -> p.getCategory() != null && p.getCategory().getName() != null && p.getCategory().getName().equalsIgnoreCase(categoryName))
                .toList();
            return ResponseEntity.ok(filtered);
        }
    }
}
