package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.DAO.OrderItemRepository;
import com.luxuryproductsholding.api.DAO.OrderRepository;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.DTO.OrderItemDTO;
import com.luxuryproductsholding.api.DTO.OrderRequest;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.GiftCard;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.RoundingMode;

@Service
public class OrderService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final GiftCardDAO giftCardRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository, OrderItemRepository orderItemRepository, ProductRepository productRepository, GiftCardDAO giftCardDAO) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.giftCardRepository = giftCardDAO;
    }

    public ResponseEntity<Order> createOrder(OrderRequest orderRequest) {
        Optional<CustomUser> user = userRepository.findById(orderRequest.getUserId());

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        Order order = new Order();
        order.setUser(user.get());
        order.setShippingAddress(orderRequest.getShippingAddress());

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Bereken eerst de totale prijs van alle items
        for (OrderItemDTO itemDTO : orderRequest.getOrderItems()) {
            Optional<Product> productOpt = productRepository.findById(itemDTO.getProductId());

            if (productOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }

            Product product = productOpt.get();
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
                BigDecimal discount = BigDecimal.valueOf(giftCard.get().getValue());
                
                // Bereken het kortingspercentage
                BigDecimal discountPercentage = discount.divide(totalPrice, 4, RoundingMode.HALF_UP);
                
                // Pas de korting toe op elk item
                for (OrderItem item : orderItems) {
                    BigDecimal originalPrice = BigDecimal.valueOf(item.getPrice());
                    BigDecimal discountedPrice = originalPrice.subtract(
                        originalPrice.multiply(discountPercentage)
                    );
                    item.setPrice(discountedPrice.doubleValue());
                    item.setOriginalPrice(originalPrice.doubleValue()); // Voeg deze regel toe als je de originele prijs wilt bewaren
                }

                totalPrice = totalPrice.subtract(discount);
                totalPrice = totalPrice.max(BigDecimal.ZERO);

                GiftCard usedCard = giftCard.get();
                usedCard.setUsed(true);
                giftCardRepository.save(usedCard);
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


    public ResponseEntity<List<Order>> getOrdersByUserId(long id) {

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof UserDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String authenticatedEmail = ((UserDetails) principal).getUsername();
        CustomUser authenticatedUser = userRepository.findByEmail(authenticatedEmail);

        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (authenticatedUser.getId() != id) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        List<Order> orders = orderRepository.findByUserId(id);

        if (orders.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } else {
            return ResponseEntity.ok(orders);
        }
    }

}