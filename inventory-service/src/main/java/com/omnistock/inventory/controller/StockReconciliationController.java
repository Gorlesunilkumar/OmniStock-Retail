package com.omnistock.inventory.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.omnistock.inventory.entity.StockReconciliation;
import com.omnistock.inventory.service.StockReconciliationService;

@RestController
@RequestMapping("/api/reconciliation")
public class StockReconciliationController {

    private final StockReconciliationService reconciliationService;

    public StockReconciliationController(
            StockReconciliationService reconciliationService) {

        this.reconciliationService = reconciliationService;
    }

    // Perform stock reconciliation
    @PostMapping
    public ResponseEntity<StockReconciliation> reconcileStock(
            @RequestParam Long productId,
            @RequestParam String warehouseName,
            @RequestParam Integer physicalQuantity,
            @RequestParam String reason) {

        return ResponseEntity.ok(
                reconciliationService.reconcileStock(
                        productId,
                        warehouseName,
                        physicalQuantity,
                        reason
                )
        );
    }

    // Get all reconciliation records
    @GetMapping
    public ResponseEntity<List<StockReconciliation>>
            getAllReconciliations() {

        return ResponseEntity.ok(
                reconciliationService.getAllReconciliations()
        );
    }

    // Get reconciliations for a product
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockReconciliation>>
            getByProductId(
                    @PathVariable Long productId) {

        return ResponseEntity.ok(
                reconciliationService.getByProductId(productId)
        );
    }

    // Get reconciliations for a product and warehouse
    @GetMapping("/product/{productId}/warehouse")
    public ResponseEntity<List<StockReconciliation>>
            getByProductAndWarehouse(
                    @PathVariable Long productId,
                    @RequestParam String warehouseName) {

        return ResponseEntity.ok(
                reconciliationService.getByProductAndWarehouse(
                        productId,
                        warehouseName
                )
        );
    }
}