package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.CategoryRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.admin.AdminLogin;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.services.OrderService;
import com.luxuryproductsholding.api.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;


@RestController
@RequestMapping("/admin")
public class AdminController {

    private final GiftCardDAO giftCardDAO;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final UserService userService;

    public AdminController(GiftCardDAO giftCardDAO, CategoryRepository categoryRepository, 
                         ProductRepository productRepository, UserRepository userRepository,
                         OrderService orderService, UserService userService) {
        this.giftCardDAO = giftCardDAO;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboard() {
        return ResponseEntity.ok("Welcome to the Admin Dashboard!");
    }

    @GetMapping("/debug")
    public ResponseEntity<Map<String, Object>> debugAuth() {
        org.springframework.security.core.Authentication auth = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put("authenticated", auth != null && auth.isAuthenticated());
        debugInfo.put("principal", auth != null ? auth.getPrincipal() : null);
        debugInfo.put("authorities", auth != null ? auth.getAuthorities() : null);
        debugInfo.put("name", auth != null ? auth.getName() : null);
        
        return ResponseEntity.ok(debugInfo);
    }

    // Purchased Gift Card Management Endpoints
    @GetMapping("/purchased-giftcards")
    public ResponseEntity<List<GiftCard>> getAllPurchasedGiftCards() {
        return ResponseEntity.ok(giftCardDAO.findAll());
    }

    @PostMapping("/purchased-giftcards")
    public ResponseEntity<GiftCard> createPurchasedGiftCard(@RequestBody Map<String, Object> payload) {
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

    @GetMapping("/purchased-giftcards/{id}")
    public ResponseEntity<GiftCard> getPurchasedGiftCardById(@PathVariable Long id) {
        Optional<GiftCard> giftCardOpt = giftCardDAO.findById(id);
        return giftCardOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/purchased-giftcards/{id}")
    public ResponseEntity<GiftCard> updatePurchasedGiftCard(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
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

    @DeleteMapping("/purchased-giftcards/{id}")
    public ResponseEntity<Void> deletePurchasedGiftCard(@PathVariable Long id) {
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

    // For backward compatibility
    @GetMapping("/giftcards")
    public ResponseEntity<List<GiftCard>> getAllGiftCardsLegacy() {
        return getAllPurchasedGiftCards();
    }

    @PostMapping("/giftcards")
    public ResponseEntity<GiftCard> createGiftCardLegacy(@RequestBody Map<String, Object> payload) {
        return createPurchasedGiftCard(payload);
    }

    @GetMapping("/giftcards/{id}")
    public ResponseEntity<GiftCard> getGiftCardByIdLegacy(@PathVariable Long id) {
        return getPurchasedGiftCardById(id);
    }

    @PutMapping("/giftcards/{id}")
    public ResponseEntity<GiftCard> updateGiftCardLegacy(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return updatePurchasedGiftCard(id, payload);
    }

    @DeleteMapping("/giftcards/{id}")
    public ResponseEntity<Void> deleteGiftCardLegacy(@PathVariable Long id) {
        return deletePurchasedGiftCard(id);
    }

    // Gift Card Product Management Endpoints
    @GetMapping("/giftcard-products")
    public ResponseEntity<List<Product>> getAllGiftCardProducts() {
        try {
            // Find products that are gift cards (name starts with "Cadeaubon")
            List<Product> giftCardProducts = productRepository.findAll().stream()
                    .filter(product -> product.getName().startsWith("Cadeaubon"))
                    .toList();
            return ResponseEntity.ok(giftCardProducts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/giftcard-products")
    public ResponseEntity<Product> createGiftCardProduct(@RequestBody Map<String, Object> payload) {
        try {
            // Extract values from payload
            Double value = Double.parseDouble(payload.get("value").toString());
            Integer categoryId = payload.get("categoryId") != null ? (Integer) payload.get("categoryId") : null;
            String imageUrl = payload.containsKey("imageUrl") ? (String) payload.get("imageUrl") : "https://cdn-icons-png.flaticon.com/512/679/679720.png";
            Integer stock = payload.containsKey("stock") ? Integer.parseInt(payload.get("stock").toString()) : 100;

            if (value == null || value <= 0) {
                return ResponseEntity.badRequest().build();
            }

            // Find category if provided
            Category category = null;
            if (categoryId != null) {
                Optional<Category> categoryOpt = categoryRepository.findById(categoryId.longValue());
                if (categoryOpt.isPresent()) {
                    category = categoryOpt.get();
                } else {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Create product for the gift card
            String productName = "Cadeaubon €" + value;
            String productDescription = "Cadeaubon ter waarde van €" + value;

            Product giftCardProduct = new Product(
                productName, 
                productDescription, 
                value, 
                imageUrl, 
                category,
                stock
            );

            Product savedProduct = productRepository.save(giftCardProduct);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/giftcard-products/{id}")
    public ResponseEntity<Product> getGiftCardProductById(@PathVariable Long id) {
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            if (productOpt.isEmpty() || !productOpt.get().getName().startsWith("Cadeaubon")) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(productOpt.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/giftcard-products/{id}")
    public ResponseEntity<Product> updateGiftCardProduct(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            if (productOpt.isEmpty() || !productOpt.get().getName().startsWith("Cadeaubon")) {
                return ResponseEntity.notFound().build();
            }

            Product product = productOpt.get();

            if (payload.containsKey("name")) {
                String name = (String) payload.get("name");
                if (name != null && !name.isEmpty()) {
                    product.setName(name);
                }
            }

            if (payload.containsKey("description")) {
                String description = (String) payload.get("description");
                if (description != null) {
                    product.setDescription(description);
                }
            }

            if (payload.containsKey("price")) {
                Double price = Double.parseDouble(payload.get("price").toString());
                if (price != null && price > 0) {
                    product.setPrice(price);
                }
            }

            if (payload.containsKey("imageUrl")) {
                String imageUrl = (String) payload.get("imageUrl");
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    product.setImageUrl(imageUrl);
                }
            }

            if (payload.containsKey("stock")) {
                Integer stock = Integer.parseInt(payload.get("stock").toString());
                if (stock != null && stock >= 0) {
                    product.setStock(stock);
                }
            }

            if (payload.containsKey("categoryId")) {
                Integer categoryId = (Integer) payload.get("categoryId");
                if (categoryId != null) {
                    Optional<Category> categoryOpt = categoryRepository.findById(categoryId.longValue());
                    if (categoryOpt.isPresent()) {
                        product.setCategory(categoryOpt.get());
                    }
                } else {
                    product.setCategory(null);
                }
            }

            Product updatedProduct = productRepository.save(product);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/giftcard-products/{id}")
    public ResponseEntity<Void> deleteGiftCardProduct(@PathVariable Long id) {
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            if (productOpt.isEmpty() || !productOpt.get().getName().startsWith("Cadeaubon")) {
                return ResponseEntity.notFound().build();
            }

            productRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin endpoints for orders
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Admin endpoints for users
    @GetMapping("/users")
    public ResponseEntity<List<CustomUser>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Admin endpoints for returns
    @GetMapping("/returns")
    public ResponseEntity<List<Order>> getReturnOrders() {
        List<Order> allOrders = orderService.getAllOrders();
        List<Order> returnOrders = allOrders.stream()
                .filter(order -> order.getReturnReason() != null)
                .toList();
        return ResponseEntity.ok(returnOrders);
    }

    @PutMapping("/returns/{orderId}/status")
    public ResponseEntity<Order> updateReturnStatus(
            @PathVariable long orderId,
            @RequestParam boolean approve) {
        try {
            if (approve) {
                return orderService.processReturn(orderId, true);
            } else {
                return orderService.processReturn(orderId, false);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin endpoints for specific order management
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable long orderId) {
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        return orderOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable long orderId,
            @RequestBody Map<String, String> statusUpdate) {
        String status = statusUpdate.get("status");
        if (status == null) {
            return ResponseEntity.badRequest().build();
        }
        
        Optional<Order> updatedOrder = orderService.updateOrderStatus(orderId, status);
        return updatedOrder.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<Void> cancelOrder(@PathVariable long orderId) {
        try {
            orderService.cancelOrder(orderId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin endpoints for user management
    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<CustomUser> updateUserRole(
            @PathVariable long userId,
            @RequestBody Map<String, String> roleUpdate) {
        String role = roleUpdate.get("role");
        if (role == null) {
            return ResponseEntity.badRequest().build();
        }
        
        Optional<CustomUser> updatedUser = userService.updateUserRole(userId, role);
        return updatedUser.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable long userId) {
        try {
            Optional<CustomUser> deletedUser = userService.deleteUser(userId);
            if (deletedUser.isPresent()) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
