package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.models.Variant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariantRepository extends JpaRepository<Variant, Long> {
}
