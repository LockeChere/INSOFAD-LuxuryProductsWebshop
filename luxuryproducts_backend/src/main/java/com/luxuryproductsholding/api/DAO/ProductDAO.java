package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Component
public class ProductDAO {

    private final ProductRepository productRepository;
    private final VariantRepository variantRepository;

    public ProductDAO(ProductRepository productRepository, VariantRepository variantRepository) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
    }

    public List<Product> getAllProducts() {
        return this.productRepository.findAll();
    }

    public Product getProductById(long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.orElse(null);
    }

    public List<Variant> getAllVariantsByProductId(long id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            return product.get().getVariants();
        }
        else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No product found with given ID!");
        }
    }

    @Transactional
    public void deleteVariantById(long productId, long variantId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        Variant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new EntityNotFoundException("Variant not found"));

        product.getVariants().remove(variant);
        productRepository.save(product);

        variantRepository.delete(variant);
    }

    public void createVariant(long productId, VariantDTO variantDTO) {
        Variant variant = new Variant(variantDTO.getSku(),
                variantDTO.getColor(),
                variantDTO.getType(),
                variantDTO.getPrice(),
                variantDTO.getCurrency(),
                variantDTO.getStock());
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isPresent()) {
            System.out.println("Product found!");
            Product product = optionalProduct.get();
            product.getVariants().add(variant);
            productRepository.save(product);
        } else {
            System.out.println("Product not found!");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
    }

    public void updateProductVariantsById(long productId, List<VariantDTO> variantDTOs) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.getVariants().clear();
        productRepository.save(product);

        for (VariantDTO dto : variantDTOs) {
            Variant variant = new Variant(
                    dto.getSku(),
                    dto.getColor(),
                    dto.getType(),
                    dto.getPrice(),
                    dto.getCurrency(),
                    dto.getStock()
            );
            product.getVariants().add(variant);
        }

        productRepository.save(product);
    }
}
