package com.omnistock.inventory.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.entity.StockReconciliation;
import com.omnistock.inventory.repository.InventoryRepository;
import com.omnistock.inventory.repository.StockReconciliationRepository;

@Service
public class StockReconciliationService {

    private final StockReconciliationRepository reconciliationRepository;
    private final InventoryRepository inventoryRepository;

    public StockReconciliationService(
            StockReconciliationRepository reconciliationRepository,
            InventoryRepository inventoryRepository) {

        this.reconciliationRepository = reconciliationRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // Perform stock reconciliation
    public StockReconciliation reconcileStock(
            Long productId,
            String warehouseName,
            Integer physicalQuantity,
            String reason) {

        if (productId == null) {
            throw new IllegalArgumentException(
                    "Product ID is required"
            );
        }

        if (warehouseName == null || warehouseName.isBlank()) {
            throw new IllegalArgumentException(
                    "Warehouse name is required"
            );
        }

        if (physicalQuantity == null || physicalQuantity < 0) {
            throw new IllegalArgumentException(
                    "Physical quantity cannot be negative"
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Reason is required"
            );
        }

        // Find system stock
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseName(
                        productId,
                        warehouseName
                )
                .orElseThrow(() -> new RuntimeException(
                        "Inventory not found for product ID: "
                        + productId
                        + " in warehouse: "
                        + warehouseName
                ));

        Integer systemQuantity = inventory.getQuantity();

        // Calculate difference
        Integer difference =
                physicalQuantity - systemQuantity;

        // Get logged-in user
        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        // Create reconciliation record
        StockReconciliation reconciliation =
                new StockReconciliation();

        reconciliation.setProductId(productId);
        reconciliation.setWarehouseName(warehouseName);
        reconciliation.setSystemQuantity(systemQuantity);
        reconciliation.setPhysicalQuantity(physicalQuantity);
        reconciliation.setDifference(difference);
        reconciliation.setReason(reason);
        reconciliation.setReconciledBy(username);
        reconciliation.setReconciledAt(LocalDateTime.now());

        return reconciliationRepository.save(
                reconciliation
        );
    }

    // Get all reconciliation records
    public List<StockReconciliation> getAllReconciliations() {
        return reconciliationRepository.findAll();
    }

    // Get reconciliations by product
    public List<StockReconciliation> getByProductId(
            Long productId) {

        return reconciliationRepository
                .findByProductId(productId);
    }

    // Get reconciliations by product and warehouse
    public List<StockReconciliation>
    getByProductAndWarehouse(
            Long productId,
            String warehouseName) {

        return reconciliationRepository
                .findByProductIdAndWarehouseName(
                        productId,
                        warehouseName
                );
    }
}