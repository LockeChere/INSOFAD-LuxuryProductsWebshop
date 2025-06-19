package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DTO.OrderRequest;
import com.luxuryproductsholding.api.DTO.OrderStatusUpdateDTO;
import com.luxuryproductsholding.api.DTO.ReturnResponseDTO;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.services.OrderService;
import com.luxuryproductsholding.api.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

/**
 * Controller voor het afhandelen van alle order-gerelateerde HTTP verzoeken
 * Bevat endpoints voor het maken, ophalen en retourneren van bestellingen
 */
@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    /**
     * Maakt een nieuwe bestelling aan
     * @param orderRequest De bestelling gegevens inclusief items en afleveradres
     * @return ResponseEntity met de aangemaakte bestelling
     */
    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest orderRequest) {
        return orderService.createOrder(orderRequest);
    }

    /**
     * Haalt alle bestellingen op van een specifieke gebruiker
     * Controleert of de ingelogde gebruiker toegang heeft tot deze bestellingen
     * @param id ID van de gebruiker
     * @return ResponseEntity met lijst van bestellingen
     */
    @GetMapping("/{id}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable long id) {
        return orderService.getOrdersByUserId(id);
    }

    /**
     * Start een retourproces voor een bestelling
     * Controleert of de gebruiker bevoegd is om deze bestelling te retourneren
     * @param orderId ID van de bestelling
     * @param reason Reden voor de retour
     * @param additionalInfo Extra informatie over de retour
     * @param photo Optionele foto van de schade/defect
     * @return ResponseEntity met de retour status en een bericht
     */
    @PostMapping("/{orderId}/return")
    public ResponseEntity<ReturnResponseDTO> initiateReturn(
            @PathVariable long orderId,
            @RequestParam("reason") String reason,
            @RequestParam(value = "additionalInfo", required = false) String additionalInfo,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {
        
        // Controleer of de gebruiker is ingelogd
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).build();
        }

        // Controleer of de bestelling van de ingelogde gebruiker is
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty() || orderOpt.get().getUser().getId() != authenticatedUser.getId()) {
            return ResponseEntity.status(403).build();
        }

        // Verwerk de retour aanvraag
        ResponseEntity<Order> response = orderService.initiateReturn(orderId, reason, additionalInfo, photo);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Order order = response.getBody();
            ReturnResponseDTO returnResponse = new ReturnResponseDTO(
                order,
                "Return request submitted successfully. Your return request is now pending review."
            );
            return ResponseEntity.ok(returnResponse);
        } else {
            String errorMessage = "Failed to process return request";
            if (response.getStatusCode() == HttpStatus.BAD_REQUEST) {
                errorMessage = "Order is not eligible for return";
            }
            return ResponseEntity.status(response.getStatusCode())
                .body(new ReturnResponseDTO(orderOpt.get(), errorMessage));
        }
    }

    /**
     * Annuleert een retour aanvraag
     * Alleen de eigenaar van de bestelling kan de retour aanvraag annuleren
     * @param orderId ID van de bestelling
     * @return ResponseEntity met de bijgewerkte bestelling of een foutmelding
     */
    @DeleteMapping("/{orderId}/return")
    public ResponseEntity<Order> cancelReturn(@PathVariable long orderId) {
        // Controleer of de gebruiker is ingelogd
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).build();
        }

        // Controleer of de bestelling van de ingelogde gebruiker is
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (orderOpt.isEmpty() || orderOpt.get().getUser().getId() != authenticatedUser.getId()) {
            return ResponseEntity.status(403).build();
        }

        // Verwerk de annulering van de retour aanvraag
        return orderService.cancelReturn(orderId);
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable long orderId,
            @RequestBody OrderStatusUpdateDTO statusUpdate) {
        
        CustomUser authenticatedUser = userService.getAuthenticatedUser();
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(null);
        }

        if (!userService.isAdmin(authenticatedUser)) {
            return ResponseEntity.status(403).body(null);
        }

        return orderService.updateOrderStatus(orderId, statusUpdate.getStatus())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
