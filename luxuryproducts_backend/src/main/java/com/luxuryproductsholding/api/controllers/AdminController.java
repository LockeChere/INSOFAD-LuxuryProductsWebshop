package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DTO.OrderStatusUpdateDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.services.OrderService;
import com.luxuryproductsholding.api.services.ProductService;
import com.luxuryproductsholding.api.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller voor het afhandelen van admin-gerelateerde HTTP verzoeken
 * Bevat endpoints voor het beheren van bestellingen en retouren
 * Alleen toegankelijk voor gebruikers met admin rechten
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;

    public AdminController(UserService userService, ProductService productService, OrderService orderService) {
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
    }

    // User Management Endpoints
    @GetMapping("/users")
    public ResponseEntity<List<CustomUser>> getAllUsers() {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        List<CustomUser> users = userService.getAllUsers();
        return ResponseEntity.<List<CustomUser>>ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<CustomUser> getUserDetails(@PathVariable long id) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return userService.getUserById(id)
                .map(ResponseEntity::<CustomUser>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<CustomUser> updateUserRole(@PathVariable long id, @RequestBody String role) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return userService.updateUserRole(id, role)
                .map(ResponseEntity::<CustomUser>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<CustomUser> deleteUser(@PathVariable long id) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        if (authenticatedUser.getId() == id) {
            return ResponseEntity.status(400).body(null);
        }

        return userService.deleteUser(id)
                .map(ResponseEntity::<CustomUser>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Product Management Endpoints
    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return productService.createProduct(product)
                .map(ResponseEntity::<Product>ok)
                .orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable long id, @RequestBody Product product) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return productService.updateProduct(id, product)
                .map(ResponseEntity::<Product>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Product> deleteProduct(@PathVariable long id) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return productService.deleteProduct(id)
                .map(ResponseEntity::<Product>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Order Management Endpoints
    /**
     * Haalt alle bestellingen op uit het systeem
     * Alleen toegankelijk voor admins
     * @return ResponseEntity met lijst van alle bestellingen
     */
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.<List<Order>>ok(orders);
    }

    /**
     * Haalt alle bestellingen op met een retour status
     * Alleen toegankelijk voor admins
     * @return ResponseEntity met lijst van bestellingen met retour status
     */
    @GetMapping("/returns")
    public ResponseEntity<List<Order>> getReturnOrders() {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        List<Order> returnOrders = orderService.getAllOrders().stream()
            .filter(order -> order.getReturnStatus() != null)
            .toList();
        return ResponseEntity.ok(returnOrders);
    }

    /**
     * Werkt de status van een retour aanvraag bij
     * Alleen toegankelijk voor admins
     * @param orderId ID van de bestelling
     * @param approve true voor goedkeuren, false voor afwijzen
     * @return ResponseEntity met de bijgewerkte bestelling
     */
    @PutMapping("/returns/{orderId}/status")
    public ResponseEntity<Order> updateReturnStatus(
            @PathVariable long orderId,
            @RequestParam boolean approve) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return orderService.processReturn(orderId, approve);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderDetails(@PathVariable long id) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return orderService.getOrderById(id)
                .map(ResponseEntity::<Order>ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable long id, @RequestBody OrderStatusUpdateDTO statusUpdate) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }
        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }
        Optional<Order> updatedOrder = orderService.updateOrderStatus(id, statusUpdate.getStatus());
        if (updatedOrder.isPresent()) {
            Order order = updatedOrder.get();
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Order> cancelOrder(@PathVariable long id) {
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return orderService.cancelOrder(id)
                .map(ResponseEntity::<Order>ok)
                .orElse(ResponseEntity.notFound().build());
    }
} 