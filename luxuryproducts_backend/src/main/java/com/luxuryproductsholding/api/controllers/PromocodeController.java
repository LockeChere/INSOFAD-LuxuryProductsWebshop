package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.PromocodeDAO;
import com.luxuryproductsholding.api.DTO.PromocodeDTO;
import com.luxuryproductsholding.api.models.Promocode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promocode")
public class PromocodeController {

    private final PromocodeDAO promocodeDAO;

    public PromocodeController(PromocodeDAO promocodeDAO) {
        this.promocodeDAO = promocodeDAO;
    }

    @GetMapping
    public ResponseEntity<List<Promocode>> getAllPromocodes() {
        List<Promocode> promocodes = promocodeDAO.getAllPromocodes();
        return ResponseEntity.ok(promocodes);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Promocode> getPromocodeByCode(@PathVariable String code) {
        Promocode promocode = promocodeDAO.findByCode(code);
        return ResponseEntity.ok(promocode);
    }

    @PostMapping
    public ResponseEntity<Void> createPromocode(@RequestBody PromocodeDTO promocodeDTO) {
        promocodeDAO.createPromocode(promocodeDTO);
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        promocodeDAO.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updatePromocode(@PathVariable Long id, @RequestBody PromocodeDTO promocodeDTO) {
        promocodeDAO.updatePromocode(promocodeDTO, id);
        return ResponseEntity.noContent().build();
    }
}
