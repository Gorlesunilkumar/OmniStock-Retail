package com.omnistock.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnistock.inventory.entity.Warehouse;
import com.omnistock.inventory.repository.WarehouseRepository;

@Service
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(
            WarehouseRepository warehouseRepository) {

        this.warehouseRepository = warehouseRepository;
    }


    // =========================================================
    // GET ALL WAREHOUSES
    // =========================================================

    @Transactional(readOnly = true)
    public List<Warehouse> getAllWarehouses() {

        return warehouseRepository.findAll();
    }


    // =========================================================
    // GET ACTIVE WAREHOUSES
    // =========================================================

    @Transactional(readOnly = true)
    public List<Warehouse> getActiveWarehouses() {

        return warehouseRepository.findByActiveTrue();
    }


    // =========================================================
    // GET WAREHOUSE BY ID
    // =========================================================

    @Transactional(readOnly = true)
    public Warehouse getWarehouseById(Long id) {

        return warehouseRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Warehouse not found with ID: " + id
                        )
                );
    }


    // =========================================================
    // GET WAREHOUSE BY CODE
    // =========================================================

    @Transactional(readOnly = true)
    public Warehouse getWarehouseByCode(String code) {

        return warehouseRepository
                .findByCode(code)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Warehouse not found with code: " + code
                        )
                );
    }


    // =========================================================
    // CREATE WAREHOUSE
    // =========================================================

    public Warehouse createWarehouse(
            Warehouse warehouse) {

        if (warehouse == null) {

            throw new RuntimeException(
                    "Warehouse data cannot be empty"
            );
        }


        if (warehouse.getCode() == null ||
                warehouse.getCode().isBlank()) {

            throw new RuntimeException(
                    "Warehouse code is required"
            );
        }


        if (warehouse.getName() == null ||
                warehouse.getName().isBlank()) {

            throw new RuntimeException(
                    "Warehouse name is required"
            );
        }


        if (warehouse.getCity() == null ||
                warehouse.getCity().isBlank()) {

            throw new RuntimeException(
                    "Warehouse city is required"
            );
        }


        if (warehouse.getState() == null ||
                warehouse.getState().isBlank()) {

            throw new RuntimeException(
                    "Warehouse state is required"
            );
        }


        if (warehouse.getCountry() == null ||
                warehouse.getCountry().isBlank()) {

            throw new RuntimeException(
                    "Warehouse country is required"
            );
        }


        String code =
                warehouse.getCode()
                        .trim()
                        .toUpperCase();


        String name =
                warehouse.getName()
                        .trim();


        if (warehouseRepository
                .existsByCode(code)) {

            throw new RuntimeException(
                    "Warehouse code already exists: " + code
            );
        }


        if (warehouseRepository
                .existsByName(name)) {

            throw new RuntimeException(
                    "Warehouse name already exists: " + name
            );
        }


        warehouse.setCode(code);

        warehouse.setName(name);

        warehouse.setCity(
                warehouse.getCity().trim()
        );

        warehouse.setState(
                warehouse.getState().trim()
        );

        warehouse.setCountry(
                warehouse.getCountry().trim()
        );


        if (warehouse.getAddress() != null) {

            warehouse.setAddress(
                    warehouse.getAddress().trim()
            );
        }


        if (warehouse.getActive() == null) {

            warehouse.setActive(true);
        }


        return warehouseRepository.save(warehouse);
    }


    // =========================================================
    // UPDATE WAREHOUSE
    // =========================================================

    public Warehouse updateWarehouse(
            Long id,
            Warehouse updatedWarehouse) {

        Warehouse existingWarehouse =
                getWarehouseById(id);


        if (updatedWarehouse == null) {

            throw new RuntimeException(
                    "Warehouse data cannot be empty"
            );
        }


        if (updatedWarehouse.getName() == null ||
                updatedWarehouse.getName().isBlank()) {

            throw new RuntimeException(
                    "Warehouse name is required"
            );
        }


        if (updatedWarehouse.getCity() == null ||
                updatedWarehouse.getCity().isBlank()) {

            throw new RuntimeException(
                    "Warehouse city is required"
            );
        }


        if (updatedWarehouse.getState() == null ||
                updatedWarehouse.getState().isBlank()) {

            throw new RuntimeException(
                    "Warehouse state is required"
            );
        }


        if (updatedWarehouse.getCountry() == null ||
                updatedWarehouse.getCountry().isBlank()) {

            throw new RuntimeException(
                    "Warehouse country is required"
            );
        }


        String updatedName =
                updatedWarehouse.getName().trim();


        if (!existingWarehouse
                .getName()
                .equalsIgnoreCase(updatedName) &&
                warehouseRepository
                        .existsByName(updatedName)) {

            throw new RuntimeException(
                    "Warehouse name already exists: "
                            + updatedName
            );
        }


        existingWarehouse.setName(
                updatedName
        );

        existingWarehouse.setCity(
                updatedWarehouse
                        .getCity()
                        .trim()
        );

        existingWarehouse.setState(
                updatedWarehouse
                        .getState()
                        .trim()
        );

        existingWarehouse.setCountry(
                updatedWarehouse
                        .getCountry()
                        .trim()
        );


        if (updatedWarehouse.getAddress() != null) {

            existingWarehouse.setAddress(
                    updatedWarehouse
                            .getAddress()
                            .trim()
            );

        } else {

            existingWarehouse.setAddress(null);
        }


        if (updatedWarehouse.getActive() != null) {

            existingWarehouse.setActive(
                    updatedWarehouse.getActive()
            );
        }


        return warehouseRepository.save(
                existingWarehouse
        );
    }


    // =========================================================
    // ACTIVATE / DEACTIVATE WAREHOUSE
    // =========================================================

    public Warehouse updateWarehouseStatus(
            Long id,
            boolean active) {

        Warehouse warehouse =
                getWarehouseById(id);

        warehouse.setActive(active);

        return warehouseRepository.save(
                warehouse
        );
    }


    // =========================================================
    // DELETE WAREHOUSE
    // =========================================================

    public void deleteWarehouse(Long id) {

        Warehouse warehouse =
                getWarehouseById(id);

        warehouseRepository.delete(warehouse);
    }
}