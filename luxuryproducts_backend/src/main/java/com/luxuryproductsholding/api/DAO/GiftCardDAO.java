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
    private ProductRepository productRepository;

    public GiftCardDAO(GiftCardRepository giftCardRepository, ProductRepository productRepository) {
        this.giftCardRepository = giftCardRepository;
        this.productRepository = productRepository;
    }

    public List<GiftCard> findAll() {
        return giftCardRepository.findAll();
    }

    // Create a gift card and a corresponding product
    public GiftCard createGiftCard(int value, Category category) {
        // Create gift card
        GiftCard card = new GiftCard();
        card.setValue(value);
        card.setCategory(category);
        card.setCode(UUID.randomUUID().toString());
        GiftCard savedCard = giftCardRepository.save(card);

        // Create product for the gift card
        String productName = "Cadeaubon €" + value;
        String productDescription = "Cadeaubon ter waarde van €" + value;
        String imageUrl = "https://cdn-icons-png.flaticon.com/512/679/679720.png";

        Product giftCardProduct = new Product(
            productName, 
            productDescription, 
            value, 
            imageUrl, 
            category,
            100  // Default stock value
        );

        productRepository.save(giftCardProduct);

        return savedCard;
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
