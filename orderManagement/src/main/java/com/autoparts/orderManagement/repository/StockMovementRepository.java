package com.autoparts.orderManagement.repository;

import com.autoparts.orderManagement.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
}
