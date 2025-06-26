package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.DTO.PromocodeDTO;
import com.luxuryproductsholding.api.models.Promocode;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class PromocodeDAO {

    private final PromocodeRepository promocodeRepository;

    public PromocodeDAO(PromocodeRepository promocodeRepository) {
        this.promocodeRepository = promocodeRepository;
    }

    public List<Promocode> getAllPromocodes() {
        return this.promocodeRepository.findAll();
    }

    @Transactional
    public void createPromocode(PromocodeDTO promocodeDTO) {
        Promocode promocode = new Promocode(
                promocodeDTO.getCode(),
                promocodeDTO.getExpirationDate(),
                promocodeDTO.getLimit(),
                promocodeDTO.getType(),
                promocodeDTO.getDiscount()
        );
        promocode.setUsageCount(0);
        promocode.setLastUsed(null);
        promocode.setUsedBy(new ArrayList<>());

        this.promocodeRepository.save(promocode);
    }

    @Transactional
    public void reducePromocodeLimit(String code) {
        Promocode promocode = this.findByCode(code);
        if (promocode.getLimit() > 0) {
            promocode.setLimit(promocode.getLimit() - 1);
            this.promocodeRepository.save(promocode);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Promocode limit reached");
        }
    }

    public void deleteById(Long id) {
        this.promocodeRepository.deleteById(id);
    }

    public Promocode findByCode(String code) {
        return this.promocodeRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Promocode not found"));
    }

    @Transactional
    public void updatePromocodeUsage(String code, String userEmail) {
        Promocode promocode = this.findByCode(code);
        promocode.setUsageCount(promocode.getUsageCount() + 1);
        promocode.setLastUsed(LocalDate.now());
        promocode.getUsedBy().add(userEmail);
        this.promocodeRepository.save(promocode);
    }

    @Transactional
    public void updatePromocode(PromocodeDTO promocodeDTO, Long id) {
        Optional<Promocode> promocodeOptional = this.promocodeRepository.findById(id);

        if (promocodeOptional.isPresent()) {
            Promocode promocode = promocodeOptional.get();

            promocode.setCode(Objects.equals(promocodeDTO.getCode(), "") ? promocode.getCode() : promocodeDTO.getCode());
            promocode.setExpirationDate(promocodeDTO.getExpirationDate() == null ? promocode.getExpirationDate() : promocodeDTO.getExpirationDate());
            promocode.setLimit(promocodeDTO.getLimit() == 0 ? promocode.getLimit() : promocodeDTO.getLimit());
            promocode.setType(promocodeDTO.getType() == null ? promocode.getType() : promocodeDTO.getType());
            promocode.setDiscount(promocodeDTO.getDiscount() == 0 ? promocode.getDiscount() : promocodeDTO.getDiscount());

            this.promocodeRepository.save(promocode);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Promocode not found with id: " + id);
        }
    }
}
