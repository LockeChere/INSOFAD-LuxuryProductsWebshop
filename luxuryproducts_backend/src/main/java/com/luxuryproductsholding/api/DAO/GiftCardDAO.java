package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.GiftCard;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GiftCardDAO {

    private GiftCardRepository giftCardRepository;

    public GiftCardDAO(GiftCardRepository giftCardRepository) {
        this.giftCardRepository = giftCardRepository;
    }

    public List<GiftCard> findAll() {
        return giftCardRepository.findAll();
    }

    // for admin if its needed???
    public GiftCard createGiftCard(int value, Category category) {
        GiftCard card = new GiftCard();
        card.setValue(value);
        card.setCategory(category);
        card.setCode(UUID.randomUUID().toString());
        return giftCardRepository.save(card);
    }
    //remains unused prolly delete later
    public boolean redeemGiftCard(Long id) {
        Optional<GiftCard> optionalCard = giftCardRepository.findByIdAndUsedFalse(id);
        if (optionalCard.isPresent()) {
            GiftCard card = optionalCard.get();
            card.setUsed(true);
            giftCardRepository.save(card);
            return true;
        }
        return false;
    }

    public Optional<GiftCard> findByCodeAndUsedFalse(String code) {
        return giftCardRepository.findByCodeAndUsedFalse(code);
    }

    public Optional<GiftCard> findByCode(String code) {
        return giftCardRepository.findByCode(code);
    }


    public Optional<GiftCard> findAvailableById(Long id) {
        return giftCardRepository.findByIdAndUsedFalse(id);
    }

    public Optional<GiftCard> findById(Long id) {
        return giftCardRepository.findById(id);
    }

    public GiftCard save(GiftCard giftCard) {
        return giftCardRepository.save(giftCard);
    }

    public void delete(GiftCard giftCard) {
        giftCardRepository.delete(giftCard);
    }

    public void deleteById(Long id) {
        giftCardRepository.deleteById(id);
    }
}
