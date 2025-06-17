package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.CategoryRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final GiftCardDAO giftCardDAO;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public AdminController(GiftCardDAO giftCardDAO, CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.giftCardDAO = giftCardDAO;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/giftcards")
    public ResponseEntity<List<GiftCard>> getAllGiftCards() {
        return ResponseEntity.ok(giftCardDAO.findAll());
    }

    @PostMapping("/giftcards")
    public ResponseEntity<Object> createGiftCard(@RequestBody Map<String, Object> payload) {
        try {
            // Validate required fields
            if (!payload.containsKey("value") || !(payload.get("value") instanceof Number)) {
                return ResponseEntity.badRequest().body("Value is required and must be a number");
            }

            int value = ((Number) payload.get("value")).intValue();
            if (value <= 0) {
                return ResponseEntity.badRequest().body("Value must be greater than 0");
            }

            // Get category if provided
            Category category = null;
            if (payload.containsKey("categoryId") && payload.get("categoryId") != null) {
                Long categoryId = ((Number) payload.get("categoryId")).longValue();
                Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
                if (categoryOpt.isPresent()) {
                    category = categoryOpt.get();
                } else {
                    return ResponseEntity.badRequest().body("Category not found");
                }
            }

            // make gc with a random generated code
            GiftCard giftCard = giftCardDAO.createGiftCard(value, category);
            return ResponseEntity.status(HttpStatus.CREATED).body(giftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating gift card: " + e.getMessage());
        }
    }

    @PutMapping("/giftcards/{id}")
    public ResponseEntity<Object> updateGiftCard(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            // gc already exists or not
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            GiftCard giftCard = giftCardOpt.get();

            // update value if provided
            if (payload.containsKey("value") && payload.get("value") instanceof Number) {
                int value = ((Number) payload.get("value")).intValue();
                if (value <= 0) {
                    return ResponseEntity.badRequest().body("Value must be greater than 0");
                }
                giftCard.setValue(value);
            }

            // update used status if provided
            if (payload.containsKey("used") && payload.get("used") instanceof Boolean) {
                giftCard.setUsed((Boolean) payload.get("used"));
            }

            // update category
            if (payload.containsKey("categoryId")) {
                if (payload.get("categoryId") == null) {
                    giftCard.setCategory(null);
                } else {
                    Long categoryId = ((Number) payload.get("categoryId")).longValue();
                    Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
                    if (categoryOpt.isPresent()) {
                        giftCard.setCategory(categoryOpt.get());
                    } else {
                        return ResponseEntity.badRequest().body("Category not found");
                    }
                }
            }

            // save gc
            GiftCard updatedGiftCard = giftCardDAO.save(giftCard);

            // Update corresponding product
            String productName = "Cadeaubon €" + giftCard.getValue();
            List<Product> products = productRepository.findByName(productName);

            if (!products.isEmpty()) {
                // Update existing product
                Product product = products.get(0);
                product.setPrice(giftCard.getValue());
                product.setCategory(giftCard.getCategory());
                productRepository.save(product);
            } else {
                // Create new product if it doesn't exist
                String productDescription = "Cadeaubon ter waarde van €" + giftCard.getValue();
                String imageUrl = "https://cdn-icons-png.flaticon.com/512/679/679720.png";

                Product giftCardProduct = new Product(
                    productName, 
                    productDescription, 
                    giftCard.getValue(), 
                    imageUrl, 
                    giftCard.getCategory()
                );

                productRepository.save(giftCardProduct);
            }

            return ResponseEntity.ok(updatedGiftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating gift card: " + e.getMessage());
        }
    }

    @DeleteMapping("/giftcards/{id}")
    public ResponseEntity<Object> deleteGiftCard(@PathVariable Long id) {
        try {
            // Check if gift card exists
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            // Get gift card value before deleting
            int giftCardValue = giftCardOpt.get().getValue();

            // Delete gift card
            giftCardDAO.deleteById(id);

            // Delete corresponding product
            String productName = "Cadeaubon €" + giftCardValue;
            List<Product> products = productRepository.findByName(productName);

            if (!products.isEmpty()) {
                productRepository.delete(products.get(0));
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting gift card: " + e.getMessage());
        }
    }
}
