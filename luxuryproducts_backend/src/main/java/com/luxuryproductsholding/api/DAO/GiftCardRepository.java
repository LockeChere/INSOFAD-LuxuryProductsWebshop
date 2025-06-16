package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.models.GiftCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GiftCardRepository extends JpaRepository<GiftCard, Long> {
    Optional<GiftCard> findByIdAndUsedFalse(Long id);
    Optional<GiftCard> findByCodeAndUsedFalse(String code);
    Optional<GiftCard> findByCode(String code);

}
