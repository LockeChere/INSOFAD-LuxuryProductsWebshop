package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.models.*;
import com.luxuryproductsholding.api.DAO.OrderRepository;
import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.ReturnPhotoRepository;
import com.luxuryproductsholding.api.services.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PredefinedReturnReasonTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ReturnPhotoRepository returnPhotoRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private CustomUser testUser;
    private CustomUser adminUser;

    @BeforeEach
    void setUp() {
        testUser = new CustomUser();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");

        adminUser = new CustomUser();
        adminUser.setId(2L);
        adminUser.setEmail("admin@example.com");
        adminUser.setRole("ADMIN");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUser(testUser);
        testOrder.setStatus(Order.OrderStatus.DELIVERED);
        testOrder.setOrderDate(java.time.LocalDateTime.now().minusDays(1)); // Order within return period
    }

    /**
     * Test of alle vooraf gedefinieerde retourredenen worden geaccepteerd.
     * Scenario:
     * - Voor elk vooraf gedefinieerd retourreden wordt een retour aanvraag ingediend
     * - Het systeem accepteert alle vooraf gedefinieerde redenen
     * - De retour aanvraag wordt succesvol aangemaakt
     */
    @Test
    void initiateReturn_AllPredefinedReasons_Success() {
        // Test all predefined reasons using enum name
        for (ReturnReason reason : ReturnReason.values()) {
            // Arrange: maak een nieuwe order voor elke reden
            Order freshOrder = new Order();
            freshOrder.setId(1L);
            freshOrder.setUser(testUser);
            freshOrder.setStatus(Order.OrderStatus.DELIVERED);
            freshOrder.setOrderDate(java.time.LocalDateTime.now().minusDays(1));
            when(orderRepository.findById(freshOrder.getId())).thenReturn(Optional.of(freshOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(freshOrder);

            // Act
            ResponseEntity<Order> response = orderService.initiateReturn(
                freshOrder.getId(),
                reason.name(),
                "Additional info",
                null
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                System.out.println("FAILED for reason: " + reason.name() + " - status: " + response.getStatusCode());
            }

            // Assert
            assertNotNull(response, "Response is null for reason: " + reason.name());
            assertTrue(response.getStatusCode().is2xxSuccessful(), "Status is not 2xx for reason: " + reason.name());
            Order result = response.getBody();
            assertNotNull(result, "Order is null for reason: " + reason.name());
            assertEquals(Order.ReturnStatus.PENDING, result.getReturnStatus(), "ReturnStatus is niet PENDING voor reason: " + reason.name());
            assertEquals(reason.name(), result.getReturnReason(), "ReturnReason mismatch voor reason: " + reason.name());
        }

        verify(orderRepository, atLeast(ReturnReason.values().length)).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag met een vooraf gedefinieerd reden en foto wordt geaccepteerd.
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in met een vooraf gedefinieerd reden en een foto
     * - Het systeem accepteert de aanvraag
     * - De foto wordt opgeslagen
     * - De retour aanvraag wordt succesvol aangemaakt
     */
    @Test
    void initiateReturn_PredefinedReasonWithPhoto_Success() {
        // Arrange
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        MockMultipartFile photo = new MockMultipartFile(
            "photo",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.name(),
            "Additional info",
            photo
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        Order result = response.getBody();
        assertNotNull(result);
        assertEquals(Order.ReturnStatus.PENDING, result.getReturnStatus());
        assertEquals(ReturnReason.DAMAGED_ON_ARRIVAL.name(), result.getReturnReason());
        verify(orderRepository).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag met een vooraf gedefinieerd reden wordt correct verwerkt door een admin.
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in met een vooraf gedefinieerd reden
     * - Een admin verwerkt de aanvraag
     * - Het systeem behoudt de exacte vooraf gedefinieerde reden
     * - De status wordt correct bijgewerkt
     */
    @Test
    void processReturn_PredefinedReason_Success() {
        // Arrange
        testOrder.setReturnReason(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription());
        testOrder.setReturnStatus(Order.ReturnStatus.PENDING);

        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        ResponseEntity<Order> response = orderService.processReturn(testOrder.getId(), true);

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        Order result = response.getBody();
        assertNotNull(result);
        assertEquals(Order.ReturnStatus.APPROVED, result.getReturnStatus());
        assertEquals(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(), result.getReturnReason());
        verify(orderRepository).save(any(Order.class));
    }
} 