package com.omnistock.inventory.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @Value("${internal.service.key}")
    private String internalServiceKey;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Add new inventory for a warehouse
    @PostMapping
    public ResponseEntity<Inventory> addInventory(
            @RequestBody Inventory inventory) {

        return ResponseEntity.ok(
                inventoryService.addInventory(inventory)
        );
    }

    // Get all inventory
    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {

        return ResponseEntity.ok(
                inventoryService.getAllInventory()
        );
    }

    // Get inventory for all warehouses of a product
    @GetMapping("/{productId}")
    public ResponseEntity<List<Inventory>> getByProductId(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                inventoryService.getByProductId(productId)
        );
    }

    // Get inventory for a specific warehouse
    @GetMapping("/{productId}/warehouse")
    public ResponseEntity<Inventory> getByProductAndWarehouse(
            @PathVariable Long productId,
            @RequestParam String warehouseName) {

        return ResponseEntity.ok(
                inventoryService.getByProductAndWarehouse(
                        productId,
                        warehouseName
                )
        );
    }

    // Add stock
    @PutMapping("/{productId}/add")
    public ResponseEntity<Inventory> addStock(
            @PathVariable Long productId,
            @RequestParam String warehouseName,
            @RequestParam Integer qty) {

        return ResponseEntity.ok(
                inventoryService.addStock(
                        productId,
                        warehouseName,
                        qty
                )
        );
    }

    // Reduce stock
    @PutMapping("/{productId}/reduce")
    public ResponseEntity<Inventory> reduceStock(
            @PathVariable Long productId,
            @RequestParam String warehouseName,
            @RequestParam Integer qty) {

        return ResponseEntity.ok(
                inventoryService.reduceStock(
                        productId,
                        warehouseName,
                        qty
                )
        );
    }

    // Internal stock reduction used by Order Service
    @PostMapping("/internal/reduce")
    public ResponseEntity<Inventory> internalReduceStock(
            @RequestHeader("X-Internal-Key") String providedKey,
            @RequestParam Long productId,
            @RequestParam String warehouseName,
            @RequestParam Integer qty) {

        if (!internalServiceKey.equals(providedKey)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                inventoryService.reduceStock(
                        productId,
                        warehouseName,
                        qty
                )
        );
    }

    // Adjust stock after physical stock reconciliation
    @PutMapping("/{productId}/adjust")
    public ResponseEntity<Inventory> adjustStock(
            @PathVariable Long productId,
            @RequestParam String warehouseName,
            @RequestParam Integer newQuantity) {

        return ResponseEntity.ok(
                inventoryService.adjustStock(
                        productId,
                        warehouseName,
                        newQuantity
                )
        );
    }
}