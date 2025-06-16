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
class ReturnGuaranteePeriodTest {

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
        testUser = new CustomUser();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUser(testUser);
        testOrder.setStatus(Order.OrderStatus.DELIVERED);
    }

    /**
     * Test of een retour aanvraag binnen de 30 dagen garantie periode wordt geaccepteerd.
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in voor een order die 15 dagen oud is
     * - Het systeem accepteert de aanvraag omdat deze binnen de garantie periode valt
     * - De retour aanvraag wordt succesvol aangemaakt
     */
    @Test
    void initiateReturn_WithinGuaranteePeriod_Success() {
        // Arrange
        testOrder.setOrderDate(LocalDateTime.now().minusDays(15)); // Order is 15 dagen oud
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
        assertEquals(ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(), result.getReturnReason());
        verify(orderRepository).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag buiten de 30 dagen garantie periode wordt afgewezen.
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in voor een order die 31 dagen oud is
     * - Het systeem wijst de aanvraag af omdat deze buiten de garantie periode valt
     * - Er wordt een BAD_REQUEST status teruggegeven
     * - Er wordt geen retour aanvraag aangemaakt
     */
    @Test
    void initiateReturn_OutsideGuaranteePeriod_ReturnsBadRequest() {
        // Arrange
        testOrder.setOrderDate(LocalDateTime.now().minusDays(31)); // Order is 31 dagen oud
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(),
            "Additional info",
            null
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(orderRepository, never()).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag voor een order zonder orderdatum wordt afgewezen.
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in voor een order zonder orderdatum
     * - Het systeem wijst de aanvraag af omdat de garantie periode niet kan worden bepaald
     * - Er wordt een BAD_REQUEST status teruggegeven
     * - Er wordt geen retour aanvraag aangemaakt
     */
    @Test
    void initiateReturn_NoOrderDate_ReturnsBadRequest() {
        // Arrange
        testOrder.setOrderDate(null); // Order heeft geen orderdatum
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(),
            "Additional info",
            null
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(orderRepository, never()).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag voor een order met een toekomstige orderdatum wordt afgewezen.
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in voor een order met een toekomstige orderdatum
     * - Het systeem wijst de aanvraag af omdat de orderdatum ongeldig is
     * - Er wordt een BAD_REQUEST status teruggegeven
     * - Er wordt geen retour aanvraag aangemaakt
     */
    @Test
    void initiateReturn_FutureOrderDate_ReturnsBadRequest() {
        // Arrange
        testOrder.setOrderDate(LocalDateTime.now().plusDays(1)); // Orderdatum in de toekomst
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(),
            "Additional info",
            null
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(orderRepository, never()).save(any(Order.class));
    }

    /**
     * Test of een retour aanvraag voor een order die al een retour aanvraag heeft wordt afgewezen.
     * 
     * Scenario:
     * - Een gebruiker dient een retour aanvraag in voor een order die al een PENDING retour heeft
     * - Het systeem wijst de aanvraag af omdat er al een retour aanvraag bestaat
     * - Er wordt een BAD_REQUEST status teruggegeven
     * - Er wordt geen nieuwe retour aanvraag aangemaakt
     */
    @Test
    void initiateReturn_AlreadyHasReturnRequest_ReturnsBadRequest() {
        // Arrange
        testOrder.setOrderDate(LocalDateTime.now().minusDays(15)); // Order is 15 dagen oud
        testOrder.setReturnStatus(Order.ReturnStatus.PENDING); // Order heeft al een retour aanvraag
        when(orderRepository.findById(testOrder.getId())).thenReturn(Optional.of(testOrder));

        // Act
        ResponseEntity<Order> response = orderService.initiateReturn(
            testOrder.getId(),
            ReturnReason.DAMAGED_ON_ARRIVAL.getDescription(),
            "Additional info",
            null
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatusCode().is4xxClientError());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(orderRepository, never()).save(any(Order.class));
    }
} 