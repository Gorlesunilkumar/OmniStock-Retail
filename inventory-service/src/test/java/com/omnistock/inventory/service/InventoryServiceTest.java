
package com.omnistock.inventory.service;

import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.repository.InventoryRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory createInventory() {
        return new Inventory(1L, 100, "Main Warehouse");
    }

    // Test 1: Add inventory
    @Test
    void testAddInventory() {

        Inventory inventory = createInventory();

        when(inventoryRepository.save(inventory))
                .thenReturn(inventory);

        Inventory result = inventoryService.addInventory(inventory);

        assertNotNull(result);
        assertEquals(100, result.getQuantity());

        verify(inventoryRepository).save(inventory);
    }

    // Test 2: Product ID is required
    @Test
    void testAddInventoryWithoutProductId() {

        Inventory inventory =
                new Inventory(null, 100, "Main Warehouse");

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.addInventory(inventory));

        verify(inventoryRepository, never()).save(any());
    }

    // Test 3: Negative quantity is rejected
    @Test
    void testAddInventoryWithNegativeQuantity() {

        Inventory inventory =
                new Inventory(1L, -10, "Main Warehouse");

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.addInventory(inventory));
    }

    // Test 4: Warehouse name is required
    @Test
    void testAddInventoryWithoutWarehouse() {

        Inventory inventory =
                new Inventory(1L, 100, " ");

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.addInventory(inventory));
    }

    // Test 5: Get all inventory
    @Test
    void testGetAllInventory() {

        List<Inventory> list = List.of(
                createInventory(),
                new Inventory(2L, 50, "Second Warehouse")
        );

        when(inventoryRepository.findAll()).thenReturn(list);

        List<Inventory> result =
                inventoryService.getAllInventory();

        assertEquals(2, result.size());
    }

    // Test 6: Get inventory by product ID
    @Test
    void testGetByProductId() {

        List<Inventory> list =
                List.of(createInventory());

        when(inventoryRepository.findAllByProductId(1L))
                .thenReturn(list);

        List<Inventory> result =
                inventoryService.getByProductId(1L);

        assertEquals(1, result.size());
    }

    // Test 7: Product inventory not found
    @Test
    void testGetByProductIdNotFound() {

        when(inventoryRepository.findAllByProductId(1L))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class,
                () -> inventoryService.getByProductId(1L));
    }

    // Test 8: Get product from specific warehouse
    @Test
    void testGetByProductAndWarehouse() {

        Inventory inventory = createInventory();

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.of(inventory));

        Inventory result =
                inventoryService.getByProductAndWarehouse(
                        1L, "Main Warehouse");

        assertEquals(100, result.getQuantity());
    }

    // Test 9: Specific warehouse inventory not found
    @Test
    void testGetByProductAndWarehouseNotFound() {

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> inventoryService.getByProductAndWarehouse(
                        1L, "Main Warehouse"));
    }

    // Test 10: Add stock
    @Test
    void testAddStock() {

        Inventory inventory = createInventory();

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(inventory))
                .thenReturn(inventory);

        Inventory result = inventoryService.addStock(
                1L, "Main Warehouse", 50);

        assertEquals(150, result.getQuantity());
    }

    // Test 11: Add stock with invalid quantity
    @Test
    void testAddStockWithInvalidQuantity() {

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.addStock(
                        1L, "Main Warehouse", 0));

        verify(inventoryRepository, never()).save(any());
    }

    // Test 12: Reduce stock
    @Test
    void testReduceStock() {

        Inventory inventory = createInventory();

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(inventory))
                .thenReturn(inventory);

        Inventory result = inventoryService.reduceStock(
                1L, "Main Warehouse", 30);

        assertEquals(70, result.getQuantity());
    }

    // Test 13: Insufficient stock
    @Test
    void testReduceStockWithInsufficientQuantity() {

        Inventory inventory = createInventory();

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.of(inventory));

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.reduceStock(
                        1L, "Main Warehouse", 150));

        verify(inventoryRepository, never()).save(any());
    }

    // Test 14: Reduce stock with invalid quantity
    @Test
    void testReduceStockWithInvalidQuantity() {

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.reduceStock(
                        1L, "Main Warehouse", 0));
    }

    // Test 15: Adjust stock
    @Test
    void testAdjustStock() {

        Inventory inventory = createInventory();

        when(inventoryRepository
                .findByProductIdAndWarehouseName(
                        1L, "Main Warehouse"))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(inventory))
                .thenReturn(inventory);

        Inventory result = inventoryService.adjustStock(
                1L, "Main Warehouse", 200);

        assertEquals(200, result.getQuantity());
    }

    // Test 16: Adjust stock with negative quantity
    @Test
    void testAdjustStockWithNegativeQuantity() {

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.adjustStock(
                        1L, "Main Warehouse", -10));
    }
}
