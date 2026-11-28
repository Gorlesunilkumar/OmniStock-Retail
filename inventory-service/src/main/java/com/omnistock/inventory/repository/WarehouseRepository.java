package com.omnistock.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnistock.inventory.entity.Warehouse;

public interface WarehouseRepository
        extends JpaRepository<Warehouse, Long> {

    Optional<Warehouse> findByCode(String code);

    Optional<Warehouse> findByName(String name);

    List<Warehouse> findByActiveTrue();

    boolean existsByCode(String code);

    boolean existsByName(String name);
}