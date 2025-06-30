package com.luxuryproductsholding.api;

import java.util.Optional;

import com.luxuryproductsholding.api.DAO.PromocodeDAO;
import com.luxuryproductsholding.api.DAO.PromocodeRepository;
import com.luxuryproductsholding.api.DTO.PromocodeDTO;
import com.luxuryproductsholding.api.models.Promocode;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class TestPromocodeDAO {

    @Mock
    private PromocodeRepository promocodeRepository;

    @InjectMocks
    private PromocodeDAO promocodeDAO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void should_ReturnAllPromocodes_When_getAllPromocodes() {
        // Act
        promocodeDAO.getAllPromocodes();

        // Assert
        verify(promocodeRepository, times(1)).findAll();
    }
    @Test
    void should_CreatePromocode() {
        // Arrange
        PromocodeDTO promocodeDTO = new PromocodeDTO("CODE123", LocalDate.now().plusDays(10), 100, Promocode.DiscountType.percentage, 20);

        // Act
        promocodeDAO.createPromocode(promocodeDTO);

        // Assert
        verify(promocodeRepository, times(1)).save(any(Promocode.class));
    }

    @Test
    void should_ReducePromocodeLimit_When_promocodeIsUsed() {
        // Arrange
        String code = "CODE123";
        Promocode promocode = new Promocode();
        promocode.setLimit(10);
        when(promocodeRepository.findByCode(code)).thenReturn(Optional.of(promocode));

        // Act
        promocodeDAO.reducePromocodeLimit(code);

        // Assert
        assertEquals(9, promocode.getLimit());
        verify(promocodeRepository, times(1)).save(promocode);
    }

    @Test
    void should_ThrowException_When_PromocodeLimitIsZero() {
        // Arrange
        String code = "CODE123";
        Promocode promocode = new Promocode();
        promocode.setLimit(0);
        when(promocodeRepository.findByCode(code)).thenReturn(Optional.of(promocode));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> promocodeDAO.reducePromocodeLimit(code));
        verify(promocodeRepository, never()).save(promocode);
    }

    @Test
    void should_DeletePromocode_When_IdExists() {
        // Arrange
        Long id = 1L;
        Promocode promocode = new Promocode();
        when(promocodeRepository.findById(id)).thenReturn(Optional.of(promocode));

        // Act
        promocodeDAO.deleteById(id);

        // Assert
        verify(promocodeRepository, times(1)).deleteById(id);
    }

    @Test
    void should_UpdatePromocode_When_IdExistsAndAllFieldsProvided() {
        // Arrange
        Long id = 1L;
        PromocodeDTO promocodeDTO = new PromocodeDTO("NEWCODE", LocalDate.now().plusDays(7), 10, Promocode.DiscountType.percentage, 20);
        Promocode existingPromocode = new Promocode("OLD_CODE", LocalDate.now().plusDays(1), 5, Promocode.DiscountType.price, 50);
        when(promocodeRepository.findById(id)).thenReturn(Optional.of(existingPromocode));

        // Act
        promocodeDAO.updatePromocode(promocodeDTO, id);

        // Assert
        verify(promocodeRepository, times(1)).findById(id);
        verify(promocodeRepository, times(1)).save(any(Promocode.class));

        assertEquals("NEWCODE", existingPromocode.getCode());
        assertEquals(promocodeDTO.getExpirationDate(), existingPromocode.getExpirationDate());
        assertEquals(promocodeDTO.getLimit(), existingPromocode.getLimit());
        assertEquals(promocodeDTO.getType(), existingPromocode.getType());
        assertEquals(promocodeDTO.getDiscount(), existingPromocode.getDiscount());
    }

    @Test
    void should_ThrowException_When_IdDoesNotExist() {
        // Arrange
        Long id = 999L;
        PromocodeDTO promocodeDTO = new PromocodeDTO("NEWCODE", LocalDate.now().plusDays(7), 10, Promocode.DiscountType.percentage, 20);
        when(promocodeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> promocodeDAO.updatePromocode(promocodeDTO, id));
        verify(promocodeRepository, times(1)).findById(id);
        verify(promocodeRepository, never()).save(any(Promocode.class));
    }
}
