package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.CategoryRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.GiftCard;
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

    public AdminController(GiftCardDAO giftCardDAO, CategoryRepository categoryRepository) {
        this.giftCardDAO = giftCardDAO;
        this.categoryRepository = categoryRepository;
    }

    // Existing methods...

    @GetMapping("/gift-cards")
    public ResponseEntity<List<GiftCard>> getAllGiftCards() {
        return ResponseEntity.ok(giftCardDAO.findAll());
    }

    @PostMapping("/gift-cards")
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

            // Create gift card with generated code
            GiftCard giftCard = giftCardDAO.createGiftCard(value, category);
            return ResponseEntity.status(HttpStatus.CREATED).body(giftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating gift card: " + e.getMessage());
        }
    }

    @PutMapping("/gift-cards/{id}")
    public ResponseEntity<Object> updateGiftCard(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            // Check if gift card exists
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            GiftCard giftCard = giftCardOpt.get();

            // Update value if provided
            if (payload.containsKey("value") && payload.get("value") instanceof Number) {
                int value = ((Number) payload.get("value")).intValue();
                if (value <= 0) {
                    return ResponseEntity.badRequest().body("Value must be greater than 0");
                }
                giftCard.setValue(value);
            }

            // Update used status if provided
            if (payload.containsKey("used") && payload.get("used") instanceof Boolean) {
                giftCard.setUsed((Boolean) payload.get("used"));
            }

            // Update category if provided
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

            // Save updated gift card
            GiftCard updatedGiftCard = giftCardDAO.save(giftCard);
            return ResponseEntity.ok(updatedGiftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating gift card: " + e.getMessage());
        }
    }

    @DeleteMapping("/gift-cards/{id}")
    public ResponseEntity<Object> deleteGiftCard(@PathVariable Long id) {
        try {
            // Check if gift card exists
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            // Delete gift card
            giftCardDAO.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting gift card: " + e.getMessage());
        }
    }
}
