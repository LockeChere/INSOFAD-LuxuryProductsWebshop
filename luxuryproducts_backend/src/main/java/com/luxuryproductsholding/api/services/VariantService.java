package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.DAO.VariantRepository;
import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.models.Variant;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VariantService {

    private final VariantRepository variantRepository;

    public VariantService(VariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    public void deleteVariantById(Long id) {
        variantRepository.deleteById(id);
    }

    public void createVariant(VariantDTO variantDTO) {
        Variant variant = new Variant(variantDTO.getSku(),
                variantDTO.getColor(),
                variantDTO.getSize(),
                variantDTO.getPrice(),
                variantDTO.getCurrency(),
                variantDTO.getStock(),
                variantDTO.getType());
        this.variantRepository.save(variant);
    }

    public List<Variant> getAllVariants() {
        List<Variant> variants = this.variantRepository.findAll();
        return variants;
    }
}

