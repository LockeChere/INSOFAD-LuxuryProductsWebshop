package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.DAO.ProductDAO;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.VariantRepository;
import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.controllers.ProductController;
import com.luxuryproductsholding.api.controllers.VariantController;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import com.luxuryproductsholding.api.services.VariantService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

public class VariantControllersTest {
    @Mock
    private ProductDAO productDAO;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateVariant_Success() {
        Variant variant1 = new Variant("SKU-001",
                "Brown",
                "Test",
                300.00,
                "EUR",
                50);

        Product product = new Product();
        product.setId(1L);
        product.setName("Leather Gloves");
        product.setDescription("Premium leather gloves for winter.");
        product.setPrice(199.99);
        product.setStock(15);
        product.setVariants(Arrays.asList(variant1));

        List<Variant> mockVariants = Arrays.asList(
                new Variant("GLV-BRO-S", "Brown", null, 297.66, "EUR", 38),
                new Variant("GLV-BRO-M", "Brown", null, 297.66, "EUR", 36),
                new Variant("GLV-BRO-L", "Brown", null, 297.66, "EUR", 38),
                new Variant("GLV-BLA-S", "Black", null, 297.66, "EUR", 20),
                new Variant("GLV-BLA-M", "Black", null, 297.66, "EUR", 26),
                new Variant("GLV-BLA-L", "Black", null, 297.66, "EUR", 36)
        );
        when(productDAO.getAllVariantsByProductId(1)).thenReturn(mockVariants);

        VariantDTO variantDTO = new VariantDTO("SKU-002",
                "Black",
                "Large",
                300.00,
                "EUR",
                20,
                "Test");

        ResponseEntity<String> response = productController.createVariant(1, variantDTO);

        assertEquals(OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    public void testDeleteVariant_Success() {
        Variant variant1 = new Variant("SKU-001",
                "Brown",
                "Test",
                300.00,
                "EUR",
                50);

        Product product = new Product();
        product.setId(1L);
        product.setName("Leather Gloves");
        product.setDescription("Premium leather gloves for winter.");
        product.setPrice(199.99);
        product.setStock(15);
        product.setVariants(Arrays.asList(variant1));

        ResponseEntity<String> response = productController.deleteVariantById(1, 1);

        assertEquals(OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    public void testCreateVariant_FailedProductNotFound() {
        VariantDTO variantDTO = new VariantDTO("SKU-002",
                "Black",
                "Large",
                300.00,
                "EUR",
                20,
                "Test");

        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"))
                .when(productDAO).createVariant(1000, variantDTO);

        try {
            ResponseEntity<String> response = productController.createVariant(1000, variantDTO);
            fail("Expected ResponseStatusException");
        } catch (ResponseStatusException exception) {
            assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }
    }

    @Test
    public void testDeleteVariant_FailedVariantNotFound() {
        Product product = new Product();
        product.setId(1L);

        doThrow(new EntityNotFoundException("Variant not found"))
                .when(productDAO).deleteVariantById(1L, 1000L);

        ResponseEntity<String> response = productController.deleteVariantById(1, 1000);

        assertEquals(OK, response.getStatusCode());
        assertEquals("Variant not found!", response.getBody());
    }

    @Test
    public void testDeleteVariant_FailedProductNotFound() {
        doThrow(new EntityNotFoundException("Variant not found"))
                .when(productDAO).deleteVariantById(1000L, 1L);

        ResponseEntity<String> response = productController.deleteVariantById(1000, 1);

        assertEquals(OK, response.getStatusCode());
        assertEquals("Variant not found!", response.getBody());
    }
}
