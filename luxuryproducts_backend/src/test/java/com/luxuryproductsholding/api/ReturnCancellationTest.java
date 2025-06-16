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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReturnCancellationTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ReturnPhotoRepository returnPhotoRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private CustomUser testUser;

    @BeforeEach
    void setUp() {
        // Setup test user
        testUser = new CustomUser();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setRole("ROLE_USER");

        // Setup test order
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUser(testUser);
        testOrder.setOrderDate(LocalDateTime.now().minusDays(15)); // Order is 15 days old
        testOrder.setStatus(Order.OrderStatus.DELIVERED);
        testOrder.setReturnStatus(Order.ReturnStatus.PENDING);
        testOrder.setReturnReason(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription());
    }

    /**
     * Test of een gebruiker een retour aanvraag kan annuleren
     * 
     * Scenario:
     * - Een gebruiker heeft een PENDING retour aanvraag
     * - De gebruiker annuleert de retour aanvraag
     * - Het systeem verwijdert de retour status en reden
     * - De retour aanvraag wordt succesvol geannuleerd
     */
    @Test
    void cancelReturn_PendingReturn_Success() {
        // Arrange
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        ResponseEntity<Order> response = orderService.cancelReturn(testOrder.getId());

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        Order result = response.getBody();
        assertNotNull(result);
        assertNull(result.getReturnStatus());
        assertNull(result.getReturnReason());
        verify(orderRepository).save(any(Order.class));
    }

    /**
     * Test of een gebruiker een retour aanvraag niet kan annuleren als deze al is goedgekeurd
     * 
     * Scenario:
     * - Een gebruiker heeft een APPROVED retour aanvraag
     * - De gebruiker probeert de retour aanvraag te annuleren
     * - Het systeem wijst de annulering af
     * - De retour status blijft ongewijzigd
     */
    @Test
    void cancelReturn_ApprovedReturn_ReturnsBadRequest() {
        // Arrange
        testOrder.setReturnStatus(Order.ReturnStatus.APPROVED);
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));

        // Act
        ResponseEntity<Order> response = orderService.cancelReturn(testOrder.getId());

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(orderRepository, never()).save(any(Order.class));
    }
} 