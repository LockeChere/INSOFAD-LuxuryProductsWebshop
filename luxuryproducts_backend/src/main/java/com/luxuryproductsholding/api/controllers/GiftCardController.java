package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.*;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/giftcards")
public class GiftCardController {

    private GiftCardDAO giftCardDAO;
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private OrderRepository orderRepository;
    private UserService userService;

    public GiftCardController(GiftCardDAO giftCardDAO,
                              ProductRepository productRepository, CategoryRepository categoryRepository,
                              OrderRepository orderRepository, UserService userService) {
        this.giftCardDAO = giftCardDAO;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<GiftCard>> getAllGiftCards() {
        return ResponseEntity.ok(giftCardDAO.findAll());
    }

    @PostMapping("/redeem")
    public ResponseEntity<GiftCard> redeemByCode(@RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        if (code == null || code.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        //find unused gc with given code
        List<GiftCard> allGiftCards = giftCardDAO.findAll();
        Optional<GiftCard> giftCardOpt = allGiftCards.stream()
                .filter(card -> !card.isUsed() && card.getCode().equals(code))
                .findFirst();

        if (giftCardOpt.isPresent()) {
            GiftCard giftCard = giftCardOpt.get();
            // Don't mark as used here, it will be marked as used when the order is created
            return ResponseEntity.ok(giftCard);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/unreserve")
    public ResponseEntity<Void> unreserveGiftCard(@RequestBody Map<String, String> payload) {
        // This endpoint is called when a user removes a gift card from the cart
        // or abandons the checkout process
        // It doesn't need to do anything since we're not marking the gift card as used
        // when it's applied to the cart
        return ResponseEntity.ok().build();
    }

}
