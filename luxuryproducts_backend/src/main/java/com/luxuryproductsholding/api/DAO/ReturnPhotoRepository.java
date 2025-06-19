package com.luxuryproductsholding.api.DAO;

import com.luxuryproductsholding.api.models.ReturnPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnPhotoRepository extends JpaRepository<ReturnPhoto, Long> {
    List<ReturnPhoto> findByOrderId(Long orderId);
} 