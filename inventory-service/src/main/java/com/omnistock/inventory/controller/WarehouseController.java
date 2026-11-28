package com.omnistock.inventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.omnistock.inventory.entity.Warehouse;
import com.omnistock.inventory.service.WarehouseService;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(
            WarehouseService warehouseService) {

        this.warehouseService = warehouseService;
    }


    // =========================================================
    // GET ALL WAREHOUSES
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Warehouse>> getAllWarehouses() {

        return ResponseEntity.ok(
                warehouseService.getAllWarehouses()
        );
    }


    // =========================================================
    // GET ACTIVE WAREHOUSES
    // =========================================================

    @GetMapping("/active")
    public ResponseEntity<List<Warehouse>> getActiveWarehouses() {

        return ResponseEntity.ok(
                warehouseService.getActiveWarehouses()
        );
    }


    // =========================================================
    // GET WAREHOUSE BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Warehouse> getWarehouseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                warehouseService.getWarehouseById(id)
        );
    }


    // =========================================================
    // GET WAREHOUSE BY CODE
    // =========================================================

    @GetMapping("/code/{code}")
    public ResponseEntity<Warehouse> getWarehouseByCode(
            @PathVariable String code) {

        return ResponseEntity.ok(
                warehouseService.getWarehouseByCode(code)
        );
    }


    // =========================================================
    // CREATE WAREHOUSE
    // =========================================================

    @PostMapping
    public ResponseEntity<Warehouse> createWarehouse(
            @RequestBody Warehouse warehouse) {

        Warehouse createdWarehouse =
                warehouseService.createWarehouse(
                        warehouse
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdWarehouse);
    }


    // =========================================================
    // UPDATE WAREHOUSE
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<Warehouse> updateWarehouse(
            @PathVariable Long id,
            @RequestBody Warehouse warehouse) {

        return ResponseEntity.ok(
                warehouseService.updateWarehouse(
                        id,
                        warehouse
                )
        );
    }


    // =========================================================
    // ACTIVATE / DEACTIVATE WAREHOUSE
    // =========================================================

    @PutMapping("/{id}/status")
    public ResponseEntity<Warehouse> updateWarehouseStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                warehouseService.updateWarehouseStatus(
                        id,
                        active
                )
        );
    }


    // =========================================================
    // DELETE WAREHOUSE
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouse(
            @PathVariable Long id) {

        warehouseService.deleteWarehouse(id);

        return ResponseEntity.noContent().build();
    }
}