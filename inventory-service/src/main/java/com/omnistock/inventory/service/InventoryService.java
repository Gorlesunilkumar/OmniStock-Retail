package com.omnistock.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.repository.InventoryRepository;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // Add new warehouse inventory
    public Inventory addInventory(Inventory inventory) {

        if (inventory.getProductId() == null) {
            throw new IllegalArgumentException(
                    "Product ID is required"
            );
        }

        if (inventory.getQuantity() == null ||
                inventory.getQuantity() < 0) {

            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        if (inventory.getWarehouseName() == null ||
                inventory.getWarehouseName().isBlank()) {

            throw new IllegalArgumentException(
                    "Warehouse name is required"
            );
        }

        return inventoryRepository.save(inventory);
    }

    // Get all inventory from all warehouses
    public List<Inventory> getAllInventory() {

        return inventoryRepository.findAll();
    }

    // Get all warehouses for a product
    public List<Inventory> getByProductId(Long productId) {

        List<Inventory> inventories =
                inventoryRepository.findAllByProductId(productId);

        if (inventories.isEmpty()) {

            throw new RuntimeException(
                    "Inventory not found for product ID: " + productId
            );
        }

        return inventories;
    }

    // Get inventory for a specific warehouse
    public Inventory getByProductAndWarehouse(
            Long productId,
            String warehouseName) {

        return inventoryRepository
                .findByProductIdAndWarehouseName(
                        productId,
                        warehouseName
                )
                .orElseThrow(() -> new RuntimeException(
                        "Inventory not found for product ID "
                        + productId
                        + " in warehouse: "
                        + warehouseName
                ));
    }

    // Add stock to a specific warehouse
    public Inventory addStock(
            Long productId,
            String warehouseName,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory =
                getByProductAndWarehouse(
                        productId,
                        warehouseName
                );

        inventory.setQuantity(
                inventory.getQuantity() + quantity
        );

        return inventoryRepository.save(inventory);
    }

    // Reduce stock from a specific warehouse
    public Inventory reduceStock(
            Long productId,
            String warehouseName,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory =
                getByProductAndWarehouse(
                        productId,
                        warehouseName
                );

        if (inventory.getQuantity() < quantity) {

            throw new IllegalArgumentException(
                    "Insufficient stock. Available: "
                    + inventory.getQuantity()
                    + ", Requested: "
                    + quantity
            );
        }

        inventory.setQuantity(
                inventory.getQuantity() - quantity
        );

        return inventoryRepository.save(inventory);
    }

    // Adjust stock after physical stock reconciliation
    public Inventory adjustStock(
            Long productId,
            String warehouseName,
            Integer newQuantity) {

        if (newQuantity == null || newQuantity < 0) {

            throw new IllegalArgumentException(
                    "New quantity cannot be negative"
            );
        }

        Inventory inventory =
                getByProductAndWarehouse(
                        productId,
                        warehouseName
                );

        inventory.setQuantity(newQuantity);

        return inventoryRepository.save(inventory);
    }
}