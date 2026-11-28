
package com.omnistock.inventory.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.omnistock.inventory.entity.Inventory;

@DataJpaTest
class InventoryRepositoryTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    // 1. Test saving inventory
    @Test
    void testSaveInventory() {

        Inventory inventory =
                new Inventory(1L, 50, "Warehouse A");

        Inventory saved = inventoryRepository.save(inventory);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getProductId());
        assertEquals(50, saved.getQuantity());
    }

    // 2. Test finding all inventory
    @Test
    void testFindAllInventory() {

        inventoryRepository.save(
                new Inventory(1L, 50, "Warehouse A"));

        inventoryRepository.save(
                new Inventory(2L, 30, "Warehouse B"));

        List<Inventory> result =
                inventoryRepository.findAll();

        assertEquals(2, result.size());
    }

    // 3. Test finding inventory by product ID
    @Test
    void testFindAllByProductId() {

        inventoryRepository.save(
                new Inventory(1L, 50, "Warehouse A"));

        inventoryRepository.save(
                new Inventory(1L, 30, "Warehouse B"));

        inventoryRepository.save(
                new Inventory(2L, 20, "Warehouse C"));

        List<Inventory> result =
                inventoryRepository.findAllByProductId(1L);

        assertEquals(2, result.size());
    }

    // 4. Test finding product in a specific warehouse
    @Test
    void testFindByProductIdAndWarehouseName() {

        inventoryRepository.save(
                new Inventory(1L, 50, "Warehouse A"));

        Optional<Inventory> result =
                inventoryRepository.findByProductIdAndWarehouseName(
                        1L, "Warehouse A");

        assertTrue(result.isPresent());
        assertEquals(50, result.get().getQuantity());
    }

    // 5. Test when product is not found in warehouse
    @Test
    void testFindByProductIdAndWarehouseNameNotFound() {

        Optional<Inventory> result =
                inventoryRepository.findByProductIdAndWarehouseName(
                        99L, "Unknown Warehouse");

        assertFalse(result.isPresent());
    }

}
