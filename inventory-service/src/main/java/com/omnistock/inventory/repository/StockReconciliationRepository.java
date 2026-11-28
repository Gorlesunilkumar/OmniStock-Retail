package com.omnistock.inventory.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnistock.inventory.entity.StockReconciliation;

public interface StockReconciliationRepository
        extends JpaRepository<StockReconciliation, Long> {

    // Find reconciliation records for a product
    List<StockReconciliation> findByProductId(Long productId);

    // Find reconciliation records for a specific warehouse
    List<StockReconciliation> findByProductIdAndWarehouseName(
            Long productId,
            String warehouseName
    );
}