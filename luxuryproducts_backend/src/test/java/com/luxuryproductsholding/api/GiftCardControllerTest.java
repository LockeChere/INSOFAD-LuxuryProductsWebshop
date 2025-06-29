package com.luxuryproductsholding.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import java.util.*;

import com.luxuryproductsholding.api.DAO.*;
import com.luxuryproductsholding.api.controllers.GiftCardController;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

public class GiftCardControllerTest {

    @Mock
    private GiftCardDAO giftCardDAO;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private GiftCardController giftCardController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testRedeemByCode_Success() {
        String code = "ABC123";

        GiftCard giftCard = new GiftCard();
        giftCard.setCode(code);
        giftCard.setUsed(false);

        List<GiftCard> allGiftCards = Collections.singletonList(giftCard);

        when(giftCardDAO.findAll()).thenReturn(allGiftCards);

        Map<String, String> payload = new HashMap<>();
        payload.put("code", code);

        ResponseEntity<GiftCard> response = giftCardController.redeemByCode(payload);

        assertEquals(OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(code, response.getBody().getCode());
        assertFalse(response.getBody().isUsed());
    }

    @Test
    public void testRedeemByCode_CodeMissingOrEmpty() {
        Map<String, String> payload = new HashMap<>();

        ResponseEntity<GiftCard> response = giftCardController.redeemByCode(payload);
        assertEquals(BAD_REQUEST, response.getStatusCode());

        payload.put("code", "   ");
        response = giftCardController.redeemByCode(payload);
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testRedeemByCode_CodeNotFoundOrUsed() {
        String code = "NOTEXIST";

        List<GiftCard> allGiftCards = Collections.emptyList();
        when(giftCardDAO.findAll()).thenReturn(allGiftCards);

        Map<String, String> payload = new HashMap<>();
        payload.put("code", code);

        ResponseEntity<GiftCard> response = giftCardController.redeemByCode(payload);
        assertEquals(BAD_REQUEST, response.getStatusCode());
    }
}
