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
public class ReturnStatusTest {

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
    }

    /**
     * Test of een retour aanvraag succesvol wordt aangemaakt met PENDING status
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in
     * - Het systeem accepteert de aanvraag en zet de status op PENDING
     * - De retour status wordt correct opgeslagen
     */
    @Test
    void initiateReturn_SetsPendingStatus_Success() {
        // Arrange
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(),
            "Additional info",
            null
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        Order result = response.getBody();
        assertNotNull(result);
        assertEquals(Order.ReturnStatus.PENDING, result.getReturnStatus());
        verify(orderRepository).save(any(Order.class));
    }

    /**
     * Test of een admin een retour aanvraag kan goedkeuren
     * 
     * Scenario:
     * - Een admin keurt een retour aanvraag goed
     * - Het systeem zet de status op APPROVED
     * - De retour status wordt correct opgeslagen
     */
    @Test
    void processReturn_Approve_SetsApprovedStatus() {
        // Arrange
        testOrder.setReturnStatus(Order.ReturnStatus.PENDING);
        testOrder.setReturnReason(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription());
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
        verify(orderRepository).save(any(Order.class));
    }

    /**
     * Test of een admin een retour aanvraag kan afwijzen
     * 
     * Scenario:
     * - Een admin wijst een retour aanvraag af
     * - Het systeem zet de status op REJECTED
     * - De retour status wordt correct opgeslagen
     */
    @Test
    void processReturn_Reject_SetsRejectedStatus() {
        // Arrange
        testOrder.setReturnStatus(Order.ReturnStatus.PENDING);
        testOrder.setReturnReason(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription());
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        ResponseEntity<Order> response = orderService.processReturn(testOrder.getId(), false);

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        Order result = response.getBody();
        assertNotNull(result);
        assertEquals(Order.ReturnStatus.REJECTED, result.getReturnStatus());
        verify(orderRepository).save(any(Order.class));
    }
} 