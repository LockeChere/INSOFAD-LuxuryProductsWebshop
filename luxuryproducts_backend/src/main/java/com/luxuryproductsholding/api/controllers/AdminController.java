package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.CategoryRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.admin.AdminLogin;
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

    @GetMapping("/login-info")
    public ResponseEntity<AdminLoginInfo> getAdminLoginInfo() {
        AdminLoginInfo info = new AdminLoginInfo(
            AdminLogin.getAdminEmail(),
            AdminLogin.getAdminPassword(),
            AdminLogin.getAdminInfo()
        );
        return ResponseEntity.ok(info);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboard() {
        return ResponseEntity.ok("Welcome to the Admin Dashboard!");
    }

    // Gift Card Management Endpoints
    @GetMapping("/giftcards")
    public ResponseEntity<List<GiftCard>> getAllGiftCards() {
        return ResponseEntity.ok(giftCardDAO.findAll());
    }

    @PostMapping("/giftcards")
    public ResponseEntity<GiftCard> createGiftCard(@RequestBody Map<String, Object> payload) {
        try {
            Integer value = (Integer) payload.get("value");
            Integer categoryId = payload.get("categoryId") != null ? (Integer) payload.get("categoryId") : null;

            if (value == null || value <= 0) {
                return ResponseEntity.badRequest().build();
            }

            Category category = null;
            if (categoryId != null) {
                Optional<Category> categoryOpt = categoryRepository.findById(categoryId.longValue());
                if (categoryOpt.isPresent()) {
                    category = categoryOpt.get();
                } else {
                    return ResponseEntity.badRequest().build();
                }
            }

            GiftCard createdGiftCard = giftCardDAO.createGiftCard(value, category);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdGiftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/giftcards/{id}")
    public ResponseEntity<GiftCard> getGiftCardById(@PathVariable Long id) {
        Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
        return giftCardOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/giftcards/{id}")
    public ResponseEntity<GiftCard> updateGiftCard(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            GiftCard giftCard = giftCardOpt.get();

            if (payload.containsKey("value")) {
                Integer value = (Integer) payload.get("value");
                if (value != null && value > 0) {
                    giftCard.setValue(value);
                }
            }

            if (payload.containsKey("used")) {
                Boolean used = (Boolean) payload.get("used");
                if (used != null) {
                    giftCard.setUsed(used);
                }
            }

            if (payload.containsKey("categoryId")) {
                Integer categoryId = (Integer) payload.get("categoryId");
                if (categoryId != null) {
                    Optional<Category> categoryOpt = categoryRepository.findById(categoryId.longValue());
                    if (categoryOpt.isPresent()) {
                        giftCard.setCategory(categoryOpt.get());
                    }
                } else {
                    giftCard.setCategory(null);
                }
            }

            GiftCard updatedGiftCard = giftCardDAO.save(giftCard);
            return ResponseEntity.ok(updatedGiftCard);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/giftcards/{id}")
    public ResponseEntity<Void> deleteGiftCard(@PathVariable Long id) {
        try {
            Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
            if (giftCardOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            giftCardDAO.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private static class AdminLoginInfo {
        private final String email;
        private final String password;
        private final String privileges;

        public AdminLoginInfo(String email, String password, String privileges) {
            this.email = email;
            this.password = password;
            this.privileges = privileges;
        }

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }

        public String getPrivileges() {
            return privileges;
        }
    }
}
