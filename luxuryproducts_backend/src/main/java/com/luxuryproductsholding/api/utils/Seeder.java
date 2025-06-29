package com.luxuryproductsholding.api.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxuryproductsholding.api.DAO.CategoryRepository;
import com.luxuryproductsholding.api.DAO.ProductRepository;
import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.DAO.GiftCardDAO;
import com.luxuryproductsholding.api.DTO.ProductDTO;
import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.models.Category;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Component
public class Seeder {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final GiftCardDAO giftCardDAO;
    private final PasswordEncoder passwordEncoder;

    public Seeder(ProductRepository productRepository, CategoryRepository categoryRepository,
                  UserRepository userRepository, PasswordEncoder passwordEncoder, GiftCardDAO giftCardDAO) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.giftCardDAO = giftCardDAO;
    }

    @EventListener
    public void seed(ContextRefreshedEvent event) {
        createCategoryIfNotExists("Horloges");
        createCategoryIfNotExists("Armbanden");
        createCategoryIfNotExists("Tassen");
        createCategoryIfNotExists("Brillen");
        createCategoryIfNotExists("Cadeaubonnen");
        createCategoryIfNotExists("Uncategorized");

        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = getClass().getResourceAsStream("/static/all_products_variants_extended.json");
            if (inputStream == null) {
                System.err.println("ERROR: JSON file not found at /products_export/all_products_variants_extended.json");
                return;
            }

            JsonNode rootNode = mapper.readTree(inputStream);
            JsonNode productsNode = rootNode.get("products");

            if (productsNode == null || !productsNode.isArray()) {
                System.err.println("ERROR: JSON does not contain a 'products' array");
                return;
            }

            List<ProductDTO> productDTOs = mapper.readerFor(new TypeReference<List<ProductDTO>>() {}).readValue(productsNode);

            System.out.println("Total products found in JSON: " + productDTOs.size());

            for (ProductDTO dto : productDTOs) {
                Category category = findOrCreateCategory("Uncategorized");

                Product product = new Product();
                product.setName(dto.getName());
                product.setDescription(dto.getDescription());

                String imageUrl = null;
                if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
                    String originalImageUrl = dto.getImageUrls().get(0);
                    String fileName = originalImageUrl.substring(originalImageUrl.lastIndexOf('/') + 1);
                    imageUrl = "/images/" + fileName;
                }
                product.setImageUrl(imageUrl);

                product.setCategory(category);

                double price = 0.0;
                int totalStock = 0;
                if (dto.getVariants() != null && !dto.getVariants().isEmpty()) {
                    price = dto.getVariants().get(0).getPrice();
                    totalStock = dto.getVariants().stream().mapToInt(VariantDTO::getStock).sum();
                }
                product.setPrice(price);
                product.setStock(totalStock);

                product.setVariants(new java.util.ArrayList<>());

                if (dto.getVariants() != null) {
                    for (VariantDTO vdto : dto.getVariants()) {
                        Variant variant = new Variant();
                        variant.setSku(vdto.getSku());
                        variant.setColor(vdto.getColor());
                        variant.setType(vdto.getType());
                        variant.setPrice(vdto.getPrice());
                        variant.setCurrency(vdto.getCurrency());
                        variant.setStock(vdto.getStock());

                        product.getVariants().add(variant);
                    }
                }

                productRepository.save(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String encodedPassword = passwordEncoder.encode("Robbertbob1!");
        CustomUser adminUser = new CustomUser("admin@bob.nl", encodedPassword, "ROLE_ADMIN");
        userRepository.save(adminUser);

        Category giftCardCategory = findOrCreateCategory("Cadeaubonnen");

        Product giftCard25 = new Product("Cadeaubon €25", "Cadeaubon ter waarde van €25", 25,
                "https://cdn-icons-png.flaticon.com/512/679/679720.png", giftCardCategory, 100);
        Product giftCard50 = new Product("Cadeaubon €50", "Cadeaubon ter waarde van €50", 50,
                "https://cdn-icons-png.flaticon.com/512/679/679720.png", giftCardCategory, 100);
        Product giftCard75 = new Product("Cadeaubon €75", "Cadeaubon ter waarde van €75", 75,
                "https://cdn-icons-png.flaticon.com/512/679/679720.png", giftCardCategory, 100);
        Product giftCard100 = new Product("Cadeaubon €100", "Cadeaubon ter waarde van €100", 100,
                "https://cdn-icons-png.flaticon.com/512/679/679720.png", giftCardCategory, 100);
        Product giftCard200 = new Product("Cadeaubon €200", "Cadeaubon ter waarde van €200", 200,
                "https://cdn-icons-png.flaticon.com/512/679/679720.png", giftCardCategory, 100);
        productRepository.save(giftCard25);
        productRepository.save(giftCard50);
        productRepository.save(giftCard75);
        productRepository.save(giftCard100);
        productRepository.save(giftCard200);

        var validGiftCard = new com.luxuryproductsholding.api.models.GiftCard();
        validGiftCard.setCode("VALIDCODE123");
        validGiftCard.setValue(50);
        validGiftCard.setUsed(false);
        validGiftCard.setCategory(giftCardCategory);
        giftCardDAO.save(validGiftCard);
    }

    private Category findOrCreateCategory(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) {
            categoryName = "Uncategorized";
        }
        Optional<Category> existing = categoryRepository.findByName(categoryName);
        String finalCategoryName = categoryName;
        return existing.orElseGet(() -> categoryRepository.save(new Category(finalCategoryName)));
    }

    private void createCategoryIfNotExists(String categoryName) {
        if (categoryRepository.findByName(categoryName).isEmpty()) {
            categoryRepository.save(new Category(categoryName));
        }
    }
}
