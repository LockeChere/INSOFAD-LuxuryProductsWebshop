package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.DAO.OrderItemRepository;
import com.luxuryproductsholding.api.DAO.OrderRepository;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.DAO.ReturnPhotoRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.DAO.PromocodeRepository;
import com.luxuryproductsholding.api.DTO.OrderItemDTO;
import com.luxuryproductsholding.api.DTO.OrderRequest;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.models.ReturnReason;
import com.luxuryproductsholding.api.models.ReturnPhoto;
import com.luxuryproductsholding.api.models.Promocode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class OrderService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final GiftCardDAO giftCardRepository;
    private final ReturnPhotoRepository returnPhotoRepository;
    private final PromocodeRepository promocodeRepository;
    private final String uploadDir = "uploads/returns";

    public OrderService(UserRepository userRepository, OrderRepository orderRepository, OrderItemRepository orderItemRepository, ProductRepository productRepository, GiftCardDAO giftCardDAO, ReturnPhotoRepository returnPhotoRepository, PromocodeRepository promocodeRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.giftCardRepository = giftCardDAO;
        this.returnPhotoRepository = returnPhotoRepository;
        this.promocodeRepository = promocodeRepository;

        // Create upload directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }

    @Transactional
    public ResponseEntity<Order> createOrder(OrderRequest orderRequest) {
        Optional<CustomUser> userOpt = userRepository.findById(orderRequest.getUserId());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        CustomUser user = userOpt.get();
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(orderRequest.getShippingAddress());

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Bereken eerst de totale prijs van alle items
        // First check if all products have sufficient stock
        for (OrderItemDTO itemDTO : orderRequest.getOrderItems()) {
            Optional<Product> productOpt = productRepository.findById(itemDTO.getProductId());
            if (productOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }

            Product product = productOpt.get();
            if (product.getStock() < itemDTO.getQuantity()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null); // Product heeft niet genoeg voorraad
            }
        }

        // Then process the order and update stock
        for (OrderItemDTO itemDTO : orderRequest.getOrderItems()) {
            Optional<Product> productOpt = productRepository.findById(itemDTO.getProductId());
            Product product = productOpt.get();

            // Update stock
            product.setStock(product.getStock() - itemDTO.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(itemDTO.getProductId());
            orderItem.setProductName(itemDTO.getProductName());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(itemDTO.getPrice());

            // Verwerk cadeaubonnen als het product een cadeaubon is
            if (product.getCategory() != null && "Cadeaubonnen".equals(product.getCategory().getName())) {
                processGiftCardPurchase(itemDTO, orderItem, product);
            }

            orderItem.setOrder(order);
            orderItems.add(orderItem);

            totalPrice = totalPrice.add(BigDecimal.valueOf(itemDTO.getPrice())
                    .multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
        }

        // Pas cadeaubon korting toe als er een is
        if (orderRequest.getAppliedGiftCardCode() != null && !orderRequest.getAppliedGiftCardCode().trim().isEmpty()) {
            Optional<GiftCard> giftCard = giftCardRepository.findByCodeAndUsedFalse(
                    orderRequest.getAppliedGiftCardCode().trim());

            if (giftCard.isPresent()) {
                GiftCard usedCard = giftCard.get();
                BigDecimal giftCardValue = BigDecimal.valueOf(usedCard.getValue());

                // Store original prices for reference
                for (OrderItem item : orderItems) {
                    item.setOriginalPrice(item.getPrice());
                }

                System.out.println("Original total price: " + totalPrice);
                System.out.println("Gift card value: " + giftCardValue);

                // Apply gift card discount to total price
                totalPrice = totalPrice.subtract(giftCardValue);

                // Ensure total price is not negative
                totalPrice = totalPrice.max(BigDecimal.ZERO);

                System.out.println("New total price after applying gift card discount: " + totalPrice);
                usedCard.setUsed(true);
                giftCardRepository.save(usedCard);

                // Create a Promocode from the GiftCard and associate it with the order
                Promocode giftCardPromocode = new Promocode();
                giftCardPromocode.setCode(usedCard.getCode());
                giftCardPromocode.setDiscount(usedCard.getValue());
                giftCardPromocode.setType(Promocode.DiscountType.price);
                giftCardPromocode.setLimit(1);
                giftCardPromocode.setExpirationDate(LocalDate.now().plusYears(1));
                giftCardPromocode.setUsageCount(1);
                giftCardPromocode.setLastUsed(LocalDate.now());
                Promocode savedPromocode = promocodeRepository.save(giftCardPromocode);

                // Associate the Promocode with the order
                order.setPromocode(savedPromocode);
            }
        }

        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);
        orderItemRepository.saveAll(orderItems);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    // Helper methode voor cadeaubon aankopen
    private void processGiftCardPurchase(OrderItemDTO itemDTO, OrderItem orderItem, Product product) {
        for (int i = 0; i < itemDTO.getQuantity(); i++) {
            GiftCard newGiftCard = new GiftCard();
            newGiftCard.setValue((int) itemDTO.getPrice());
            newGiftCard.setCategory(product.getCategory());
            newGiftCard.setCode(UUID.randomUUID().toString());
            newGiftCard.setUsed(false);

            GiftCard savedGiftCard = giftCardRepository.save(newGiftCard);

            if (i == 0) {
                orderItem.setGiftCardCode(savedGiftCard.getCode());
            } else {
                String existingCodes = orderItem.getGiftCardCode();
                orderItem.setGiftCardCode(existingCodes + "," + savedGiftCard.getCode());
            }
        }
    }

    /**
     * Haalt alle bestellingen op van een specifieke gebruiker
     * Controleert of de ingelogde gebruiker toegang heeft tot deze bestellingen
     * @param id ID van de gebruiker
     * @return ResponseEntity met lijst van bestellingen of een foutmelding
     */
    public ResponseEntity<List<Order>> getOrdersByUserId(long id) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof UserDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String authenticatedEmail = ((UserDetails) principal).getUsername();
        Optional<CustomUser> userOpt = userRepository.findByEmail(authenticatedEmail);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        CustomUser authenticatedUser = userOpt.get();
        if (authenticatedUser.getId() != id) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        List<Order> orders = orderRepository.findByUserId(id);
        if (orders.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(orders);
    }

    /**
     * Haalt alle bestellingen op uit het systeem
     * Alleen toegankelijk voor admins
     * @return Lijst van alle bestellingen
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Zoekt een specifieke bestelling op basis van ID
     * @param id ID van de bestelling
     * @return Optional met de bestelling indien gevonden
     */
    public Optional<Order> getOrderById(long id) {
        return orderRepository.findById(id);
    }

    @Transactional
    public Optional<Order> updateOrderStatus(long id, String status) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return Optional.empty();
        }

        Order order = orderOpt.get();
        try {
            // Convert the string status to uppercase and then to enum
            String upperStatus = status.toUpperCase();
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(upperStatus);
            // Update the order status
            order.setStatus(newStatus);
            // Save and return the updated order
            Order savedOrder = orderRepository.save(order);
            return Optional.of(savedOrder);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Annuleert een bestelling
     * Kan alleen als de bestelling nog in PENDING status staat
     * Herstelt de voorraad van de producten
     * @param id ID van de bestelling
     * @return Optional met de geannuleerde bestelling
     */
    @Transactional
    public Optional<Order> cancelOrder(long id) {
        return orderRepository.findById(id)
                .map(order -> {
                    // Check if the order status is PENDING by comparing enum values
                    if (!Order.OrderStatus.PENDING.equals(order.getStatus())) {
                        throw new IllegalStateException("Only pending orders can be cancelled");
                    }

                    // Restore stock for each product in the order
                    for (OrderItem item : order.getOrderItems()) {
                        Optional<Product> productOpt = productRepository.findById(item.getProductId());
                        if (productOpt.isPresent()) {
                            Product product = productOpt.get();
                            product.setStock(product.getStock() + item.getQuantity());
                            productRepository.save(product);
                        }
                    }

                    order.setStatus(Order.OrderStatus.CANCELLED);
                    return orderRepository.save(order);
                });
    }

    /**
     * Controleert of een bestelling in aanmerking komt voor retour
     * Een bestelling is alleen retourneerbaar binnen 30 dagen na aankoop
     * @param order De bestelling die gecontroleerd moet worden
     * @return true als de bestelling binnen 30 dagen is geplaatst, anders false
     */
    public boolean isOrderEligibleForReturn(Order order) {
        if (order == null || order.getOrderDate() == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDaysAgo = now.minusDays(30);

        // Nieuw: orderdatum mag niet in de toekomst liggen
        if (order.getOrderDate().isAfter(now)) {
            return false;
        }

        return order.getOrderDate().isAfter(thirtyDaysAgo);
    }

    /**
     * Start een retourproces voor een bestelling
     * Controleert eerst of de bestelling retourneerbaar is en verwerkt dan de retour aanvraag
     * @param orderId ID van de bestelling
     * @param reason Reden voor de retour
     * @param additionalInfo Extra informatie over de retour
     * @param photo Optionele foto van de schade/defect
     * @return ResponseEntity met de bijgewerkte bestelling of een foutmelding
     */
    @Transactional
    public ResponseEntity<Order> initiateReturn(long orderId, String reason, String additionalInfo, MultipartFile photo) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Order order = orderOpt.get();

        // Nieuw: check of er al een PENDING retouraanvraag is
        if (order.getReturnStatus() != null && order.getReturnStatus() == Order.ReturnStatus.PENDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        if (!isOrderEligibleForReturn(order)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }

        // Validate return reason
        try {
            ReturnReason returnReason = ReturnReason.fromString(reason);
            if (returnReason == null) {
                throw new IllegalArgumentException("Invalid return reason");
            }
            validateReturnReason(reason);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }

        // Handle photo upload if present
        if (photo != null && !photo.isEmpty()) {
            try {
                String fileName = UUID.randomUUID().toString() + "_" + photo.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);
                System.out.println("[RETURNS] Saving return photo to: " + filePath.toAbsolutePath());
                Files.copy(photo.getInputStream(), filePath);
                System.out.println("[RETURNS] Photo saved: " + filePath.toAbsolutePath());

                ReturnPhoto returnPhoto = new ReturnPhoto(order, filePath.toString(), fileName);
                returnPhotoRepository.save(returnPhoto);

                if (order.getReturnPhotos() == null) {
                    order.setReturnPhotos(new ArrayList<>());
                }
                order.getReturnPhotos().add(returnPhoto);
            } catch (IOException e) {
                System.err.println("[RETURNS] Error saving return photo: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        // Set return status and reason
        order.setReturnStatus(Order.ReturnStatus.PENDING);
        // Sla altijd de enum naam op als return reason
        ReturnReason returnReason = ReturnReason.fromString(reason);
        order.setReturnReason(returnReason != null ? returnReason.name() : reason);
        orderRepository.save(order);

        return ResponseEntity.ok(order);
    }

    /**
     * Valideert de retourreden
     * @param reason De retourreden om te valideren
     * @throws IllegalArgumentException als de reden ongeldig is
     */
    private void validateReturnReason(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Return reason is required");
        }

        // Check if it's a valid predefined reason (either enum value or description)
        if (!ReturnReason.isValidPredefinedReason(reason)) {
            throw new IllegalArgumentException("Invalid return reason");
        }
    }

    @Transactional
    public ResponseEntity<Order> processReturn(long orderId, boolean approve) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Order order = orderOpt.get();

        // Validate return reason
        validateReturnReason(order.getReturnReason());

        // Update return status based on approval
        order.setReturnStatus(approve ? Order.ReturnStatus.APPROVED : Order.ReturnStatus.REJECTED);

        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }

    /**
     * Annuleert een retour aanvraag
     * Een retour aanvraag kan alleen worden geannuleerd als deze in PENDING status staat
     * @param orderId ID van de bestelling
     * @return ResponseEntity met de bijgewerkte bestelling of een foutmelding
     */
    @Transactional
    public ResponseEntity<Order> cancelReturn(long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Order order = orderOpt.get();

        // Controleer of de order een retour status heeft
        if (order.getReturnStatus() == null) {
            return ResponseEntity.badRequest().build();
        }

        // Controleer of de retour status PENDING is
        if (order.getReturnStatus() != Order.ReturnStatus.PENDING) {
            return ResponseEntity.badRequest().build();
        }

        // Verwijder de retour status en reden
        order.setReturnStatus(null);
        order.setReturnReason(null);

        // Verwijder eventuele retour foto's
        if (order.getReturnPhotos() != null) {
            for (ReturnPhoto photo : order.getReturnPhotos()) {
                returnPhotoRepository.delete(photo);
            }
            order.getReturnPhotos().clear();
        }

        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }
}
