package com.omnistock.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnistock.inventory.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Find all warehouse records for a product
    List<Inventory> findAllByProductId(Long productId);

    // Find a specific product in a specific warehouse
    Optional<Inventory> findByProductIdAndWarehouseName(
            Long productId,
            String warehouseName
    );
}