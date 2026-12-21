package com.mendesdev.stockcoffe.repositories;

import com.mendesdev.stockcoffe.models.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByTypeOrderByCreatedAtDesc(String type);
}
