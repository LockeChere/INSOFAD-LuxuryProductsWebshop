package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DTO.VariantDTO;
import com.luxuryproductsholding.api.models.Variant;
import com.luxuryproductsholding.api.services.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/variants")
public class VariantController {

    private final VariantService variantService;

    public VariantController(VariantService variantService) {
        this.variantService = variantService;
    }

    @GetMapping
    public List<Variant> getAllVariants() {
        return this.variantService.getAllVariants();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVariant(@PathVariable Long id) {
        this.variantService.deleteVariantById(id);
        return ResponseEntity.ok("Variant deleted!");
    }

    @PostMapping
    public ResponseEntity<String> createVariant(@RequestBody VariantDTO variantDTO) {
        this.variantService.createVariant(variantDTO);
        return ResponseEntity.ok("Variant created!");
    }
}

